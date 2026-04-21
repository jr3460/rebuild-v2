package org.ride2ride.ride2ridedispatch

import android.app.Application
import timber.log.Timber

// We will build this custom logging class in a future step
import org.ride2ride.ride2ridedispatch.logging.FileLoggingTree

class Ride2RideApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        // Initialize Timber Logging Infrastructure
        if (BuildConfig.DEBUG) {
            // Standard debug tree for real-time Logcat monitoring during development
            Timber.plant(Timber.DebugTree())
        }

        // Custom flight recorder to capture WARN and ERROR events to local storage
        // Critical for post-shift debugging of the OCR and Accessibility Service
        Timber.plant(FileLoggingTree(this))

        Timber.i("Ride2RideApplication initialized. Global logging is active.")
    }
}