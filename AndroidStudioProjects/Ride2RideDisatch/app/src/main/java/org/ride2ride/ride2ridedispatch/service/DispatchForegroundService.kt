package org.ride2ride.ride2ridedispatch.service

import android.app.*
import android.content.Intent
import android.os.IBinder
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.app.NotificationCompat
import org.ride2ride.ride2ridedispatch.R
import timber.log.Timber

/**
 * RIDE2RIDE DISPATCH - FOREGROUND SERVICE
 * Logic: Persistent lifecycle management for the monitoring session.
 * PROTOCOL: FULL FILE ONLY.
 */
class DispatchForegroundService : Service() {

    private val CHANNEL_ID = "Ride2Ride_Dispatch_Channel"

    // Anchor storage for the engine
    private var t1: String = ""
    private var t2: String = ""
    private var bot: String = ""
    private var shiftId: String = ""

    companion object {
        // The "instance" that ScoutAccessibilityService is looking for
        var instance: DispatchForegroundService? = null
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        Timber.d("Service Instance Created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createNotificationChannel()

        shiftId = intent?.getStringExtra("SHIFT_ID") ?: "UNKNOWN"
        t1 = intent?.getStringExtra("TOP_ANCHOR_1") ?: ""
        t2 = intent?.getStringExtra("TOP_ANCHOR_2") ?: ""
        bot = intent?.getStringExtra("BOTTOM_ANCHOR") ?: ""

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Ride2Ride Monitoring Active")
            .setContentText("Shift: $shiftId")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()

        startForeground(1, notification)
        return START_STICKY
    }

    /**
     * Logic called by ScoutAccessibilityService.
     * Receives the raw screen node and passes it to the OCR/Parser.
     */
    fun handleNewTripCapture(rootNode: AccessibilityNodeInfo) {
        Timber.d("New screen capture received for Shift: $shiftId")
        // Logic: Pass rootNode to the ScoutParser using the t1, t2, bot anchors
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null // Prevent memory leaks
        Timber.d("Service Instance Destroyed")
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        val serviceChannel = NotificationChannel(
            CHANNEL_ID,
            "Dispatch Service Channel",
            NotificationManager.IMPORTANCE_LOW
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(serviceChannel)
    }
}