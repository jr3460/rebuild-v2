package org.ride2ride.ride2ridedispatch.logging

import android.content.Context
import android.util.Log
import timber.log.Timber
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FileLoggingTree(private val context: Context) : Timber.DebugTree() {

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        // Continue pushing everything to the standard Logcat for live debugging
        super.log(priority, tag, message, t)

        // Only intercept and save WARN and ERROR events to the persistent file
        if (priority == Log.WARN || priority == Log.ERROR) {
            writeToFile(priority, tag, message, t)
        }
    }

    private fun writeToFile(priority: Int, tag: String?, message: String, t: Throwable?) {
        try {
            // Target file: ScoutService_CrashLog.txt
            val logFile = File(context.filesDir, "ScoutService_CrashLog.txt")

            // 5MB Safety Cap to prevent storage bloat on the tablet
            if (logFile.exists() && logFile.length() > 5 * 1024 * 1024) {
                logFile.delete()
            }

            val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
            val level = if (priority == Log.ERROR) "ERROR" else "WARN"
            val logTag = tag ?: "Ride2Ride"

            val logEntry = "$timestamp [$level] $logTag: $message\n"

            // Append mode is true so we don't overwrite previous shift logs
            val writer = FileWriter(logFile, true)
            writer.append(logEntry)

            // If there is an actual crash stack trace, append it to the file
            t?.let {
                writer.append(Log.getStackTraceString(it) + "\n")
            }

            writer.flush()
            writer.close()

        } catch (e: Exception) {
            // Fallback to absolute standard logging if the file system fails
            Log.e("FileLoggingTree", "CRITICAL: Failed to write to local crash log", e)
        }
    }
}