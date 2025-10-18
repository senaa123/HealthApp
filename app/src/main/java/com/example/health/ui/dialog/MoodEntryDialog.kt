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
import com.example.health.model.MoodEntry

class MoodEntryDialog : DialogFragment() {
    
    private var moodEntry: MoodEntry? = null
    private var onSaveListener: ((MoodEntry) -> Unit)? = null
    
    private lateinit var emojiButtons: List<Button>
    private lateinit var noteEditText: EditText
    private lateinit var selectedEmoji: String
    
    companion object {
        private const val ARG_MOOD_ENTRY = "mood_entry"
        
        fun newInstance(moodEntry: MoodEntry? = null): MoodEntryDialog {
            val dialog = MoodEntryDialog()
            if (moodEntry != null) {
                val args = Bundle()
                args.putSerializable(ARG_MOOD_ENTRY, moodEntry)
                dialog.arguments = args
            }
            return dialog
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            @Suppress("DEPRECATION")
            moodEntry = it.getSerializable(ARG_MOOD_ENTRY) as? MoodEntry
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_mood_entry, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViews(view)
        setupEmojiButtons()
        setupButtons(view)
        
        // If editing existing entry, populate fields
        moodEntry?.let { entry ->
            selectedEmoji = entry.emoji
            noteEditText.setText(entry.note)
            updateEmojiSelection()
        } ?: run {
            selectedEmoji = "😀" // Default emoji
            updateEmojiSelection()
        }
    }
    
    private fun setupViews(view: View) {
        noteEditText = view.findViewById(R.id.editTextNote)
        
        emojiButtons = listOf(
            view.findViewById(R.id.buttonEmoji1),
            view.findViewById(R.id.buttonEmoji2),
            view.findViewById(R.id.buttonEmoji3),
            view.findViewById(R.id.buttonEmoji4),
            view.findViewById(R.id.buttonEmoji5),
            view.findViewById(R.id.buttonEmoji6),
            view.findViewById(R.id.buttonEmoji7),
            view.findViewById(R.id.buttonEmoji8)
        )
    }
    
    private fun setupEmojiButtons() {
        val emojis = listOf("😀", "😢", "😡", "😴", "🤩", "😌", "😰", "😤")
        
        emojiButtons.forEachIndexed { index, button ->
            button.text = emojis[index]
            button.setOnClickListener {
                selectedEmoji = emojis[index]
                updateEmojiSelection()
            }
        }
    }
    
    private fun updateEmojiSelection() {
        emojiButtons.forEach { button ->
            button.isSelected = button.text.toString() == selectedEmoji
        }
    }
    
    private fun setupButtons(view: View) {
        val saveButton: Button = view.findViewById(R.id.buttonSave)
        val cancelButton: Button = view.findViewById(R.id.buttonCancel)
        
        saveButton.setOnClickListener {
            saveMoodEntry()
        }
        
        cancelButton.setOnClickListener {
            dismiss()
        }
    }
    
    private fun saveMoodEntry() {
        val note = noteEditText.text.toString().trim()
        
        val entryToSave = moodEntry?.copy(
            emoji = selectedEmoji,
            note = note
        ) ?: MoodEntry(
            emoji = selectedEmoji,
            note = note
        )
        
        onSaveListener?.invoke(entryToSave)
        dismiss()
    }
    
    fun setOnSaveListener(listener: (MoodEntry) -> Unit) {
        onSaveListener = listener
    }
}

