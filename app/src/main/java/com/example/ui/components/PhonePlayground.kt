package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.models.KeyboardSettings
import com.example.viewmodels.BlurBoardViewModel

data class WallpaperPreset(
    val id: String,
    val name: String,
    val subtitle: String,
    val imageUrl: String?,
    val recommendedDark: Boolean
)

val WALLPAPER_PRESETS_LIST = listOf(
    WallpaperPreset("alpine-dusk", "Alpine Dusk", "Cobalt & twilight amber", "https://images.unsplash.com/photo-1506744038136-46273834b3fb?q=80&w=1000&auto=format&fit=crop", true),
    WallpaperPreset("botanical-prism", "Botanical Prism", "Emerald & sunlit glass", "https://images.unsplash.com/photo-1518531933037-91b2f5f229cc?q=80&w=1000&auto=format&fit=crop", true),
    WallpaperPreset("aurora-bloom", "Aurora Mesh", "High-contrast silk waves", null, true),
    WallpaperPreset("daylight-sand", "Daylight Linen", "Warm sunlit pastel", null, false)
)

@Composable
fun PhonePlayground(
    viewModel: BlurBoardViewModel,
    settings: KeyboardSettings,
    isKeyboardDark: Boolean,
    modifier: Modifier = Modifier
) {
    val draftText by viewModel.draftText.collectAsState()
    val keyboardOpen by viewModel.keyboardOpen.collectAsState()
    val activePanel by viewModel.activePanel.collectAsState()

    var wallpaperIdx by remember { mutableStateOf(0) }
    val activeWallpaper = WALLPAPER_PRESETS_LIST[wallpaperIdx]

    Box(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .clip(RoundedCornerShape(32.dp))
            .background(Color.Black)
    ) {
        // Wallpaper Background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1b2a4a), Color(0xFF0B0E14))
                    )
                )
        ) {
            if (activeWallpaper.imageUrl != null) {
                AsyncImage(
                    model = activeWallpaper.imageUrl,
                    contentDescription = activeWallpaper.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Chat Conversation Layer
        ChatScreen(
            viewModel = viewModel,
            settings = settings,
            isDark = isKeyboardDark,
            modifier = Modifier.fillMaxSize()
        )

        // Top Bar
        Surface(
            color = if (isKeyboardDark) Color.Black.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.7f),
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF2563eb),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = "AK", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                    Column {
                        Text(
                            text = "Alex Rivera",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isKeyboardDark) Color.White else Color.Black
                        )
                        Text(
                            text = "${activeWallpaper.name} · ${if (settings.blurEnabled) "${settings.blurRadius}px blur" else "Opaque"}",
                            fontSize = 11.sp,
                            color = if (isKeyboardDark) Color.White.copy(alpha = 0.7f) else Color.Black.copy(alpha = 0.6f)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = { wallpaperIdx = (wallpaperIdx + 1) % WALLPAPER_PRESETS_LIST.size }) {
                        Icon(imageVector = Icons.Default.Image, contentDescription = "Wallpaper", tint = if (isKeyboardDark) Color.White else Color.Black, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { viewModel.resetChat() }) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset Chat", tint = if (isKeyboardDark) Color.White else Color.Black, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { viewModel.setActivePanel(if (activePanel == "settings") "keyboard" else "settings") }) {
                        Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings", tint = if (isKeyboardDark) Color.White else Color.Black, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Bottom Composer & Keyboard Overlay
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        ) {
            // Composer bar
            Surface(
                color = if (isKeyboardDark) Color(0xFF121826).copy(alpha = 0.85f) else Color.White.copy(alpha = 0.9f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { viewModel.setActivePanel(if (activePanel == "emoji") "keyboard" else "emoji") },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(imageVector = Icons.Default.SentimentSatisfied, contentDescription = "Emoji", tint = if (isKeyboardDark) Color.White else Color.Black, modifier = Modifier.size(18.dp))
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 36.dp, max = 80.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (draftText.isEmpty()) {
                            Text(
                                text = "Type with BlurKeyboard...",
                                fontSize = 13.sp,
                                color = if (isKeyboardDark) Color.White.copy(alpha = 0.5f) else Color.Black.copy(alpha = 0.4f)
                            )
                        }
                        BasicTextField(
                            value = draftText,
                            onValueChange = { viewModel.setDraft(it, it.length) },
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = 13.5.sp,
                                color = if (isKeyboardDark) Color.White else Color.Black
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (!keyboardOpen) {
                        IconButton(
                            onClick = { viewModel.setKeyboardOpen(true) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Keyboard, contentDescription = "Open Keyboard", tint = if (isKeyboardDark) Color.White else Color.Black, modifier = Modifier.size(18.dp))
                        }
                    }

                    Button(
                        onClick = { viewModel.sendMessage() },
                        enabled = draftText.isNotBlank(),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Send, contentDescription = "Send", modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Keyboard Overlay
            AnimatedVisibility(
                visible = keyboardOpen,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                BlurKeyboard(
                    viewModel = viewModel,
                    settings = settings,
                    isDark = isKeyboardDark
                )
            }
        }
    }
}
