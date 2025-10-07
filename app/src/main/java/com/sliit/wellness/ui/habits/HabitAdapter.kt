package com.sliit.wellness.ui.habits

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.sliit.wellness.R
import com.sliit.wellness.data.model.Habit
import com.sliit.wellness.databinding.RowHabitBinding
import kotlin.math.roundToInt

class HabitAdapter(
    private val onIncrement: (Habit) -> Unit,
    private val onDelete: (Habit) -> Unit,
    private val onEdit: (Habit) -> Unit
) : ListAdapter<Habit, HabitAdapter.VH>(DIFF) {
    object DIFF : DiffUtil.ItemCallback<Habit>() {
        override fun areItemsTheSame(oldItem: Habit, newItem: Habit) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Habit, newItem: Habit) = oldItem == newItem
    }

    inner class VH(val binding: RowHabitBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = RowHabitBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        val ctx = holder.itemView.context
        holder.binding.habitTitle.text = item.title
        // Enable marquee auto-scroll
        holder.binding.habitTitle.isSelected = true
        holder.binding.habitProgress.text = ctx.getString(R.string.habit_row_progress_fmt, item.completionsToday, item.targetPerDay)
        val target = item.targetPerDay.coerceAtLeast(0)
        val done = item.completionsToday.coerceAtMost(target)
        val percent = if (target > 0) ((done * 100f) / target).roundToInt() else 0
        holder.binding.habitProgressIndicator.setProgressCompat(percent, true)
        holder.binding.habitProgressIndicator.contentDescription = ctx.getString(R.string.habits_daily_progress_percent_fmt, percent)
        holder.binding.habitPercent.text = ctx.getString(R.string.habit_row_percent_fmt, percent)
        val goalReached = target > 0 && done >= target
        holder.binding.habitHint.text = if (goalReached) ctx.getString(R.string.habit_goal_reached) else ctx.getString(R.string.tap_plus_to_increment)
        holder.binding.btnIncrement.apply {
            isEnabled = !goalReached
            alpha = if (goalReached) 0.5f else 1f
            setOnClickListener { if (!goalReached) onIncrement(item) }
        }
        holder.binding.btnEdit.setOnClickListener { onEdit(item) }
        holder.binding.btnDelete.setOnClickListener { onDelete(item) }
    }
}
