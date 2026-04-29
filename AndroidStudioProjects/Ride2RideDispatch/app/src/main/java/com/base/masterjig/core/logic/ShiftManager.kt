package com.base.masterjig.core.logic

import java.util.UUID
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * SHIFT MANAGER
 * Purpose: Manages the lifecycle of a driver shift and generates unique Shift IDs.
 * Compliance: Zero-lint (Removed unused Log/TAG).
 */
class ShiftManager private constructor() {

    internal var currentShiftId: String? = null
    private var isMonitoringActive: Boolean = false

    companion object {
        @Volatile
        private var INSTANCE: ShiftManager? = null

        fun getInstance(): ShiftManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ShiftManager().also { INSTANCE = it }
            }
        }
    }

    /**
     * START MONITORING
     * Generates a unique shiftID using high-reasoning collision resistance.
     */
    fun startMonitoring(): String {
        val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmm"))
        val uniquePart = UUID.randomUUID().toString().substring(0, 8)

        currentShiftId = "SHIFT-$timestamp-$uniquePart"
        isMonitoringActive = true

        return currentShiftId!!
    }

    /**
     * STOP MONITORING
     * Halts the session and clears identity state.
     */
    fun stopMonitoring() {
        currentShiftId = null
        isMonitoringActive = false
    }

    /**
     * GET CURRENT SHIFT ID
     * Critical for session binding in OCR and Database logic.
     */
    fun getCurrentShiftId(): String? = currentShiftId

    /**
     * IS MONITORING
     * Returns true if a shift is currently active.
     */
    fun isMonitoring(): Boolean = isMonitoringActive
}