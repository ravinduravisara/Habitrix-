package com.sliit.wellness.share

import android.content.Context
import android.content.Intent
import com.sliit.wellness.R
import com.sliit.wellness.data.prefs.PrefStore
import com.sliit.wellness.data.repo.MoodRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ShareUtils {
    fun shareMoodSummary(context: Context) {
        val repo = MoodRepository.getInstance(context)
        val list = repo.getAll().take(10)
        val fmt = SimpleDateFormat("MMM d HH:mm", Locale.getDefault())
        val body = buildString {
            append("Recent moods:\n")
            list.forEach { append("${fmt.format(Date(it.timestamp))}: ${it.emoji} ${it.note ?: ""}\n") }
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.share_mood_subject))
            putExtra(Intent.EXTRA_TEXT, body)
        }
        context.startActivity(Intent.createChooser(intent, context.getString(R.string.share_mood_subject)))
    }
}
