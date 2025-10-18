package com.example.health.ui.dialog

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.example.health.R
import com.example.health.model.Habit
import com.example.health.model.HabitType
import java.util.UUID

class HabitDialog : DialogFragment() {
    
    private var habit: Habit? = null
    private var onSaveListener: ((Habit) -> Unit)? = null
    
    private lateinit var nameEditText: EditText
    private lateinit var unitEditText: EditText
    private lateinit var goalEditText: EditText
    private lateinit var titleText: TextView
    
    companion object {
        private const val ARG_HABIT = "habit"
        
        fun newInstance(habit: Habit? = null): HabitDialog {
            val dialog = HabitDialog()
            if (habit != null) {
                val args = Bundle()
                args.putSerializable(ARG_HABIT, habit)
                dialog.arguments = args
            }
            return dialog
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            @Suppress("DEPRECATION")
            habit = it.getSerializable(ARG_HABIT) as? Habit
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_habit, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViews(view)
        setupButtons(view)
        
        // If editing existing habit, populate fields
        habit?.let { habit ->
            nameEditText.setText(habit.name)
            unitEditText.setText(habit.unit)
            goalEditText.setText(habit.dailyGoal.toString())
            titleText.text = "Edit Habit"
        }
    }
    
    private fun setupViews(view: View) {
        titleText = view.findViewById(R.id.textTitle)
        nameEditText = view.findViewById(R.id.editTextHabitName)
        unitEditText = view.findViewById(R.id.editTextHabitUnit)
        goalEditText = view.findViewById(R.id.editTextDailyGoal)
        
        // Set hints
        nameEditText.hint = "e.g., Meditation, Reading, Walking"
        unitEditText.hint = "e.g., minutes, pages, km"
        goalEditText.hint = "e.g., 30, 10, 5"
    }
    
    private fun setupButtons(view: View) {
        val saveButton: Button = view.findViewById(R.id.buttonSave)
        val cancelButton: Button = view.findViewById(R.id.buttonCancel)
        
        saveButton.setOnClickListener {
            saveHabit()
        }
        
        cancelButton.setOnClickListener {
            dismiss()
        }
    }
    
    private fun saveHabit() {
        val name = nameEditText.text.toString().trim()
        val unit = unitEditText.text.toString().trim()
        val goalText = goalEditText.text.toString().trim()
        
        if (name.isEmpty()) {
            nameEditText.error = "Please enter habit name"
            return
        }
        
        if (unit.isEmpty()) {
            unitEditText.error = "Please enter measurement unit"
            return
        }
        
        if (goalText.isEmpty()) {
            goalEditText.error = "Please enter daily goal"
            return
        }
        
        val goal = goalText.toDoubleOrNull()
        if (goal == null || goal <= 0) {
            goalEditText.error = "Please enter a valid positive number"
            return
        }
        
        val habitToSave = habit?.copy(
            name = name,
            unit = unit,
            dailyGoal = goal
        ) ?: Habit(
            id = UUID.randomUUID().toString(),
            name = name,
            icon = "📝", // Default icon for custom habits
            unit = unit,
            dailyGoal = goal,
            type = HabitType.CUSTOM
        )
        
        onSaveListener?.invoke(habitToSave)
        dismiss()
    }
    
    fun setOnSaveListener(listener: (Habit) -> Unit) {
        onSaveListener = listener
    }
}
