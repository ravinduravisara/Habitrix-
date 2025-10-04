package com.sliit.wellness.utils

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object DateTime {
    private val timeFmt = DateTimeFormatter.ofPattern("HH:mm")
    fun formatTime(millis: Long): String = Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .format(timeFmt)
}
