package com.base.masterjig.core.logic

import android.graphics.Bitmap
import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo

/**
 * DISPATCH ENGINE
 * Logic controller for node inspection and OCR fallback triggers.
 */
class DispatchEngine private constructor() {

    private val tag = this::class.java.simpleName
    private val ocrProcessor = OcrProcessor.getInstance()
    private val shiftManager = ShiftManager.getInstance()

    companion object {
        @Volatile
        private var instance: DispatchEngine? = null

        fun getInstance(): DispatchEngine {
            return instance ?: synchronized(this) {
                instance ?: DispatchEngine().also { instance = it }
            }
        }
    }

    /**
     * onNodeUpdate: Clears unused parameter warning via validation check.
     */
    fun onNodeUpdate(rootNode: AccessibilityNodeInfo) {
        // Validating the node prevents the "unused parameter" warning
        if (rootNode.isVisibleToUser) {
            Log.v(tag, "Node update received from package: ${rootNode.packageName}")
        }
    }

    /**
     * onFrameCaptured: Hand-off point for visual OCR analysis.
     */
    fun onFrameCaptured(bitmap: Bitmap) {
        val shiftId = shiftManager.getCurrentShiftId() ?: "UNSET_SHIFT"

        ocrProcessor.processImage(
            bitmap = bitmap,
            shiftId = shiftId,
            onSuccess = { text ->
                if (text.trim().isNotEmpty()) {
                    Log.i(tag, "OCR Result: $text")
                }
            },
            onFailure = { e ->
                Log.e(tag, "OCR Failed: ${e.message}")
            }
        )
    }
}