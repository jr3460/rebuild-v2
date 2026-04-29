package com.base.masterjig.core.logic

import android.graphics.Bitmap
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

/**
 * OCR PROCESSOR
 * Purpose: Visual text extraction for non-standard UI elements.
 * Compliance: Fixed Package Directive and Unresolved References.
 */
class OcrProcessor private constructor() {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    private val className = this::class.java.simpleName

    companion object {
        @Volatile
        private var INSTANCE: OcrProcessor? = null

        fun getInstance(): OcrProcessor {
            return INSTANCE ?: synchronized(this) {
                val instance = OcrProcessor()
                INSTANCE = instance
                instance
            }
        }
    }

    /**
     * PROCESS IMAGE
     * Converts bitmap data to text bound by Shift ID.
     */
    fun processImage(
        bitmap: Bitmap,
        shiftId: String,
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val image = InputImage.fromBitmap(bitmap, 0)

        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                if (visionText.text.isNotEmpty()) {
                    Log.d(className, "[$shiftId] OCR_DATA_EXTRACTED: ${visionText.text.take(20)}...")
                }
                onSuccess(visionText.text)
            }
            .addOnFailureListener { e ->
                Log.e(className, "[$shiftId] OCR_ERROR", e)
                onFailure(e)
            }
    }

    /**
     * SHUTDOWN
     * Releases ML Kit resources. Called by DispatchAccessibilityService.
     */
    fun shutdown() {
        recognizer.close()
        Log.d(className, "OCR_ENGINE_HALTED")
    }
}