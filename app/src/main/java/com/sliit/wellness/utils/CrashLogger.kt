package com.sliit.wellness.utils

import android.content.Context
import android.util.Log
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CrashLogger {
    private const val FILE_NAME = "crash_log.txt"
    private val timeFmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)

    @Synchronized
    fun logException(context: Context, throwable: Throwable) {
        try {
            val dir = context.filesDir
            val file = File(dir, FILE_NAME)
            val sw = StringWriter()
            throwable.printStackTrace(PrintWriter(sw))
            val entry = buildString {
                append("==== CRASH @ ").append(timeFmt.format(Date())).append(" ===\n")
                append(sw.toString()).append("\n")
            }
            file.appendText(entry)
        } catch (e: Exception) {
            Log.e("CrashLogger", "Unable to write crash log", e)
        }
    }

    fun readAll(context: Context): String = try {
        File(context.filesDir, FILE_NAME).takeIf { it.exists() }?.readText() ?: "(no crashes logged)"
    } catch (e: Exception) { "(error reading crash log: ${e.message})" }

    fun clear(context: Context) { try { File(context.filesDir, FILE_NAME).delete() } catch (_: Exception) {} }
}
