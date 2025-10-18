package com.example.health.ui.dialog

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
import com.example.health.model.HabitEntry
import java.util.*

class HabitEntryDialog : DialogFragment() {
    
    private var habit: Habit? = null
    private var habitEntry: HabitEntry? = null
    private var onSaveListener: ((HabitEntry) -> Unit)? = null
    
    private lateinit var valueEditText: EditText
    private lateinit var noteEditText: EditText
    private lateinit var habitNameText: TextView
    private lateinit var habitUnitText: TextView
    
    companion object {
        private const val ARG_HABIT = "habit"
        private const val ARG_HABIT_ENTRY = "habit_entry"
        
        fun newInstance(habit: Habit, habitEntry: HabitEntry? = null): HabitEntryDialog {
            val dialog = HabitEntryDialog()
            val args = Bundle()
            args.putSerializable(ARG_HABIT, habit)
            if (habitEntry != null) {
                args.putSerializable(ARG_HABIT_ENTRY, habitEntry)
            }
            dialog.arguments = args
            return dialog
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            @Suppress("DEPRECATION")
            habit = it.getSerializable(ARG_HABIT) as? Habit
            @Suppress("DEPRECATION")
            habitEntry = it.getSerializable(ARG_HABIT_ENTRY) as? HabitEntry
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_habit_entry, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViews(view)
        setupButtons(view)
        
        // If editing existing entry, populate fields
        habitEntry?.let { entry ->
            valueEditText.setText(entry.value.toString())
            noteEditText.setText(entry.note)
        }
    }
    
    private fun setupViews(view: View) {
        habitNameText = view.findViewById(R.id.textHabitName)
        habitUnitText = view.findViewById(R.id.textHabitUnit)
        valueEditText = view.findViewById(R.id.editTextValue)
        noteEditText = view.findViewById(R.id.editTextNote)
        
        habit?.let { habit ->
            habitNameText.text = habit.name
            habitUnitText.text = habit.unit
            valueEditText.hint = "Enter ${habit.unit}"
        }
    }
    
    private fun setupButtons(view: View) {
        val saveButton: Button = view.findViewById(R.id.buttonSave)
        val cancelButton: Button = view.findViewById(R.id.buttonCancel)
        
        saveButton.setOnClickListener {
            saveHabitEntry()
        }
        
        cancelButton.setOnClickListener {
            dismiss()
        }
    }
    
    private fun saveHabitEntry() {
        val valueText = valueEditText.text.toString().trim()
        val note = noteEditText.text.toString().trim()
        
        if (valueText.isEmpty()) {
            valueEditText.error = "Please enter a value"
            return
        }
        
        val value = valueText.toDoubleOrNull()
        if (value == null || value <= 0) {
            valueEditText.error = "Please enter a valid positive number"
            return
        }
        
        val habit = this.habit ?: return
        
        val entryToSave = habitEntry?.copy(
            value = value,
            note = note
        ) ?: HabitEntry(
            habitId = habit.id,
            value = value,
            note = note
        )
        
        onSaveListener?.invoke(entryToSave)
        dismiss()
    }
    
    fun setOnSaveListener(listener: (HabitEntry) -> Unit) {
        onSaveListener = listener
    }
}
