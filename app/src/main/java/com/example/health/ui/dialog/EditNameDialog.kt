package com.example.health.ui.dialog

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.DialogFragment
import com.example.health.R

class EditNameDialog : DialogFragment() {
    
    private var currentName: String = ""
    private var onSaveListener: ((String) -> Unit)? = null
    
    private lateinit var nameEditText: EditText
    
    companion object {
        private const val ARG_CURRENT_NAME = "current_name"
        
        fun newInstance(currentName: String): EditNameDialog {
            val dialog = EditNameDialog()
            val args = Bundle()
            args.putString(ARG_CURRENT_NAME, currentName)
            dialog.arguments = args
            return dialog
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            currentName = it.getString(ARG_CURRENT_NAME) ?: ""
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_edit_name, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViews(view)
        setupButtons(view)
        
        // Set current name
        nameEditText.setText(currentName)
        nameEditText.setSelection(currentName.length)
    }
    
    private fun setupViews(view: View) {
        nameEditText = view.findViewById(R.id.editTextName)
    }
    
    private fun setupButtons(view: View) {
        val saveButton: Button = view.findViewById(R.id.buttonSave)
        val cancelButton: Button = view.findViewById(R.id.buttonCancel)
        
        saveButton.setOnClickListener {
            saveName()
        }
        
        cancelButton.setOnClickListener {
            dismiss()
        }
    }
    
    private fun saveName() {
        val newName = nameEditText.text.toString().trim()
        
        if (newName.isEmpty()) {
            nameEditText.error = "Please enter a name"
            return
        }
        
        if (newName.length > 20) {
            nameEditText.error = "Name must be less than 20 characters"
            return
        }
        
        onSaveListener?.invoke(newName)
        dismiss()
    }
    
    fun setOnSaveListener(listener: (String) -> Unit) {
        onSaveListener = listener
    }
}
