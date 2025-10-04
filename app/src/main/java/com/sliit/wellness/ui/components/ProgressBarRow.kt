package com.sliit.wellness.ui.components

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import com.sliit.wellness.R

class ProgressBarRow @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : LinearLayout(context, attrs, defStyle) {

    private val title: TextView
    private val progress: ProgressBar

    init {
        orientation = VERTICAL
        LayoutInflater.from(context).inflate(R.layout.widget_progress_bar_row, this, true)
        title = findViewById(R.id.progressTitle)
        progress = findViewById(R.id.progressBar)
    }

    fun setData(label: String, percent: Int) {
        title.text = label
        progress.progress = percent.coerceIn(0, 100)
    }
}
