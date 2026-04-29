package com.base.masterjig.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.base.masterjig.core.logic.AnchorViewModel
import com.base.masterjig.core.logic.PermissionGateway
import com.base.masterjig.ui.components.AnchorWordsForm
import com.base.masterjig.ui.components.HighContrastButton
import com.base.masterjig.ui.components.SectionHeader
import com.base.masterjig.ui.theme.*

@Composable
fun DashboardUI(
    viewModel: AnchorViewModel,
    context: Context
) {
    val gateway = PermissionGateway(context)
    val states = viewModel.permissionStates.value
    val allGranted = viewModel.allPermissionsGranted()

    LaunchedEffect(Unit) {
        viewModel.refreshPermissions(gateway)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SectionHeader(text = "Ride2Ride Dispatch")

        if (!allGranted) {
            PermissionSection(viewModel, gateway, states)
        } else {
            MainDashboardSection(viewModel)
        }
    }
}

@Composable
private fun PermissionSection(
    viewModel: AnchorViewModel,
    gateway: PermissionGateway,
    states: Map<String, Boolean>
) {
    Text(
        text = "PERMISSIONS REQUIRED",
        color = TrafficLightRed,
        modifier = Modifier.padding(bottom = 16.dp)
    )

    HighContrastButton(
        text = "ACCESSIBILITY",
        containerColor = if (states["Accessibility"] == true) TrafficLightGreen else TrafficLightRed,
        enabled = states["Accessibility"] == false,
        onClick = { gateway.launchAccessibilitySettings() }
    )

    HighContrastButton(
        text = "OVERLAY",
        containerColor = if (states["Overlay"] == true) TrafficLightGreen else TrafficLightRed,
        enabled = states["Overlay"] == false,
        onClick = { gateway.launchOverlaySettings() }
    )

    HighContrastButton(
        text = "BATTERY OPTIMIZATION",
        containerColor = if (states["Battery"] == true) TrafficLightGreen else TrafficLightRed,
        enabled = states["Battery"] == false,
        onClick = { gateway.launchBatterySettings() }
    )

    HighContrastButton(
        text = "SCREENSHOT PERMISSION",
        containerColor = if (states["Screenshot"] == true) TrafficLightGreen else TrafficLightRed,
        enabled = states["Screenshot"] == false,
        onClick = { viewModel.setScreenshotPermission(true) }
    )
}

@Composable
private fun MainDashboardSection(viewModel: AnchorViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(modifier = Modifier.weight(1f)) {
            HighContrastButton(
                text = if (viewModel.isMonitoring.value) "STOP MONITORING" else "START MONITORING",
                containerColor = if (viewModel.isMonitoring.value) TrafficLightRed else TrafficLightGreen,
                onClick = { viewModel.toggleMonitoring() }
            )
        }

        Box(modifier = Modifier.weight(1f)) {
            HighContrastButton(
                text = "SIMULATOR",
                containerColor = TrafficLightGreen,
                enabled = !viewModel.isMonitoring.value,
                onClick = { /* Logic for Step 2 Simulator */ }
            )
        }
    }

    Spacer(modifier = Modifier.height(32.dp))

    SectionHeader(text = "Anchor Words")

    AnchorWordsForm(viewModel = viewModel)

    Spacer(modifier = Modifier.height(16.dp))

    HighContrastButton(
        text = "TRIP LEDGER",
        containerColor = LedgerPurple,
        contentColor = PureWhite,
        onClick = { /* Logic for Step 5 Ledger */ }
    )
}