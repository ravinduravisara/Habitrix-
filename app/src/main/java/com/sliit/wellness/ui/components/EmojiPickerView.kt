package com.sliit.wellness.ui.components

import android.content.Context
import android.util.AttributeSet
import android.widget.LinearLayout
import android.widget.TextView

/** Simple placeholder emoji picker; in a real version this would be interactive. */
class EmojiPickerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : LinearLayout(context, attrs, defStyle) {

    init {
        orientation = HORIZONTAL
        val tv = TextView(context)
        tv.text = "😀 😐 😢"
        addView(tv)
    }
}
