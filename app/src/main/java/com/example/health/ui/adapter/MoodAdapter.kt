package com.example.health.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.health.R
import com.example.health.model.MoodEntry

class MoodAdapter(
    private var moodEntries: List<MoodEntry>,
    private val onEditClick: (MoodEntry) -> Unit,
    private val onDeleteClick: (MoodEntry) -> Unit
) : RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val emojiText: TextView = itemView.findViewById(R.id.textMoodEmoji)
        val dateText: TextView = itemView.findViewById(R.id.textMoodDate)
        val timeText: TextView = itemView.findViewById(R.id.textMoodTime)
        val noteText: TextView = itemView.findViewById(R.id.textMoodNote)
        val editButton: ImageButton = itemView.findViewById(R.id.buttonEditMood)
        val deleteButton: ImageButton = itemView.findViewById(R.id.buttonDeleteMood)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood_entry, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        val moodEntry = moodEntries[position]
        
        holder.emojiText.text = moodEntry.emoji
        holder.dateText.text = moodEntry.getFormattedDate()
        holder.timeText.text = moodEntry.getFormattedTime()
        
        if (moodEntry.note.isNotEmpty()) {
            holder.noteText.text = moodEntry.note
            holder.noteText.visibility = View.VISIBLE
        } else {
            holder.noteText.visibility = View.GONE
        }
        
        holder.editButton.setOnClickListener {
            onEditClick(moodEntry)
        }
        
        holder.deleteButton.setOnClickListener {
            onDeleteClick(moodEntry)
        }
    }

    override fun getItemCount(): Int = moodEntries.size

    fun updateMoodEntries(newMoodEntries: List<MoodEntry>) {
        moodEntries = newMoodEntries
        notifyDataSetChanged()
    }
}

