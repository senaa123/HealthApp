package com.example.health.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.health.R
import com.example.health.model.HabitEntry

class HabitEntryAdapter(
    private var entries: List<HabitEntry> = emptyList(),
    private val onEditClick: (HabitEntry) -> Unit,
    private val onDeleteClick: (HabitEntry) -> Unit
) : RecyclerView.Adapter<HabitEntryAdapter.HabitEntryViewHolder>() {

    private var unitLabel: String = ""

    class HabitEntryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val valueText: TextView = itemView.findViewById(R.id.textEntryValue)
        val unitText: TextView = itemView.findViewById(R.id.textEntryUnit)
        val timeText: TextView = itemView.findViewById(R.id.textEntryTime)
        val noteText: TextView = itemView.findViewById(R.id.textEntryNote)
        val editButton: ImageButton = itemView.findViewById(R.id.buttonEditEntry)
        val deleteButton: ImageButton = itemView.findViewById(R.id.buttonDeleteEntry)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitEntryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit_entry, parent, false)
        return HabitEntryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitEntryViewHolder, position: Int) {
        val entry = entries[position]

        holder.valueText.text = entry.value.toString()
        holder.unitText.text = unitLabel
        holder.timeText.text = entry.getFormattedTime()
        holder.noteText.text = entry.note.ifEmpty { "No note" }

        holder.editButton.setOnClickListener {
            onEditClick(entry)
        }

        holder.deleteButton.setOnClickListener {
            onDeleteClick(entry)
        }
    }

    override fun getItemCount(): Int = entries.size

    fun updateEntries(newEntries: List<HabitEntry>) {
        entries = newEntries
        notifyDataSetChanged()
    }

    fun updateUnit(newUnitLabel: String) {
        unitLabel = newUnitLabel
        notifyDataSetChanged()
    }
}
