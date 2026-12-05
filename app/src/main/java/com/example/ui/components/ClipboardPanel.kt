package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlusOne
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.ClipboardItem
import com.example.viewmodels.BlurBoardViewModel

@Composable
fun ClipboardPanel(
    viewModel: BlurBoardViewModel,
    isDark: Boolean,
    heightPx: Int,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    val items by viewModel.clipboardItems.collectAsState()
    val draftText by viewModel.draftText.collectAsState()

    val pinnedItems = items.filter { it.pinned }
    val recentItems = items.filter { !it.pinned }

    val mutedText = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(heightPx.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    imageVector = Icons.Default.ContentPaste,
                    contentDescription = "Clipboard",
                    tint = mutedText,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Clipboard History",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color.White else Color.Black
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (enabled && draftText.isNotBlank()) {
                    Button(
                        onClick = { viewModel.copyToClipboard(draftText.trim()) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier.height(26.dp)
                    ) {
                        Text(text = "Clip draft", fontSize = 10.sp)
                    }
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = { viewModel.updateSettings { copy(clipboardEnabled = it) } },
                    modifier = Modifier.scale(0.7f)
                )
            }
        }

        // Body
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            if (!enabled) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                        Text(text = "Clipboard history is paused", fontSize = 12.sp, color = mutedText)
                    }
                }
            } else if (items.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                        Text(text = "Your clipboard is empty", fontSize = 12.sp, color = mutedText)
                    }
                }
            } else {
                if (pinnedItems.isNotEmpty()) {
                    item {
                        Text(text = "Pinned", fontSize = 10.sp, color = mutedText, modifier = Modifier.padding(bottom = 2.dp))
                    }
                    items(pinnedItems, key = { it.id }) { item ->
                        ClipboardCard(
                            text = item.text,
                            pinned = item.pinned,
                            isDark = isDark,
                            onPaste = { viewModel.insertText(item.text) },
                            onTogglePin = { viewModel.togglePinClip(item.id) },
                            onDelete = { viewModel.deleteClip(item.id) }
                        )
                    }
                }

                if (recentItems.isNotEmpty()) {
                    item {
                        Text(text = "Recent", fontSize = 10.sp, color = mutedText, modifier = Modifier.padding(top = 4.dp, bottom = 2.dp))
                    }
                    items(recentItems, key = { it.id }) { item ->
                        ClipboardCard(
                            text = item.text,
                            pinned = item.pinned,
                            isDark = isDark,
                            onPaste = { viewModel.insertText(item.text) },
                            onTogglePin = { viewModel.togglePinClip(item.id) },
                            onDelete = { viewModel.deleteClip(item.id) }
                        )
                    }
                }
            }
        }

        // Bottom strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { viewModel.setActivePanel("keyboard") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.1f),
                    contentColor = if (isDark) Color.White else Color.Black
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.height(30.dp)
            ) {
                Text(text = "ABC", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Text(text = "Tap any snippet to paste", fontSize = 11.sp, color = mutedText)
        }
    }
}

@Composable
fun ClipboardCard(
    text: String,
    pinned: Boolean,
    isDark: Boolean,
    onPaste: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isDark) Color.White.copy(alpha = 0.08f) else Color.White,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth().clickable { onPaste() }
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                fontSize = 12.sp,
                color = if (isDark) Color.White else Color.Black,
                maxLines = 2,
                modifier = Modifier.weight(1f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onTogglePin, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = "Pin",
                        tint = if (pinned) Color(0xFF3b82f6) else Color.Gray,
                        modifier = Modifier.size(14.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color.Gray,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
