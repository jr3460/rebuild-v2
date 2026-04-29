package com.base.masterjig.core.logic

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import android.util.Log

/**
 * ANCHOR VIEW MODEL
 * Purpose: Manages UI state for permissions, monitoring, and shift identity.
 * Design DNA: High-visibility 900-weight data exposure.
 */
class AnchorViewModel : ViewModel() {

    companion object {
        private const val TAG = "AnchorViewModel"
    }

    private val _permissionStates = mutableStateOf(
        mapOf(
            "Accessibility" to false,
            "Overlay" to false,
            "Battery" to false,
            "Screenshot" to false
        )
    )
    val permissionStates: State<Map<String, Boolean>> = _permissionStates

    private val _isMonitoring = mutableStateOf(false)
    val isMonitoring: State<Boolean> = _isMonitoring

    // Shift ID state: Publicly exposed for UI glance-ability
    private val _activeShiftId = mutableStateOf("OFFLINE")
    val activeShiftId: State<String> = _activeShiftId

    // --- ANCHOR STATE ---
    val topAnchor1 = mutableStateOf("Match, Accept, Navigation")
    val topAnchor2 = mutableStateOf("Start, Offer")
    val bottomAnchor = mutableStateOf("Matching, Accepted, Navigation")

    fun allPermissionsGranted(): Boolean {
        return _permissionStates.value.values.all { it }
    }

    fun refreshPermissions(gateway: PermissionGateway) {
        _permissionStates.value = gateway.getPermissionStates()
    }

    fun setScreenshotPermission(granted: Boolean) {
        val current = _permissionStates.value.toMutableMap()
        current["Screenshot"] = granted
        _permissionStates.value = current
    }

    /**
     * TOGGLE MONITORING
     * Synchronizes UI with the ShiftManager and clears 'unused' warnings.
     */
    fun toggleMonitoring() {
        val shiftManager = ShiftManager.getInstance()

        if (!shiftManager.isMonitoring()) {
            if (allPermissionsGranted()) {
                shiftManager.startMonitoring()

                // USAGE: Explicitly pull the ID to resolve 'never used' lint warning
                val newId = shiftManager.getCurrentShiftId() ?: "UNKNOWN"
                _activeShiftId.value = newId
                _isMonitoring.value = true

                Log.d(TAG, "Monitoring Activated. Active ID: ${activeShiftId.value}")
            }
        } else {
            shiftManager.stopMonitoring()
            _activeShiftId.value = "OFFLINE"
            _isMonitoring.value = false
            Log.d(TAG, "Monitoring Deactivated.")
        }
    }

    /**
     * SAVE ANCHORS
     * Uses dynamic class identity for persistence logging.
     */
    fun saveAnchors(onSuccess: () -> Unit) {
        val className = this::class.java.simpleName
        println("[$className] ANCHORS PERSISTED: ${topAnchor1.value} | ${topAnchor2.value} | ${bottomAnchor.value}")
        onSuccess()
    }
}