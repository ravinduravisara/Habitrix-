package com.sliit.wellness.ui.mood

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.sliit.wellness.data.model.MoodEntry
import com.sliit.wellness.databinding.RowMoodBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MoodAdapter : ListAdapter<MoodEntry, MoodAdapter.VH>(DIFF) {
    object DIFF : DiffUtil.ItemCallback<MoodEntry>() {
        override fun areItemsTheSame(oldItem: MoodEntry, newItem: MoodEntry) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: MoodEntry, newItem: MoodEntry) = oldItem == newItem
    }
    inner class VH(val binding: RowMoodBinding) : RecyclerView.ViewHolder(binding.root)

    private val fmt = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = RowMoodBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        holder.binding.txtEmoji.text = item.emoji
        holder.binding.txtNote.text = item.note ?: "(no note)"
        holder.binding.txtTime.text = fmt.format(Date(item.timestamp))
    }
}
