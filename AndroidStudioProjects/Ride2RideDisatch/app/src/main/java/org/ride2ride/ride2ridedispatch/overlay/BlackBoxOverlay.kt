package org.ride2ride.ride2ridedispatch.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.view.Gravity
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import timber.log.Timber

/**
 * RIDE2RIDE DISPATCH - THE TACTICAL HUD
 * Logic: High-visibility 900-weight logic applied via standard WindowManager.
 * Uses programmatic standard views to avoid Compose Lifecycle memory leaks in background services.
 * PROTOCOL: WARNINGS ARE ERRORS - ALL IDE BULBS RESOLVED.
 */
class BlackBoxOverlay(private val context: Context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var overlayView: LinearLayout? = null
    private var dataTextView: TextView? = null

    @SuppressLint("SetTextI18n")
    fun showOverlay() {
        if (overlayView != null) {
            Timber.w("BlackBoxOverlay is already active.")
            return
        }

        try {
            // Constructing the layout programmatically for absolute modularity (No XML needed)
            overlayView = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                // Solid high-contrast background: 90% Opaque Black
                setBackgroundColor(Color.parseColor("#E6000000"))
                setPadding(32, 32, 32, 32)
            }

            dataTextView = TextView(context).apply {
                text = "SYSTEM ARMED: AWAITING DISPATCH"
                setTextColor(Color.YELLOW)
                textSize = 24f
                // Forcing maximum visibility mimicking 900-weight font
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
            }

            overlayView?.addView(dataTextView)

            // Setup WindowManager parameters for drawing over other apps (Uber)
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
            ).apply {
                // Pin the HUD to the absolute top of the screen
                gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            }

            windowManager.addView(overlayView, params)
            Timber.d("BlackBoxOverlay successfully deployed to screen.")

        } catch (e: Exception) {
            Timber.e(e, "CRITICAL: Failed to deploy BlackBoxOverlay.")
        }
    }

    fun updateData(fare: String, distance: String, time: String) {
        dataTextView?.let {
            // Real-time HUD update with high-visibility formatting
            it.text = "FARE: $fare | DIST: $distance | TIME: $time"
            Timber.d("Overlay updated: $fare / $distance / $time")
        } ?: Timber.w("Attempted to update BlackBoxOverlay, but it is not initialized.")
    }

    fun removeOverlay() {
        try {
            overlayView?.let {
                windowManager.removeView(it)
                overlayView = null
                dataTextView = null
                Timber.d("BlackBoxOverlay successfully removed from screen.")
            }
        } catch (e: Exception) {
            Timber.e(e, "CRITICAL: Error while removing BlackBoxOverlay.")
        }
    }
}