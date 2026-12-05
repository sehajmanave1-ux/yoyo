package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodels.BlurBoardViewModel

val EMOJI_CATEGORIES_DATA = listOf(
    Pair("Smileys", listOf("😀", "😄", "😁", "😅", "😂", "🤣", "😊", "😇", "🙂", "😉", "😍", "🥰", "😘", "😎", "🤩", "🥳", "🤔", "🤨", "😐", "😌", "😴", "🤯", "🥺", "😭")),
    Pair("Gestures", listOf("👍", "👎", "👏", "🙌", "🙏", "🤝", "👌", "✌️", "🤞", "👋", "💪", "🫡", "🫶", "☝️", "✍️", "👀")),
    Pair("Hearts", listOf("❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍", "💖", "✨", "🔥", "💯", "🎉", "⚡", "🌟", "💫")),
    Pair("Food", listOf("☕", "🍵", "🥐", "🍕", "🍔", "🍜", "🍣", "🌮", "🥑", "🍓", "🍰", "🍦")),
    Pair("Places", listOf("🏔️", "🌅", "🌆", "🏮", "🚆", "✈️", "🚗", "🚲", "🏖️", "🌿", "🌧️", "🌙")),
    Pair("Objects", listOf("⌨️", "📱", "💻", "🎧", "📷", "🎨", "📝", "📌", "🔒", "⚙️", "🔔", "✅"))
)

@Composable
fun EmojiPanel(
    viewModel: BlurBoardViewModel,
    isDark: Boolean,
    heightPx: Int,
    modifier: Modifier = Modifier
) {
    val recentEmojis by viewModel.recentEmojis.collectAsState()
    var activeCategory by remember { mutableStateOf(EMOJI_CATEGORIES_DATA[0].first) }
    var searchQuery by remember { mutableStateOf("") }

    val currentEmojis = remember(activeCategory, searchQuery) {
        if (searchQuery.isNotBlank()) {
            val q = searchQuery.trim().lowercase()
            EMOJI_CATEGORIES_DATA.flatMap { it.second }.filter { it.contains(q) }
        } else {
            EMOJI_CATEGORIES_DATA.find { it.first == activeCategory }?.second ?: EMOJI_CATEGORIES_DATA[0].second
        }
    }

    val textMuted = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val inputBg = if (isDark) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.05f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(heightPx.dp)
            .background(Color.Transparent)
    ) {
        // Search bar
        Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(inputBg)
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = textMuted,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1.5f), contentAlignment = Alignment.CenterStart) {
                    if (searchQuery.isEmpty()) {
                        Text(text = "Search emojis...", fontSize = 12.sp, color = textMuted)
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        textStyle = LocalTextStyle.current.copy(
                            fontSize = 12.sp,
                            color = if (isDark) Color.White else Color.Black
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    TextButton(onClick = { searchQuery = "" }) {
                        Text(text = "Clear", fontSize = 11.sp)
                    }
                }
            }
        }

        // Emoji Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(8),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
            contentPadding = PaddingValues(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (searchQuery.isEmpty() && recentEmojis.isNotEmpty()) {
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(8) }) {
                    Text(
                        text = "Recently used",
                        fontSize = 10.sp,
                        color = textMuted,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
                items(recentEmojis.take(8)) { emoji ->
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                viewModel.recordEmoji(emoji)
                                viewModel.insertText(emoji)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, fontSize = 20.sp)
                    }
                }
            }

            items(currentEmojis) { emoji ->
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            viewModel.recordEmoji(emoji)
                            viewModel.insertText(emoji)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, fontSize = 20.sp)
                }
            }
        }

        // Bottom Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .padding(horizontal = 8.dp, vertical = 4.dp),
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
                modifier = Modifier.height(32.dp)
            ) {
                Text(text = "ABC", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                EMOJI_CATEGORIES_DATA.forEach { (catName, emojis) ->
                    IconButton(
                        onClick = {
                            searchQuery = ""
                            activeCategory = catName
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Text(text = emojis[0], fontSize = 16.sp)
                    }
                }
            }

            IconButton(
                onClick = { viewModel.backspace() },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Backspace",
                    tint = if (isDark) Color.White else Color.Black,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
