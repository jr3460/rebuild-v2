package org.ride2ride.ride2ridedispatch.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import timber.log.Timber

/**
 * RIDE2RIDE DISPATCH - THE ENTRY POINT
 * Logic: Strictly a pass-through service. All heavy lifting is delegated to DispatchForegroundService.
 * PROTOCOL: WARNINGS ARE ERRORS - ALL IDE BULBS RESOLVED.
 */
class ScoutAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        Timber.d("ScoutAccessibilityService Connected and Armed.")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        // We only care about window state changes or content changes from the targeted app
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED ||
            event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {

            val rootNode = rootInActiveWindow
            if (rootNode != null) {
                // Pass the raw screen directly to the Foreground Service hub
                DispatchForegroundService.instance?.handleNewTripCapture(rootNode)
            }
        }
    }

    override fun onInterrupt() {
        Timber.w("ScoutAccessibilityService Interrupted by Android System.")
    }
}