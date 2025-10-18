package com.example.health.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.health.R
import com.example.health.model.Habit
import com.example.health.model.HabitEntry
import com.example.health.ui.adapter.HabitEntryAdapter
import com.example.health.ui.dialog.HabitEntryDialog
import com.example.health.ui.dialog.HabitDialog
import com.example.health.ui.view.ProgressGraphView
import com.example.health.ui.viewmodel.HabitViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton

class CustomHabitDetailFragment : Fragment() {
    
    private lateinit var habitViewModel: HabitViewModel
    private lateinit var habitEntryAdapter: HabitEntryAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyStateText: TextView
    private lateinit var fabAddEntry: FloatingActionButton
    private lateinit var progressGraph: ProgressGraphView
    
    // UI elements
    private lateinit var habitIcon: TextView
    private lateinit var habitName: TextView
    private lateinit var habitGoal: TextView
    private lateinit var todayCount: TextView
    private lateinit var habitUnit: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var progressPercent: TextView
    private lateinit var editHabitButton: ImageButton
    private lateinit var deleteHabitButton: ImageButton
    
    private var habit: Habit? = null
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_custom_habit_detail, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Get habit from arguments
        arguments?.let {
            @Suppress("DEPRECATION")
            habit = it.getSerializable("habit") as? Habit
        }
        
        if (habit == null) {
            // If no habit provided, go back
            findNavController().popBackStack()
            return
        }
        
        setupViews(view)
        setupViewModel()
        setupRecyclerView()
        observeViewModel()
        updateHabitInfo()
    }
    
    private fun setupViews(view: View) {
        habitIcon = view.findViewById(R.id.textHabitIcon)
        habitName = view.findViewById(R.id.textHabitName)
        habitGoal = view.findViewById(R.id.textHabitGoal)
        todayCount = view.findViewById(R.id.textTodayCount)
        habitUnit = view.findViewById(R.id.textHabitUnit)
        progressBar = view.findViewById(R.id.progressHabit)
        progressPercent = view.findViewById(R.id.textProgressPercent)
        editHabitButton = view.findViewById(R.id.buttonEditHabit)
        deleteHabitButton = view.findViewById(R.id.buttonDeleteHabit)
        
        recyclerView = view.findViewById(R.id.recyclerViewEntries)
        emptyStateText = view.findViewById(R.id.textEmptyEntries)
        fabAddEntry = view.findViewById(R.id.fabAddEntry)
        progressGraph = view.findViewById(R.id.progressGraph)
        
        fabAddEntry.setOnClickListener {
            showHabitEntryDialog()
        }
        
        editHabitButton.setOnClickListener {
            showEditHabitDialog()
        }
        
        deleteHabitButton.setOnClickListener {
            showDeleteConfirmation()
        }
    }
    
    private fun setupViewModel() {
        habitViewModel = ViewModelProvider(this)[HabitViewModel::class.java]
        habitViewModel.initialize(requireContext())
    }
    
    private fun setupRecyclerView() {
        habitEntryAdapter = HabitEntryAdapter(
            entries = emptyList(),
            onEditClick = { entry ->
                showHabitEntryDialog(entry)
            },
            onDeleteClick = { entry ->
                habitViewModel.deleteEntry(entry.id)
            }
        )
        
        recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = habitEntryAdapter
        }
    }
    
    private fun observeViewModel() {
        habitViewModel.habitEntries.observe(viewLifecycleOwner) { entries ->
            updateEntriesForHabit(habit?.id ?: "")
            // Update progress when entries change
            habit?.let { habit ->
                habitEntryAdapter.updateUnit(habit.unit)
                val progress = habitViewModel.getHabitProgress(habit.id)
                progress?.let { habitProgress ->
                    updateProgress(habitProgress)
                }
                // Update graph
                updateGraph(habit.id)
            }
        }
    }
    
    private fun updateHabitInfo() {
        habit?.let { habit ->
            habitIcon.text = habit.icon
            habitName.text = habit.name
            habitGoal.text = "Goal: ${habit.dailyGoal.toInt()} ${habit.unit}"
            habitUnit.text = habit.unit
            
            // Update progress
            val progress = habitViewModel.getHabitProgress(habit.id)
            progress?.let { habitProgress ->
                updateProgress(habitProgress)
            }
            
            // Update graph
            updateGraph(habit.id)
            
            // Update entries
            updateEntriesForHabit(habit.id)
        }
    }
    
    private fun updateEntriesForHabit(habitId: String) {
        val todayEntries = habitViewModel.getTodayEntries(habitId)
        habitEntryAdapter.updateEntries(todayEntries)
        updateEmptyState(todayEntries.isEmpty())
    }
    
    private fun updateProgress(habitProgress: com.example.health.model.HabitProgress) {
        habit?.let { habit ->
            todayCount.text = habitProgress.todayTotal.toInt().toString()
            val progressPercentValue = habitProgress.goalProgress.toInt()
            progressBar.progress = progressPercentValue
            progressPercent.text = "$progressPercentValue% of goal achieved"
            
            val context = requireContext()
            if (habitProgress.isGoalAchieved) {
                progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(context.getColor(android.R.color.holo_green_light)))
            } else {
                progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(context.getColor(R.color.colorPrimary)))
            }
        }
    }
    
    private fun updateEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            emptyStateText.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            emptyStateText.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }
    
    private fun updateGraph(habitId: String) {
        val progressData = habitViewModel.get30DayProgress(habitId)
        progressGraph.setProgressData(progressData, 100f, 0f)
    }
    
    private fun showHabitEntryDialog(entry: HabitEntry? = null) {
        habit?.let { habit ->
            val dialog = HabitEntryDialog.newInstance(habit, entry)
            dialog.setOnSaveListener { habitEntry ->
                if (entry == null) {
                    habitViewModel.addEntry(habitEntry)
                } else {
                    habitViewModel.updateEntry(habitEntry)
                }
            }
            dialog.show(parentFragmentManager, "HabitEntryDialog")
        }
    }
    
    private fun showEditHabitDialog() {
        habit?.let { habit ->
            val dialog = HabitDialog.newInstance(habit)
            dialog.setOnSaveListener { updatedHabit ->
                habitViewModel.updateHabit(updatedHabit)
                this.habit = updatedHabit
                updateHabitInfo()
            }
            dialog.show(parentFragmentManager, "HabitDialog")
        }
    }
    
    private fun showDeleteConfirmation() {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Delete Habit")
            .setMessage("Are you sure you want to delete this habit? All entries will be lost.")
            .setPositiveButton("Delete") { _, _ ->
                habit?.let { habit ->
                    habitViewModel.deleteHabit(habit.id)
                    findNavController().popBackStack()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
