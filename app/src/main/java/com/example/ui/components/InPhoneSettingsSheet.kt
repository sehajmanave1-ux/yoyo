package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.KeyboardSettings
import com.example.viewmodels.BlurBoardViewModel

@Composable
fun InPhoneSettingsSheet(
    viewModel: BlurBoardViewModel,
    settings: KeyboardSettings,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    var section by remember { mutableStateOf("blur") }
    var newWord by remember { mutableStateOf("") }

    val textMain = if (isDark) Color.White else Color.Black
    val textMuted = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val divider = if (isDark) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.1f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(310.dp)
            .background(Color.Transparent)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(
                    onClick = { viewModel.setActivePanel("keyboard") },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = textMain, modifier = Modifier.size(16.dp))
                }
                Text(text = "Keyboard Settings", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textMain)
            }

            Button(
                onClick = { viewModel.resetDefaults() },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                modifier = Modifier.height(26.dp)
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset", modifier = Modifier.size(11.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text(text = "Restore All", fontSize = 10.sp)
            }
        }

        // Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("blur" to "Blur", "keycaps" to "Keycaps", "prefs" to "Prefs", "correction" to "Rules").forEach { (id, label) ->
                val active = section == id
                Button(
                    onClick = { section = id },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (active) Color(0xFF2563eb) else if (isDark) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.05f),
                        contentColor = if (active) Color.White else textMain
                    ),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                ) {
                    Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        HorizontalDivider(color = divider)

        // Body
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (section == "blur") {
                item {
                    SettingToggleRow(
                        title = "Window Blur",
                        subtitle = "Opaque fallback when off",
                        checked = settings.blurEnabled,
                        onCheckedChange = { v -> viewModel.updateSettings { copy(blurEnabled = v) } },
                        isDark = isDark
                    )
                }
                item {
                    SettingSliderRow(
                        label = "Blur Radius",
                        value = settings.blurRadius.toFloat(),
                        valueDisplay = "${settings.blurRadius}px",
                        range = 0f..40f,
                        onValueChange = { v -> viewModel.updateSettings { copy(blurRadius = v.toInt()) } },
                        isDark = isDark
                    )
                }
                item {
                    SettingSliderRow(
                        label = "Keycap Opacity",
                        value = settings.keycapOpacity * 100f,
                        valueDisplay = "${(settings.keycapOpacity * 100).toInt()}%",
                        range = 15f..95f,
                        onValueChange = { v -> viewModel.updateSettings { copy(keycapOpacity = v / 100f) } },
                        isDark = isDark
                    )
                }
            } else if (section == "keycaps") {
                item {
                    Text(text = "Keycap Shapes", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = textMain)
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("rounded", "squircle", "pill", "chamfer", "flat").forEach { shape ->
                            val active = settings.keycapShape == shape
                            Button(
                                onClick = { viewModel.updateSettings { copy(keycapShape = shape) } },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (active) Color(0xFF2563eb) else if (isDark) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.05f),
                                    contentColor = if (active) Color.White else textMain
                                ),
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.weight(1f).height(28.dp)
                            ) {
                                Text(text = shape.replaceFirstChar { it.uppercase() }, fontSize = 10.sp)
                            }
                        }
                    }
                }
            } else if (section == "prefs") {
                item {
                    SettingToggleRow(
                        title = "Number Row",
                        subtitle = "Always show dedicated number row",
                        checked = settings.showNumberRow,
                        onCheckedChange = { v -> viewModel.updateSettings { copy(showNumberRow = v) } },
                        isDark = isDark
                    )
                }
                item {
                    SettingToggleRow(
                        title = "Haptic Feedback",
                        subtitle = "Vibrate on keypress",
                        checked = settings.hapticFeedback,
                        onCheckedChange = { v -> viewModel.updateSettings { copy(hapticFeedback = v) } },
                        isDark = isDark
                    )
                }
                item {
                    SettingToggleRow(
                        title = "Sound on Keypress",
                        subtitle = "Play audio tactile clicks",
                        checked = settings.soundOnKeypress,
                        onCheckedChange = { v -> viewModel.updateSettings { copy(soundOnKeypress = v) } },
                        isDark = isDark
                    )
                }
            } else if (section == "correction") {
                item {
                    SettingToggleRow(
                        title = "Auto-Correction",
                        subtitle = "Fix common typos automatically",
                        checked = settings.autoCorrect,
                        onCheckedChange = { v -> viewModel.updateSettings { copy(autoCorrect = v) } },
                        isDark = isDark
                    )
                }
                item {
                    SettingToggleRow(
                        title = "Auto-Capitalization",
                        subtitle = "Capitalize first word of sentences",
                        checked = settings.autoCapitalize,
                        onCheckedChange = { v -> viewModel.updateSettings { copy(autoCapitalize = v) } },
                        isDark = isDark
                    )
                }
                item {
                    Text(text = "Personal Dictionary", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = textMain)
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = newWord,
                            onValueChange = { newWord = it },
                            placeholder = { Text("Add word...", fontSize = 11.sp) },
                            modifier = Modifier.weight(1f).height(40.dp),
                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                        )
                        Button(
                            onClick = {
                                val cleaned = newWord.trim()
                                if (cleaned.isNotEmpty() && !settings.personalDictionary.contains(cleaned)) {
                                    viewModel.updateSettings { copy(personalDictionary = listOf(cleaned) + personalDictionary) }
                                    newWord = ""
                                }
                            },
                            modifier = Modifier.height(40.dp)
                        ) {
                            Text(text = "Add", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    isDark: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = if (isDark) Color.White else Color.Black)
            Text(text = subtitle, fontSize = 10.sp, color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B))
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.scale(0.7f))
    }
}

@Composable
fun SettingSliderRow(
    label: String,
    value: Float,
    valueDisplay: String,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    isDark: Boolean
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = label, fontSize = 11.sp, color = if (isDark) Color.White else Color.Black)
            Text(text = valueDisplay, fontSize = 11.sp, fontFamily = com.example.ui.theme.JetBrainsMonoFamily, color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B))
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            modifier = Modifier.height(24.dp)
        )
    }
}
