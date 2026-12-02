
package com.example.gymud.screens.trainer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gymud.data.model.Chat
import com.example.gymud.screens.common.*
import com.example.gymud.viewmodel.ChatViewModel
import java.text.SimpleDateFormat
import java.util.Locale
//
@Composable
fun ChatScreen(
    userId: String = "",
    otherUserId: String = "",
    otherUserName: String = "Mensajes",
    onBack: () -> Unit = {},
    chatViewModel: ChatViewModel = viewModel()
) {
    val messages by chatViewModel.messages.collectAsState()
    val isSending by chatViewModel.isSending.collectAsState()
    val errorMessage by chatViewModel.errorMessage.collectAsState()

    var messageText by remember { mutableStateOf("") }

    val listState = rememberLazyListState()

    LaunchedEffect(userId, otherUserId) {
        chatViewModel.loadMessages(userId, otherUserId)
    }

    // Scroll automatically to the latest message
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GymudDark)
    ) {

        // Chat header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(GymudSurface)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Volver",
                    tint = GymudYellow
                )
            }

            Column(
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text(
                    text = otherUserName,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "Conversación",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        HorizontalDivider(color = Color.DarkGray)

        if (userId.isBlank() || otherUserId.isBlank()) {

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No se ha seleccionado una conversación.",
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }

        } else {

            // Messages
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                if (messages.isEmpty()) {
                    item {
                        Text(
                            text = "Aún no hay mensajes.\n¡Inicia la conversación!",
                            color = Color.Gray,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 40.dp),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                items(
                    items = messages,
                    key = { it.id }
                ) { message ->

                    MessageBubble(
                        message = message,
                        isMine = message.senderId == userId
                    )
                }
            }

            // Error message
            if (errorMessage != null) {
                Text(
                    text = errorMessage ?: "",
                    color = Color.Red,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Message input
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GymudSurface)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    placeholder = {
                        Text(
                            text = "Escribe un mensaje...",
                            color = Color.Gray
                        )
                    },
                    modifier = Modifier.weight(1f),
                    enabled = !isSending,
                    maxLines = 4,
                    shape = RoundedCornerShape(24.dp),
                    colors = TextFieldDefaults.colors(
                        unfocusedContainerColor = GymudDark,
                        focusedContainerColor = GymudDark,
                        unfocusedTextColor = Color.White,
                        focusedTextColor = Color.White,
                        cursorColor = GymudYellow,
                        focusedIndicatorColor = GymudYellow,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = CircleShape,
                    color = if (messageText.isNotBlank() && !isSending) {
                        GymudYellow
                    } else {
                        Color.DarkGray
                    }
                ) {
                    IconButton(
                        onClick = {
                            if (messageText.isNotBlank() && !isSending) {
                                chatViewModel.sendMessage(messageText)
                                messageText = ""
                            }
                        },
                        enabled = messageText.isNotBlank() && !isSending
                    ) {
                        if (isSending) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Enviar mensaje",
                                tint = Color.Black
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(
    message: Chat,
    isMine: Boolean
) {
    val messageTime = remember(message.timestamp) {
        SimpleDateFormat("HH:mm", Locale.getDefault())
            .format(message.timestamp.toDate())
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) {
            Arrangement.End
        } else {
            Arrangement.Start
        }
    ) {
        Surface(
            color = if (isMine) GymudYellow else GymudSurface,
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isMine) 16.dp else 4.dp,
                bottomEnd = if (isMine) 4.dp else 16.dp
            ),
            modifier = Modifier.widthIn(max = 290.dp)
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 9.dp
                )
            ) {
                Text(
                    text = message.message,
                    color = if (isMine) Color.Black else Color.White,
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = messageTime,
                    color = if (isMine) {
                        Color.DarkGray
                    } else {
                        Color.LightGray
                    },
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(top = 4.dp)
                )
            }
        }
    }
}

