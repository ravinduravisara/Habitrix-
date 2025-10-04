package com.sliit.wellness.ui.habits

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.sliit.wellness.databinding.DialogAddEditHabitBinding

class AddEditHabitDialog(private val onSubmit: (title: String, target: Int) -> Unit) : DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val binding = DialogAddEditHabitBinding.inflate(LayoutInflater.from(context))
        return AlertDialog.Builder(requireContext())
            .setTitle("Add Habit")
            .setView(binding.root)
            .setPositiveButton("Save") { _, _ ->
                val title = binding.editTitle.text?.toString().orEmpty().ifBlank { "Habit" }
                val target = binding.editTarget.text?.toString()?.toIntOrNull() ?: 1
                onSubmit(title, target)
            }
            .setNegativeButton("Cancel", null)
            .create()
    }
}
