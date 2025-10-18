package com.example.health.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.health.R
import com.example.health.model.HabitEntry
import com.example.health.ui.adapter.HabitEntryAdapter
import com.example.health.ui.dialog.HabitEntryDialog
import com.example.health.ui.view.ProgressGraphView
import com.example.health.ui.viewmodel.HabitViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton

class HydrationFragment : Fragment() {
    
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
    
    private val habitId = "hydration"
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_hydration, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViews(view)
        setupViewModel()
        setupRecyclerView()
        setupFab()
        observeViewModel()
        
        // Select hydration habit
        habitViewModel.selectHabit(habitViewModel.getHabitById(habitId)!!)
    }
    
    private fun setupViews(view: View) {
        habitIcon = view.findViewById(R.id.textHabitIcon)
        habitName = view.findViewById(R.id.textHabitName)
        habitGoal = view.findViewById(R.id.textHabitGoal)
        todayCount = view.findViewById(R.id.textTodayCount)
        habitUnit = view.findViewById(R.id.textHabitUnit)
        progressBar = view.findViewById(R.id.progressHabit)
        progressPercent = view.findViewById(R.id.textProgressPercent)
        
        recyclerView = view.findViewById(R.id.recyclerViewEntries)
        emptyStateText = view.findViewById(R.id.textEmptyEntries)
        fabAddEntry = view.findViewById(R.id.fabAddEntry)
        progressGraph = view.findViewById(R.id.progressGraph)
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
    
    private fun setupFab() {
        fabAddEntry.setOnClickListener {
            showHabitEntryDialog()
        }
    }
    
    private fun observeViewModel() {
        habitViewModel.selectedHabit.observe(viewLifecycleOwner) { habit ->
            habit?.let {
                updateHabitInfo(it)
                habitEntryAdapter.updateUnit(it.unit)
                val progress = habitViewModel.getHabitProgress(it.id)
                progress?.let { habitProgress ->
                    updateProgress(habitProgress)
                }
                updateEntriesForHabit(it.id)
            }
        }
        
        habitViewModel.habits.observe(viewLifecycleOwner) { habits ->
            val hydrationHabit = habits.find { it.id == habitId }
            if (hydrationHabit != null && habitViewModel.selectedHabit.value == null) {
                habitViewModel.selectHabit(hydrationHabit)
            }
        }
        
        habitViewModel.habitEntries.observe(viewLifecycleOwner) { entries ->
            updateEntriesForHabit(habitId)
            // Update progress when entries change
            val habit = habitViewModel.selectedHabit.value
            if (habit != null) {
                val progress = habitViewModel.getHabitProgress(habit.id)
                progress?.let { habitProgress ->
                    updateProgress(habitProgress)
                }
                // Update graph
                updateGraph(habit.id)
            }
        }
    }
    
    private fun updateEntriesForHabit(habitId: String) {
        val todayEntries = habitViewModel.getTodayEntries(habitId)
        habitEntryAdapter.updateEntries(todayEntries)
        updateEmptyState(todayEntries.isEmpty())
    }
    
    private fun updateHabitInfo(habit: com.example.health.model.Habit) {
        habitIcon.text = habit.icon
        habitName.text = habit.name
        habitGoal.text = "Goal: ${habit.dailyGoal.toInt()} ${habit.unit}"
        habitUnit.text = habit.unit
    }
    
    private fun updateProgress(progress: com.example.health.model.HabitProgress) {
        todayCount.text = progress.todayTotal.toInt().toString()
        
        val progressPercentValue = progress.goalProgress.toInt()
        progressBar.progress = progressPercentValue
        progressPercent.text = "$progressPercentValue% of goal achieved"
        
        // Set progress bar color based on achievement
        val context = requireContext()
        if (progress.isGoalAchieved) {
            progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(context.getColor(android.R.color.holo_green_light)))
        } else {
            progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(context.getColor(R.color.colorPrimary)))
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
        val habit = habitViewModel.selectedHabit.value ?: return
        
        val dialog = HabitEntryDialog.newInstance(habit, entry)
        dialog.setOnSaveListener { habitEntry ->
            if (entry != null) {
                habitViewModel.updateEntry(habitEntry)
            } else {
                habitViewModel.addEntry(habitEntry)
            }
        }
        dialog.show(parentFragmentManager, "HabitEntryDialog")
    }
}
