package org.ride2ride.ride2ridedispatch

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import org.ride2ride.ride2ridedispatch.service.DispatchForegroundService
import org.ride2ride.ride2ridedispatch.service.ScoutAccessibilityService
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * RIDE2RIDE DISPATCH - THE MISSION HUB
 * Logic: Jetpack Compose Dashboard with Manual Save.
 * PROTOCOL: FULL FILE ONLY - 900 WEIGHT.
 */
class MainActivity : ComponentActivity() {

    private lateinit var prefs: SharedPreferences

    // UI States
    private var isAccessibilityGreen by mutableStateOf(false)
    private var isOverlayGreen by mutableStateOf(false)
    private var isBatteryGreen by mutableStateOf(false)
    private var isProjectionGreen by mutableStateOf(false)
    private var isMonitoring by mutableStateOf(false)
    private var currentShiftId by mutableStateOf("")
    private var isSyncPending by mutableStateOf(false)

    // Form States
    private var topAnchor1 by mutableStateOf("")
    private var topAnchor2 by mutableStateOf("")
    private var bottomAnchor by mutableStateOf("")
    private var showSaveDialog by mutableStateOf(false)

    private var projectionData: Intent? = null

    private val projectionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            isProjectionGreen = true
            projectionData = result.data
        }
    }

    @SuppressLint("BatteryLife")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = getSharedPreferences("Ride2Ride_Config", Context.MODE_PRIVATE)
        topAnchor1 = prefs.getString("topAnchor1", "") ?: ""
        topAnchor2 = prefs.getString("topAnchor2", "") ?: ""
        bottomAnchor = prefs.getString("bottomAnchor", "") ?: ""

        enableEdgeToEdge()
        setContent {
            // Internal Theme to avoid missing dependency errors
            MaterialTheme(colorScheme = darkColorScheme(background = Color.Black)) {
                val allPermissionsGranted = isAccessibilityGreen && isOverlayGreen && isBatteryGreen && isProjectionGreen

                Surface(modifier = Modifier.fillMaxSize(), color = Color.Black) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp, vertical = 40.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (allPermissionsGranted) "MISSION CONTROL" else "SYSTEM GATEWAY",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.W900,
                            color = Color.White,
                            modifier = Modifier.padding(bottom = 24.dp)
                        )

                        if (!allPermissionsGranted) {
                            PermissionHub()
                        } else {
                            MissionDashboard()
                        }

                        if (showSaveDialog) {
                            AlertDialog(
                                onDismissRequest = { showSaveDialog = false },
                                title = { Text("SUCCESS", fontWeight = FontWeight.W900) },
                                text = { Text("Configuration saved manually.") },
                                confirmButton = {
                                    TextButton(onClick = { showSaveDialog = false }) {
                                        Text("OK", fontWeight = FontWeight.W900, fontSize = 18.sp)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun MissionDashboard() {
        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { handleMonitoringToggle() },
                    modifier = Modifier.weight(1f).height(80.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (isMonitoring) Color.Red else Color(0xFF2E7D32))
                ) {
                    Text(text = if (isMonitoring) "END" else "START", fontWeight = FontWeight.W900, fontSize = 18.sp)
                }
                Button(
                    onClick = { /* TEST */ },
                    enabled = !isMonitoring,
                    modifier = Modifier.weight(1f).height(80.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32), disabledContainerColor = Color.DarkGray)
                ) {
                    Text(text = "TEST", fontWeight = FontWeight.W900, fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            AnchorInput("Top Anchor 1", topAnchor1) { topAnchor1 = it }
            AnchorInput("Top Anchor 2", topAnchor2) { topAnchor2 = it }
            AnchorInput("Bottom Anchor", bottomAnchor) { bottomAnchor = it }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    prefs.edit().putString("topAnchor1", topAnchor1)
                        .putString("topAnchor2", topAnchor2)
                        .putString("bottomAnchor", bottomAnchor).apply()
                    showSaveDialog = true
                },
                enabled = !isMonitoring,
                modifier = Modifier.fillMaxWidth().height(60.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Yellow)
            ) {
                Text(text = "SAVE CONFIG", fontWeight = FontWeight.W900, color = Color.Black, fontSize = 20.sp)
            }

            if (isSyncPending) {
                Button(
                    onClick = { isSyncPending = false },
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp).height(60.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Blue)
                ) {
                    Text(text = "SYNC DATA", fontWeight = FontWeight.W900, fontSize = 18.sp)
                }
            }
        }
    }

    @Composable
    fun AnchorInput(label: String, value: String, onValueChange: (String) -> Unit) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label, fontWeight = FontWeight.W900, color = Color.White) },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedTextColor = Color.White,
                focusedTextColor = Color.White,
                unfocusedBorderColor = Color.Gray,
                focusedBorderColor = Color.Yellow
            )
        )
    }

    @Composable
    fun PermissionHub() {
        Column {
            PermissionButton("ACCESSIBILITY", isAccessibilityGreen) { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
            Spacer(modifier = Modifier.height(12.dp))
            PermissionButton("OVERLAY", isOverlayGreen) { openPackageSettings(Settings.ACTION_MANAGE_OVERLAY_PERMISSION) }
            Spacer(modifier = Modifier.height(12.dp))
            PermissionButton("BATTERY", isBatteryGreen) { openPackageSettings(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS) }
            Spacer(modifier = Modifier.height(12.dp))
            PermissionButton("SCREENSHOT", isProjectionGreen) { requestMediaProjection() }
        }
    }

    @Composable
    fun PermissionButton(label: String, isGreen: Boolean, onClick: () -> Unit) {
        Button(
            onClick = onClick,
            enabled = !isGreen,
            colors = ButtonDefaults.buttonColors(containerColor = if (isGreen) Color(0xFF2E7D32) else Color(0xFFB71C1C)),
            modifier = Modifier.fillMaxWidth().height(70.dp)
        ) {
            Text(text = label, fontWeight = FontWeight.W900, color = Color.White, fontSize = 16.sp)
        }
    }

    private fun handleMonitoringToggle() {
        if (isMonitoring) {
            isMonitoring = false
            currentShiftId = ""
            isSyncPending = true
            stopService(Intent(this, DispatchForegroundService::class.java))
        } else {
            isMonitoring = true
            currentShiftId = "SHIFT-" + SimpleDateFormat("MMdd-HHmm", Locale.US).format(Date())
            startDispatchService()
        }
    }

    private fun startDispatchService() {
        val serviceIntent = Intent(this, DispatchForegroundService::class.java).apply {
            putExtra("SHIFT_ID", currentShiftId)
            putExtra("TOP_ANCHOR_1", topAnchor1)
            putExtra("TOP_ANCHOR_2", topAnchor2)
            putExtra("BOTTOM_ANCHOR", bottomAnchor)
        }
        startForegroundService(serviceIntent)
        moveTaskToBack(true)
    }

    private fun checkStaticPermissions() {
        isAccessibilityGreen = isAccessibilityServiceEnabled()
        isOverlayGreen = Settings.canDrawOverlays(this)
        val pm = getSystemService(POWER_SERVICE) as PowerManager
        isBatteryGreen = pm.isIgnoringBatteryOptimizations(packageName)
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val expected = "$packageName/${ScoutAccessibilityService::class.java.name}"
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        return enabled?.contains(expected) == true
    }

    private fun openPackageSettings(action: String) {
        val uri: Uri = "package:$packageName".toUri()
        startActivity(Intent(action, uri))
    }

    private fun requestMediaProjection() {
        val mpm = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        projectionLauncher.launch(mpm.createScreenCaptureIntent())
    }

    override fun onResume() {
        super.onResume()
        checkStaticPermissions()
    }
}