package com.example.health.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.health.R
import com.example.health.model.Habit
import com.example.health.model.HabitProgress

class HabitAdapter(
    private var habits: List<Habit> = emptyList(),
    private var habitProgresses: List<HabitProgress> = emptyList(),
    private val onHabitClick: (Habit) -> Unit
) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val habitIcon: TextView = itemView.findViewById(R.id.textHabitIcon)
        val habitName: TextView = itemView.findViewById(R.id.textHabitName)
        val habitGoal: TextView = itemView.findViewById(R.id.textHabitGoal)
        val todayCount: TextView = itemView.findViewById(R.id.textTodayCount)
        val habitUnit: TextView = itemView.findViewById(R.id.textHabitUnit)
        val progressBar: ProgressBar = itemView.findViewById(R.id.progressHabit)
        val progressPercent: TextView = itemView.findViewById(R.id.textProgressPercent)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit_card, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        val progress = habitProgresses.find { it.habitId == habit.id }

        holder.habitIcon.text = habit.icon
        holder.habitName.text = habit.name
        holder.habitGoal.text = "Goal: ${habit.dailyGoal.toInt()} ${habit.unit}"
        holder.habitUnit.text = habit.unit

        if (progress != null) {
            holder.todayCount.text = progress.todayTotal.toInt().toString()
            
            val progressPercentValue = progress.goalProgress.toInt()
            holder.progressBar.progress = progressPercentValue
            holder.progressPercent.text = "$progressPercentValue% of goal achieved"
            
            // Set progress bar color based on achievement
            val context = holder.itemView.context
            if (progress.isGoalAchieved) {
                holder.progressBar.setProgressTintList(
                    android.content.res.ColorStateList.valueOf(
                        context.getColor(android.R.color.holo_green_light)
                    )
                )
            } else {
                holder.progressBar.setProgressTintList(
                    android.content.res.ColorStateList.valueOf(
                        context.getColor(R.color.colorPrimary)
                    )
                )
            }
        } else {
            holder.todayCount.text = "0"
            holder.progressBar.progress = 0
            holder.progressPercent.text = "0% of goal achieved"
        }

        holder.itemView.setOnClickListener {
            onHabitClick(habit)
        }
    }

    override fun getItemCount(): Int = habits.size

    fun updateHabits(newHabits: List<Habit>, newProgresses: List<HabitProgress>) {
        habits = newHabits
        habitProgresses = newProgresses
        notifyDataSetChanged()
    }
}
