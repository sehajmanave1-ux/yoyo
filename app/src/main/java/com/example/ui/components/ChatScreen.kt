package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.models.ChatMessage
import com.example.models.ClipboardItem
import com.example.models.KeyboardSettings
import com.example.viewmodels.BlurBoardViewModel

@Composable
fun ChatScreen(
    viewModel: BlurBoardViewModel,
    settings: KeyboardSettings,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val messages by viewModel.messages.collectAsState()
    var copiedMsgId by remember { mutableStateOf<String?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            contentPadding = PaddingValues(top = 80.dp, bottom = 320.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.35f)
                    ) {
                        Text(
                            text = "Scroll chat behind the translucent keyboard",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                val isMe = msg.sender == "me"
                val bubbleBg = if (isMe) {
                    Color(0xFF2563eb).copy(alpha = 0.92f)
                } else if (isDark) {
                    Color(0xFF151B28).copy(alpha = 0.88f)
                } else {
                    Color.White.copy(alpha = 0.90f)
                }
                val textColor = if (isMe) Color.White else if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = bubbleBg,
                        shadowElevation = 1.dp,
                        modifier = Modifier.widthIn(max = 300.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            if (!msg.imageUrl.isNullOrEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.DarkGray)
                                ) {
                                    AsyncImage(
                                        model = msg.imageUrl,
                                        contentDescription = msg.imageCaption ?: "Photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                if (!msg.imageCaption.isNullOrEmpty()) {
                                    Text(
                                        text = msg.imageCaption!!,
                                        fontSize = 11.sp,
                                        color = textColor.copy(alpha = 0.8f),
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }

                            if (!msg.linkDomain.isNullOrEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isMe) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.05f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 6.dp)
                                ) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Text(
                                            text = msg.linkDomain!!,
                                            fontSize = 10.sp,
                                            fontFamily = com.example.ui.theme.JetBrainsMonoFamily,
                                            color = textColor.copy(alpha = 0.7f)
                                        )
                                        Text(
                                            text = msg.linkTitle ?: "",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = textColor
                                        )
                                        if (!msg.linkDesc.isNullOrEmpty()) {
                                            Text(
                                                text = msg.linkDesc!!,
                                                fontSize = 11.sp,
                                                color = textColor.copy(alpha = 0.8f),
                                                modifier = Modifier.padding(top = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = msg.text,
                                fontSize = 13.5.sp,
                                color = textColor,
                                lineHeight = 19.sp
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        viewModel.copyToClipboard(msg.text)
                                        copiedMsgId = msg.id
                                    },
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.height(20.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Icon(
                                            imageVector = if (copiedMsgId == msg.id) Icons.Default.Check else Icons.Default.ContentCopy,
                                            contentDescription = "Copy",
                                            tint = textColor.copy(alpha = 0.7f),
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Text(
                                            text = if (copiedMsgId == msg.id) "Copied" else "Copy",
                                            fontSize = 10.sp,
                                            color = textColor.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = msg.timestamp,
                                    fontSize = 10.sp,
                                    fontFamily = com.example.ui.theme.JetBrainsMonoFamily,
                                    color = textColor.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
