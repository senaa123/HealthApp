package com.example.health.ui.fragment

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.health.R
import com.example.health.model.Habit
import com.example.health.model.HabitProgress
import com.example.health.ui.adapter.HabitAdapter
import com.example.health.ui.dialog.HabitDialog
import com.example.health.ui.viewmodel.HabitViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton

class HabitsFragment : Fragment() {
    
    private lateinit var habitViewModel: HabitViewModel
    private lateinit var habitAdapter: HabitAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyStateText: TextView
    private lateinit var fabAddHabit: FloatingActionButton
    private lateinit var searchEditText: EditText
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_habits, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViews(view)
        setupViewModel()
        setupRecyclerView()
        observeViewModel()
    }
    
    private fun setupViews(view: View) {
        recyclerView = view.findViewById(R.id.recyclerViewHabits)
        emptyStateText = view.findViewById(R.id.textEmptyHabits)
        fabAddHabit = view.findViewById(R.id.fabAddHabit)
        searchEditText = view.findViewById(R.id.editTextSearchHabits)
        
        fabAddHabit.setOnClickListener {
            showAddHabitDialog()
        }
    }
    
    private fun setupViewModel() {
        habitViewModel = ViewModelProvider(this)[HabitViewModel::class.java]
        habitViewModel.initialize(requireContext())
    }
    
    private fun setupRecyclerView() {
        habitAdapter = HabitAdapter(
            habits = emptyList(),
            habitProgresses = emptyList(),
            onHabitClick = { habit ->
                navigateToHabitDetail(habit)
            }
        )
        
        recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = habitAdapter
        }
    }
    
    private fun observeViewModel() {
        habitViewModel.habits.observe(viewLifecycleOwner) { habits ->
            updateHabitsAndProgress(habits)
        }
        
        habitViewModel.habitEntries.observe(viewLifecycleOwner) { entries ->
            // Update progress when entries change
            val habits = habitViewModel.habits.value
            if (habits != null) {
                updateHabitsAndProgress(habits)
            }
        }
        
        // Setup search functionality
        setupSearchFunctionality()
    }
    
    private fun setupSearchFunctionality() {
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val searchQuery = s.toString().trim()
                filterHabits(searchQuery)
            }
            
            override fun afterTextChanged(s: Editable?) {}
        })
    }
    
    private fun filterHabits(searchQuery: String) {
        val allHabits = habitViewModel.habits.value ?: return
        val filteredHabits = if (searchQuery.isEmpty()) {
            allHabits
        } else {
            allHabits.filter { habit ->
                habit.name.contains(searchQuery, ignoreCase = true) ||
                habit.unit.contains(searchQuery, ignoreCase = true)
            }
        }
        updateHabitsAndProgress(filteredHabits)
    }
    
    private fun updateHabitsAndProgress(habits: List<Habit>) {
        val habitProgresses = habits.mapNotNull { habit ->
            habitViewModel.getHabitProgress(habit.id)
        }
        habitAdapter.updateHabits(habits, habitProgresses)
        updateEmptyState(habits.isEmpty())
    }
    
    private fun updateEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            emptyStateText.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
            
            // Update empty state text based on search
            val searchQuery = searchEditText.text.toString().trim()
            if (searchQuery.isNotEmpty()) {
                emptyStateText.text = "No habits found matching \"$searchQuery\""
            } else {
                emptyStateText.text = "No habits found"
            }
        } else {
            emptyStateText.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }
    
    private fun navigateToHabitDetail(habit: Habit) {
        when (habit.type) {
            com.example.health.model.HabitType.HYDRATION -> findNavController().navigate(R.id.hydrationFragment)
            com.example.health.model.HabitType.STEPS -> findNavController().navigate(R.id.stepsFragment)
            com.example.health.model.HabitType.EXERCISE -> findNavController().navigate(R.id.exerciseFragment)
            com.example.health.model.HabitType.SLEEP -> findNavController().navigate(R.id.sleepFragment)
            com.example.health.model.HabitType.CUSTOM -> {
                // Navigate to custom habit detail with habit data
                val bundle = Bundle()
                bundle.putSerializable("habit", habit)
                findNavController().navigate(R.id.customHabitDetailFragment, bundle)
            }
        }
    }
    
    private fun showAddHabitDialog() {
        val dialog = HabitDialog.newInstance()
        dialog.setOnSaveListener { habit ->
            habitViewModel.addHabit(habit)
        }
        dialog.show(parentFragmentManager, "HabitDialog")
    }
}
