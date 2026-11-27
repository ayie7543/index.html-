package com.example.sgss360

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sgss360.ui.SgssMainScreen
import com.example.sgss360.ui.theme.SgssTheme
import com.example.sgss360.ui.viewmodel.SgssViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: SgssViewModel by viewModels {
        SgssViewModel.Factory((application as SgssApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(
                lightScrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT
            )
        )

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.isDarkTheme) {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                // Top bar is always deep slate (#0F172A), so keep status bar icons light
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = !uiState.isDarkTheme
            }

            SgssTheme(darkTheme = uiState.isDarkTheme) {
                SgssMainScreen(viewModel = viewModel)
            }
        }
    }
}
