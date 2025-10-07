package com.sliit.wellness.ui.habits

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.sliit.wellness.R
import com.sliit.wellness.data.model.Habit
import com.sliit.wellness.databinding.DialogAddEditHabitBinding

class AddEditHabitDialog(
    private val existing: Habit? = null,
    private val onSubmit: (title: String, target: Int) -> Unit
) : DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val binding = DialogAddEditHabitBinding.inflate(LayoutInflater.from(context))
        // Pre-fill if editing
        existing?.let { h ->
            binding.editTitle.setText(h.title)
            binding.editTarget.setText(h.targetPerDay.toString())
        }
        val titleRes = if (existing == null) R.string.habit_add else R.string.habit_edit
        return AlertDialog.Builder(requireContext())
            .setTitle(titleRes)
            .setView(binding.root)
            .setPositiveButton(R.string.action_save) { _, _ ->
                val title = binding.editTitle.text?.toString().orEmpty().ifBlank { getString(R.string.habit_title_hint) }
                val target = binding.editTarget.text?.toString()?.toIntOrNull()?.takeIf { it >= 0 } ?: 1
                onSubmit(title, target)
            }
            .setNegativeButton(R.string.action_cancel, null)
            .create()
    }
}
