package com.example.health.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.health.R
import com.example.health.model.Habit
import com.example.health.model.HabitProgress

class IncompleteHabitAdapter(
    private var habits: List<Habit>,
    private var habitProgresses: List<HabitProgress>,
    private val onQuickAddClick: (Habit) -> Unit,
    private val onHabitClick: (Habit) -> Unit
) : RecyclerView.Adapter<IncompleteHabitAdapter.IncompleteHabitViewHolder>() {
    
    inner class IncompleteHabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val icon: TextView = itemView.findViewById(R.id.textHabitIcon)
        val name: TextView = itemView.findViewById(R.id.textHabitName)
        val goal: TextView = itemView.findViewById(R.id.textHabitGoal)
        val progress: TextView = itemView.findViewById(R.id.textProgress)
        val quickAddButton: Button = itemView.findViewById(R.id.buttonQuickAdd)
        
        init {
            itemView.setOnClickListener {
                onHabitClick(habits[adapterPosition])
            }
            
            quickAddButton.setOnClickListener {
                onQuickAddClick(habits[adapterPosition])
            }
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IncompleteHabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_incomplete_habit, parent, false)
        return IncompleteHabitViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: IncompleteHabitViewHolder, position: Int) {
        val habit = habits[position]
        val progress = habitProgresses.find { it.habitId == habit.id }
        
        holder.icon.text = habit.icon
        holder.name.text = habit.name
        holder.goal.text = "Goal: ${habit.dailyGoal.toInt()} ${habit.unit}"
        
        if (progress != null) {
            val currentValue = progress.todayTotal.toInt()
            val goalValue = habit.dailyGoal.toInt()
            holder.progress.text = "$currentValue/$goalValue"
        } else {
            holder.progress.text = "0/${habit.dailyGoal.toInt()}"
        }
    }
    
    override fun getItemCount(): Int = habits.size
    
    fun updateHabits(newHabits: List<Habit>, newHabitProgresses: List<HabitProgress>) {
        habits = newHabits
        habitProgresses = newHabitProgresses
        notifyDataSetChanged()
    }
}
