package com.example.health.ui.fragment

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.health.R
import com.example.health.model.Habit
import com.example.health.model.MoodEntry
import com.example.health.ui.adapter.IncompleteHabitAdapter
import com.example.health.ui.dialog.HabitEntryDialog
import com.example.health.ui.dialog.MoodEntryDialog
import com.example.health.ui.view.DonutChartView
import com.example.health.ui.viewmodel.HabitViewModel
import com.example.health.ui.viewmodel.MoodViewModel
import com.example.health.ui.viewmodel.SettingsViewModel

class DashboardFragment : Fragment() {
    
    private lateinit var habitViewModel: HabitViewModel
    private lateinit var moodViewModel: MoodViewModel
    private lateinit var settingsViewModel: SettingsViewModel
    private lateinit var incompleteHabitAdapter: IncompleteHabitAdapter
    
    // UI elements
    private lateinit var searchEditText: EditText
    private lateinit var moodEmoji: TextView
    private lateinit var greetingText: TextView
    private lateinit var moodNote: TextView
    private lateinit var moodTime: TextView
    private lateinit var addMoodButton: Button
    private lateinit var donutChart: DonutChartView
    private lateinit var progressPercent: TextView
    private lateinit var completedHabits: TextView
    private lateinit var recyclerViewIncomplete: RecyclerView
    private lateinit var noIncompleteHabits: TextView
    private lateinit var seeAllText: TextView
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViews(view)
        setupViewModels()
        setupRecyclerView()
        setupSearch()
        observeViewModels()
        setupClickListeners()
    }
    
    private fun setupViews(view: View) {
        greetingText = view.findViewById(R.id.textGreeting)
        searchEditText = view.findViewById(R.id.editTextSearch)
        moodEmoji = view.findViewById(R.id.textMoodEmoji)
        moodNote = view.findViewById(R.id.textMoodNote)
        moodTime = view.findViewById(R.id.textMoodTime)
        addMoodButton = view.findViewById(R.id.buttonAddMood)
        donutChart = view.findViewById(R.id.donutChart)
        progressPercent = view.findViewById(R.id.textProgressPercent)
        completedHabits = view.findViewById(R.id.textCompletedHabits)
        recyclerViewIncomplete = view.findViewById(R.id.recyclerViewIncompleteHabits)
        noIncompleteHabits = view.findViewById(R.id.textNoIncompleteHabits)
        seeAllText = view.findViewById(R.id.textSeeAll)
    }
    
    private fun setupViewModels() {
        habitViewModel = ViewModelProvider(this)[HabitViewModel::class.java]
        moodViewModel = ViewModelProvider(requireActivity())[MoodViewModel::class.java]
        settingsViewModel = ViewModelProvider(requireActivity())[SettingsViewModel::class.java]
        
        habitViewModel.initialize(requireContext())
    }
    
    private fun setupRecyclerView() {
        incompleteHabitAdapter = IncompleteHabitAdapter(
            habits = emptyList(),
            habitProgresses = emptyList(),
            onQuickAddClick = { habit ->
                showQuickAddDialog(habit)
            },
            onHabitClick = { habit ->
                navigateToHabitDetail(habit)
            }
        )
        
        recyclerViewIncomplete.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = incompleteHabitAdapter
        }
    }
    
    private fun setupSearch() {
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                filterHabits(s.toString())
            }
        })
    }
    
    private fun observeViewModels() {
        // Observe settings data
        settingsViewModel.userName.observe(viewLifecycleOwner) { name ->
            greetingText.text = name
        }
        
        // Observe mood data
        moodViewModel.latestMood.observe(viewLifecycleOwner) { moodEntry ->
            updateMoodDisplay(moodEntry)
        }
        
        // Observe habits and progress
        habitViewModel.habits.observe(viewLifecycleOwner) { habits ->
            updateDashboardData(habits)
        }
        
        habitViewModel.habitEntries.observe(viewLifecycleOwner) { entries ->
            val habits = habitViewModel.habits.value
            if (habits != null) {
                updateDashboardData(habits)
            }
        }
    }
    
    private fun setupClickListeners() {
        addMoodButton.setOnClickListener {
            showMoodDialog()
        }
        
        seeAllText.setOnClickListener {
            findNavController().navigate(R.id.nav_habits)
        }
    }
    
    private fun updateMoodDisplay(moodEntry: MoodEntry?) {
        if (moodEntry != null) {
            moodEmoji.text = moodEntry.emoji
            moodNote.text = moodEntry.note.ifEmpty { "No note added" }
            moodTime.text = "Added ${moodEntry.getFormattedTime()}"
        } else {
            moodEmoji.text = "😊"
            moodNote.text = "No mood logged today"
            moodTime.text = "Tap to add your mood"
        }
    }
    
    private fun updateDashboardData(habits: List<Habit>) {
        val habitProgresses = habits.mapNotNull { habit ->
            habitViewModel.getHabitProgress(habit.id)
        }
        
        // Calculate overall progress
        val completedCount = habitProgresses.count { it.isGoalAchieved }
        val totalCount = habits.size
        val overallProgress = if (totalCount > 0) (completedCount.toFloat() / totalCount) * 100 else 0f
        
        // Update donut chart
        donutChart.setProgress(overallProgress)
        progressPercent.text = "${overallProgress.toInt()}%"
        completedHabits.text = "$completedCount of $totalCount habits completed"
        
        // Update incomplete habits
        val incompleteHabits = habits.filter { habit ->
            val progress = habitViewModel.getHabitProgress(habit.id)
            progress?.isGoalAchieved != true
        }
        
        val incompleteProgresses = incompleteHabits.mapNotNull { habit ->
            habitViewModel.getHabitProgress(habit.id)
        }
        
        if (incompleteHabits.isEmpty()) {
            recyclerViewIncomplete.visibility = View.GONE
            noIncompleteHabits.visibility = View.VISIBLE
        } else {
            recyclerViewIncomplete.visibility = View.VISIBLE
            noIncompleteHabits.visibility = View.GONE
            incompleteHabitAdapter.updateHabits(incompleteHabits, incompleteProgresses)
        }
    }
    
    private fun filterHabits(query: String) {
        val allHabits = habitViewModel.habits.value ?: emptyList()
        val filteredHabits = if (query.isEmpty()) {
            allHabits
        } else {
            allHabits.filter { habit ->
                habit.name.contains(query, ignoreCase = true) ||
                habit.unit.contains(query, ignoreCase = true)
            }
        }
        
        val habitProgresses = filteredHabits.mapNotNull { habit ->
            habitViewModel.getHabitProgress(habit.id)
        }
        
        incompleteHabitAdapter.updateHabits(filteredHabits, habitProgresses)
    }
    
    private fun showMoodDialog() {
        val dialog = MoodEntryDialog.newInstance()
        dialog.setOnSaveListener { moodEntry ->
            moodViewModel.addMoodEntry(moodEntry.emoji, moodEntry.note)
        }
        dialog.show(parentFragmentManager, "MoodEntryDialog")
    }
    
    private fun showQuickAddDialog(habit: Habit) {
        val dialog = HabitEntryDialog.newInstance(habit)
        dialog.setOnSaveListener { entry ->
            habitViewModel.addEntry(entry)
        }
        dialog.show(parentFragmentManager, "HabitEntryDialog")
    }
    
    private fun navigateToHabitDetail(habit: Habit) {
        when (habit.type) {
            com.example.health.model.HabitType.HYDRATION -> findNavController().navigate(R.id.hydrationFragment)
            com.example.health.model.HabitType.STEPS -> findNavController().navigate(R.id.stepsFragment)
            com.example.health.model.HabitType.EXERCISE -> findNavController().navigate(R.id.exerciseFragment)
            com.example.health.model.HabitType.SLEEP -> findNavController().navigate(R.id.sleepFragment)
            com.example.health.model.HabitType.CUSTOM -> {
                val bundle = Bundle()
                bundle.putSerializable("habit", habit)
                findNavController().navigate(R.id.customHabitDetailFragment, bundle)
            }
        }
    }
}

