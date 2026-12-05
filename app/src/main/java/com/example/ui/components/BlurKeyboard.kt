package com.example.ui.components

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.KeyboardSettings
import com.example.utils.KeySoundKind
import com.example.utils.playKeySound
import com.example.utils.triggerHaptic
import com.example.viewmodels.BlurBoardViewModel

val NUMBER_ROW_KEYS = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
val ALPHA_ROW_1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
val ALPHA_ROW_2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
val ALPHA_ROW_3_KEYS = listOf("z", "x", "c", "v", "b", "n", "m")

@Composable
fun BlurKeyboard(
    viewModel: BlurBoardViewModel,
    settings: KeyboardSettings,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activePanel by viewModel.activePanel.collectAsState()
    val layer by viewModel.layer.collectAsState()
    val shiftState by viewModel.shiftState.collectAsState()
    val isListening by viewModel.isVoiceListening.collectAsState()
    val isTranscribing by viewModel.isVoiceTranscribing.collectAsState()

    var toolsExpanded by remember { mutableStateOf(true) }

    val handleFeedback: (KeySoundKind) -> Unit = { kind ->
        playKeySound(context, settings.soundOnKeypress, settings.soundVolume, kind)
        triggerHaptic(context, settings.hapticFeedback, if (kind == KeySoundKind.ENTER) 14 else 9)
    }

    val alphaHeight = settings.alphaKeyHeightPx.toFloat()
    val bottomHeight = settings.bottomRowHeightPx.toFloat()
    val gap = settings.alphaKeyGapPx.toFloat()

    val surfaceColor = if (isDark) Color(0xFF121826) else Color(0xFFF1F5FA)
    val keyColor = if (isDark) Color(0xFF303A4E) else Color.White
    val modColor = if (isDark) Color(0xFF202A3E) else Color(0xFFE2E8F4)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                if (settings.blurEnabled) {
                    surfaceColor.copy(alpha = settings.tintOpacity)
                } else {
                    surfaceColor.copy(alpha = 0.98f)
                }
            )
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        // Quick tools / suggestions bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        handleFeedback(KeySoundKind.MODIFIER)
                        toolsExpanded = !toolsExpanded
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(imageVector = Icons.Default.GridOn, contentDescription = "Tools", tint = if (isDark) Color.White else Color.Black, modifier = Modifier.size(16.dp))
                }

                if (toolsExpanded) {
                    IconButton(
                        onClick = {
                            handleFeedback(KeySoundKind.MODIFIER)
                            viewModel.setActivePanel(if (activePanel == "emoji") "keyboard" else "emoji")
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(imageVector = Icons.Default.SentimentSatisfied, contentDescription = "Emojis", tint = if (activePanel == "emoji") Color(0xFF3b82f6) else if (isDark) Color.White else Color.Black, modifier = Modifier.size(16.dp))
                    }
                    IconButton(
                        onClick = {
                            handleFeedback(KeySoundKind.MODIFIER)
                            viewModel.setActivePanel(if (activePanel == "clipboard") "keyboard" else "clipboard")
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(imageVector = Icons.Default.ContentPaste, contentDescription = "Clipboard", tint = if (activePanel == "clipboard") Color(0xFF3b82f6) else if (isDark) Color.White else Color.Black, modifier = Modifier.size(16.dp))
                    }
                    IconButton(
                        onClick = {
                            handleFeedback(KeySoundKind.MODIFIER)
                            viewModel.setActivePanel(if (activePanel == "settings") "keyboard" else "settings")
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings", tint = if (activePanel == "settings") Color(0xFF3b82f6) else if (isDark) Color.White else Color.Black, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Nād AI Button
            Box(
                modifier = Modifier
                    .height(32.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF9333ea), Color(0xFFc084fc))
                        )
                    )
                    .clickable {
                        handleFeedback(KeySoundKind.MODIFIER)
                        viewModel.toggleVoiceListening()
                    }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Nād AI",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (isListening) "Listening..." else if (isTranscribing) "Polishing..." else "Nād AI",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        // Active panel / keyboard grid
        when (activePanel) {
            "emoji" -> EmojiPanel(viewModel = viewModel, isDark = isDark, heightPx = 220)
            "clipboard" -> ClipboardPanel(viewModel = viewModel, isDark = isDark, heightPx = 220, enabled = settings.clipboardEnabled)
            "settings" -> InPhoneSettingsSheet(viewModel = viewModel, settings = settings, isDark = isDark)
            else -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(gap.dp)
                ) {
                    if (settings.showNumberRow && layer == "alpha") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            NUMBER_ROW_KEYS.forEach { char ->
                                KeyButton(
                                    label = char,
                                    height = alphaHeight,
                                    isDark = isDark,
                                    keyColor = keyColor,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        handleFeedback(KeySoundKind.CHAR)
                                        viewModel.insertText(char)
                                    }
                                )
                            }
                        }
                    }

                    // Alpha Row 1
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ALPHA_ROW_1.forEach { char ->
                            val display = if (shiftState != "off") char.uppercase() else char
                            KeyButton(
                                label = display,
                                height = alphaHeight,
                                isDark = isDark,
                                keyColor = keyColor,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    handleFeedback(KeySoundKind.CHAR)
                                    viewModel.insertText(display)
                                }
                            )
                        }
                    }

                    // Alpha Row 2
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ALPHA_ROW_2.forEach { char ->
                            val display = if (shiftState != "off") char.uppercase() else char
                            KeyButton(
                                label = display,
                                height = alphaHeight,
                                isDark = isDark,
                                keyColor = keyColor,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    handleFeedback(KeySoundKind.CHAR)
                                    viewModel.insertText(display)
                                }
                            )
                        }
                    }

                    // Alpha Row 3
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Shift Key
                        KeyButton(
                            height = alphaHeight,
                            isDark = isDark,
                            keyColor = modColor,
                            modifier = Modifier.weight(1.45f),
                            onClick = {
                                handleFeedback(KeySoundKind.MODIFIER)
                                val next = if (shiftState == "off") "shifted" else if (shiftState == "shifted") "caps" else "off"
                                viewModel.setShiftState(next)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowUpward,
                                contentDescription = "Shift",
                                tint = if (shiftState != "off") Color(0xFF3b82f6) else if (isDark) Color.White else Color.Black,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        ALPHA_ROW_3_KEYS.forEach { char ->
                            val display = if (shiftState != "off") char.uppercase() else char
                            KeyButton(
                                label = display,
                                height = alphaHeight,
                                isDark = isDark,
                                keyColor = keyColor,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    handleFeedback(KeySoundKind.CHAR)
                                    viewModel.insertText(display)
                                }
                            )
                        }

                        // Backspace Key
                        KeyButton(
                            height = alphaHeight,
                            isDark = isDark,
                            keyColor = modColor,
                            modifier = Modifier.weight(1.45f),
                            onClick = {
                                handleFeedback(KeySoundKind.DELETE)
                                viewModel.backspace()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Backspace,
                                contentDescription = "Backspace",
                                tint = if (isDark) Color.White else Color.Black,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Bottom Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        KeyButton(
                            label = "?123",
                            height = bottomHeight,
                            isDark = isDark,
                            keyColor = modColor,
                            modifier = Modifier.weight(1.3f),
                            onClick = {
                                handleFeedback(KeySoundKind.MODIFIER)
                                viewModel.setLayer(if (layer == "alpha") "symbols1" else "alpha")
                            }
                        )
                        KeyButton(
                            label = ",",
                            height = bottomHeight,
                            isDark = isDark,
                            keyColor = keyColor,
                            modifier = Modifier.weight(0.9f),
                            onClick = {
                                handleFeedback(KeySoundKind.CHAR)
                                viewModel.insertText(",")
                            }
                        )
                        KeyButton(
                            label = "😊",
                            height = bottomHeight,
                            isDark = isDark,
                            keyColor = modColor,
                            modifier = Modifier.weight(1.0f),
                            onClick = {
                                handleFeedback(KeySoundKind.MODIFIER)
                                viewModel.setActivePanel("emoji")
                            }
                        )
                        KeyButton(
                            label = "BlurBoard Space",
                            height = bottomHeight,
                            isDark = isDark,
                            keyColor = keyColor,
                            modifier = Modifier
                                .weight(settings.spacebarWidthWeight)
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            if (dragAmount.x > 8) viewModel.moveCursor(1)
                                            else if (dragAmount.x < -8) viewModel.moveCursor(-1)
                                        }
                                    )
                                },
                            onClick = {
                                handleFeedback(KeySoundKind.SPACE)
                                viewModel.insertText(" ")
                            }
                        )
                        KeyButton(
                            label = ".",
                            height = bottomHeight,
                            isDark = isDark,
                            keyColor = keyColor,
                            modifier = Modifier.weight(0.9f),
                            onClick = {
                                handleFeedback(KeySoundKind.CHAR)
                                viewModel.insertText(".")
                            }
                        )
                        KeyButton(
                            height = bottomHeight,
                            isDark = isDark,
                            keyColor = Color(0xFF2563eb),
                            modifier = Modifier.weight(1.4f),
                            onClick = {
                                handleFeedback(KeySoundKind.ENTER)
                                viewModel.sendMessage()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Send",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KeyButton(
    modifier: Modifier = Modifier,
    label: String? = null,
    height: Float,
    isDark: Boolean,
    keyColor: Color,
    onClick: () -> Unit,
    content: @Composable (() -> Unit)? = null
) {
    val radius = 8.dp
    Surface(
        shape = RoundedCornerShape(radius),
        color = keyColor,
        shadowElevation = 2.dp,
        modifier = modifier
            .height(height.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (content != null) {
                content()
            } else if (label != null) {
                Text(
                    text = label,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isDark) Color.White else Color.Black
                )
            }
        }
    }
}
