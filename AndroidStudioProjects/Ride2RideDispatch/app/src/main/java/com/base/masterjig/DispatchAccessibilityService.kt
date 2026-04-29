package com.base.masterjig

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.base.masterjig.core.logic.DispatchEngine
import com.base.masterjig.core.logic.OcrProcessor

/**
 * DISPATCH ACCESSIBILITY SERVICE
 * Location: com.base.masterjig
 */
class DispatchAccessibilityService : AccessibilityService() {

    private val tag = this::class.java.simpleName

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d(tag, "SERVICE_CONNECTED: Core Dispatch Systems Active")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val rootNode = rootInActiveWindow
        if (rootNode != null) {
            // Handshake with the Engine in the .core.logic package
            DispatchEngine.getInstance().onNodeUpdate(rootNode)
        }
    }

    override fun onInterrupt() {
        Log.w(tag, "SERVICE_INTERRUPTED")
    }

    override fun onDestroy() {
        super.onDestroy()
        OcrProcessor.getInstance().shutdown()
        Log.d(tag, "SERVICE_DESTROYED")
    }
}