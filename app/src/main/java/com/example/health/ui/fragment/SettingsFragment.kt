package com.example.health.ui.fragment

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import android.widget.Spinner
import android.widget.ArrayAdapter
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.health.R
import com.example.health.ui.dialog.EditNameDialog
import com.example.health.ui.viewmodel.SettingsViewModel

class SettingsFragment : Fragment() {
    
    private lateinit var settingsViewModel: SettingsViewModel
    private val NOTIFICATION_PERMISSION_REQUEST_CODE = 1001
    
    // UI elements
    private lateinit var currentNameText: TextView
    private lateinit var hydrationReminderSwitch: Switch
    private lateinit var appVersionText: TextView
    private lateinit var reminderIntervalLayout: View
    private lateinit var reminderIntervalSpinner: Spinner
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViews(view)
        setupViewModel()
        observeViewModel()
        setupClickListeners()
    }
    
    private fun setupViews(view: View) {
        currentNameText = view.findViewById(R.id.textCurrentName)
        hydrationReminderSwitch = view.findViewById(R.id.switchHydrationReminder)
        appVersionText = view.findViewById(R.id.textAppVersion)
        reminderIntervalLayout = view.findViewById(R.id.layoutReminderInterval)
        reminderIntervalSpinner = view.findViewById(R.id.spinnerReminderInterval)
    }
    
    private fun setupViewModel() {
        settingsViewModel = ViewModelProvider(requireActivity())[SettingsViewModel::class.java]
    }
    
    private fun observeViewModel() {
        settingsViewModel.userName.observe(viewLifecycleOwner) { name ->
            currentNameText.text = name
        }
        
        settingsViewModel.hydrationReminderEnabled.observe(viewLifecycleOwner) { enabled ->
            hydrationReminderSwitch.isChecked = enabled
            reminderIntervalLayout.visibility = if (enabled) View.VISIBLE else View.GONE
        }
        
        settingsViewModel.hydrationIntervalHours.observe(viewLifecycleOwner) { hours ->
            val position = (hours - 1).coerceIn(0, 11)
            if (reminderIntervalSpinner.selectedItemPosition != position) {
                reminderIntervalSpinner.setSelection(position)
            }
        }
    }
    
    private fun setupClickListeners() {
        // Edit name click listener - find the LinearLayout that contains the edit name option
        view?.findViewById<View>(R.id.layoutEditName)?.setOnClickListener {
            showEditNameDialog()
        }
        
        // Hydration reminder switch
        hydrationReminderSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                requestNotificationPermission()
            } else {
                settingsViewModel.setHydrationReminder(false)
            }
        }
        
        // Feedback click listener - find the LinearLayout that contains the feedback option
        view?.findViewById<View>(R.id.layoutFeedback)?.setOnClickListener {
            openFeedback()
        }
        
        // Set app version
        appVersionText.text = settingsViewModel.getAppVersion()

        // Setup reminder interval spinner (1-12 hours)
        val items = (1..12).map { if (it == 1) "Every 1 hour" else "Every $it hours" }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, items)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        reminderIntervalSpinner.adapter = adapter
        reminderIntervalSpinner.setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>, view: View?, position: Int, id: Long) {
                val hours = position + 1
                if (settingsViewModel.hydrationIntervalHours.value != hours) {
                    settingsViewModel.updateHydrationIntervalHours(hours)
                }
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>) {}
        })
    }
    
    private fun showEditNameDialog() {
        val currentName = settingsViewModel.userName.value ?: "Health Tracker!"
        val dialog = EditNameDialog.newInstance(currentName)
        dialog.setOnSaveListener { newName ->
            settingsViewModel.updateUserName(newName)
        }
        dialog.show(parentFragmentManager, "EditNameDialog")
    }
    
    private fun openFeedback() {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_EMAIL, arrayOf("Senandulneth1@gmail.com"))
            putExtra(Intent.EXTRA_SUBJECT, "Health App Feedback")
            putExtra(Intent.EXTRA_TEXT, "Hi,\n\nI would like to share my feedback about the Health App:\n\n")
        }
        
        if (intent.resolveActivity(requireContext().packageManager) != null) {
            startActivity(intent)
        } else {
            // Fallback if no email app is available
            val fallbackIntent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://play.google.com/store/apps/details?id=${requireContext().packageName}")
            }
            startActivity(fallbackIntent)
        }
    }
    
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    requireActivity(),
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    NOTIFICATION_PERMISSION_REQUEST_CODE
                )
            } else {
                // Permission already granted, enable notifications
                settingsViewModel.setHydrationReminder(true)
            }
        } else {
            // For Android 12 and below, notifications don't require permission
            settingsViewModel.setHydrationReminder(true)
        }
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        
        when (requestCode) {
            NOTIFICATION_PERMISSION_REQUEST_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // Permission granted, enable notifications
                    settingsViewModel.setHydrationReminder(true)
                    Toast.makeText(requireContext(), "Hydration reminders enabled!", Toast.LENGTH_SHORT).show()
                } else {
                    // Permission denied, turn off the switch
                    hydrationReminderSwitch.isChecked = false
                    Toast.makeText(requireContext(), "Notification permission is required for reminders", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}