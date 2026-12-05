package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.PhonePlayground
import com.example.ui.theme.BlurBoardTheme
import com.example.utils.configureAppCheck
import com.example.viewmodels.BlurBoardViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Configure Firebase App Check before UI rendering
        configureAppCheck(this, intent)

        setContent {
            val viewModel: BlurBoardViewModel = viewModel()
            val settings by viewModel.settings.collectAsState()
            var studioDark by remember { mutableStateOf(false) }

            val isKeyboardDark = when (settings.themeMode) {
                "dark" -> true
                "light" -> false
                else -> studioDark || isSystemInDarkTheme()
            }

            BlurBoardTheme(darkTheme = studioDark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing),
                        contentAlignment = Alignment.Center
                    ) {
                        PhonePlayground(
                            viewModel = viewModel,
                            settings = settings,
                            isKeyboardDark = isKeyboardDark,
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight()
                                .widthIn(max = 420.dp)
                                .heightIn(max = 860.dp)
                        )
                    }
                }
            }
        }
    }
}
