package com.base.masterjig.ui.components

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.base.masterjig.core.logic.AnchorViewModel
import com.base.masterjig.ui.theme.PureWhite
import com.base.masterjig.ui.theme.TrafficLightGreen

@Composable
fun AnchorWordsForm(viewModel: AnchorViewModel) {
    val context = LocalContext.current
    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = TrafficLightGreen,
        unfocusedBorderColor = PureWhite,
        focusedLabelColor = TrafficLightGreen,
        unfocusedLabelColor = PureWhite,
        focusedTextColor = PureWhite,
        unfocusedTextColor = PureWhite
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        AnchorField(
            label = "TOP ANCHOR 1 (CSV)",
            value = viewModel.topAnchor1.value,
            onValueChange = { viewModel.topAnchor1.value = it },
            colors = textFieldColors
        )

        AnchorField(
            label = "TOP ANCHOR 2 (CSV)",
            value = viewModel.topAnchor2.value,
            onValueChange = { viewModel.topAnchor2.value = it },
            colors = textFieldColors
        )

        AnchorField(
            label = "BOTTOM ANCHOR (CSV)",
            value = viewModel.bottomAnchor.value,
            onValueChange = { viewModel.bottomAnchor.value = it },
            colors = textFieldColors
        )

        Spacer(modifier = Modifier.height(16.dp))

        HighContrastButton(
            text = "SAVE ANCHORS",
            containerColor = TrafficLightGreen,
            onClick = {
                viewModel.saveAnchors {
                    Toast.makeText(context, "Anchor words have been saved.", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}

@Composable
private fun AnchorField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    colors: androidx.compose.material3.TextFieldColors
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        label = { Text(label, fontWeight = FontWeight.W900) },
        colors = colors,
        singleLine = true
    )
}