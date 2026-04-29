package com.base.masterjig

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.base.masterjig.core.logic.AnchorViewModel
import com.base.masterjig.ui.DashboardUI
import com.base.masterjig.ui.theme.BaseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            BaseTheme {
                // Dependency managed via standard Jetpack Compose patterns
                val anchorViewModel: AnchorViewModel = viewModel()

                DashboardUI(
                    viewModel = anchorViewModel,
                    context = this@MainActivity
                )
            }
        }
    }
}