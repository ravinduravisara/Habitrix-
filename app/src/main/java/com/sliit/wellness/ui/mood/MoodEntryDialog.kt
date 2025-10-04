package com.sliit.wellness.ui.mood

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.sliit.wellness.databinding.DialogMoodEntryBinding

class MoodEntryDialog(private val onSubmit: (emoji: String, note: String?) -> Unit) : DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val binding = DialogMoodEntryBinding.inflate(LayoutInflater.from(context))
        return AlertDialog.Builder(requireContext())
            .setTitle("Mood Entry")
            .setView(binding.root)
            .setPositiveButton("Save") { _, _ ->
                val emoji = binding.editEmoji.text?.toString().takeUnless { it.isNullOrBlank() } ?: "😊"
                val note = binding.editNote.text?.toString()?.takeIf { it.isNotBlank() }
                onSubmit(emoji, note)
            }
            .setNegativeButton("Cancel", null)
            .create()
    }
}
