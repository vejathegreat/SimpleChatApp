package com.example.simplechatapp

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.simplechatapp.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ChatScreen(viewModel: ChatViewModel) {
    val messages by viewModel.messages.collectAsState()
    val inputText by viewModel.inputText.collectAsState()
    val isSendButtonEnabled by viewModel.isSendButtonEnabled.collectAsState()
    val isSimulatingReply by viewModel.isSimulatingReply.collectAsState()

    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current

    // Scroll to the latest message on new message arrival
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            try {
                listState.scrollToItem(messages.size - 1)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Messages list - takes up all available space above the input
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(bottom = 80.dp), // Space for input
            state = listState,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            items(messages) { message ->
                MessageBubble(message = message)
            }
            
            // Show typing indicator at the bottom of messages if simulating reply
            if (isSimulatingReply) {
                item {
                    TypingIndicator()
                }
            }
        }

        // Chat input - sticky at the bottom
        ChatInput(
            text = inputText,
            onTextChange = viewModel::updateInputText,
            onSend = {
                try {
                    viewModel.sendMessage()
                    focusManager.clearFocus()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            isSendEnabled = isSendButtonEnabled,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun MessageBubble(message: Message) {
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val bubbleColor = if (message.isUser) UserMessageColor else ReplyMessageColor
    val textColor = if (message.isUser) Color.White else ReplyTextColor
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 280.dp),
            shape = RoundedCornerShape(16.dp),
            color = bubbleColor,
            border = if (!message.isUser) BorderStroke(1.dp, ReplyMessageBorderColor) else null,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = message.text,
                    color = textColor,
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = timeFormat.format(message.timestamp),
                    color = if (message.isUser) Color.White.copy(alpha = 0.7f) else TimestampColor,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.align(if (message.isUser) Alignment.End else Alignment.Start)
                )
            }
        }
    }
}

@Composable
private fun ChatInput(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    isSendEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = onTextChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Type your message...") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (isSendEnabled) onSend()
                }),
                maxLines = 3,
                shape = RoundedCornerShape(24.dp),
                singleLine = false
            )

            Spacer(modifier = Modifier.width(12.dp))

            FloatingActionButton(
                onClick = {
                    if (isSendEnabled) onSend()
                },
                modifier = Modifier.size(48.dp),
                containerColor = if (isSendEnabled) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
            ) {
                Icon(
                    imageVector = Icons.Filled.Send,
                    contentDescription = "Send",
                    tint = if (isSendEnabled) Color.White else Color.Gray
                )
            }
        }
    }
}

@Composable
private fun TypingIndicator() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shadowElevation = 2.dp,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "●",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "●",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "●",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Typing...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ChatScreenPreview() {
    SimpleChatAppTheme {
        val previewViewModel = ChatViewModel()
        
        // Add some sample messages for the preview
        LaunchedEffect(Unit) {
            previewViewModel.updateInputText("Hello! How are you?")
            previewViewModel.sendMessage()
            
            // Add a reply after a short delay for preview
            kotlinx.coroutines.delay(100)
            previewViewModel.updateInputText("I'm doing great, thanks for asking!")
            previewViewModel.sendMessage()
        }
        
        ChatScreen(viewModel = previewViewModel)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ChatScreenEmptyPreview() {
    SimpleChatAppTheme {
        ChatScreen(viewModel = ChatViewModel())
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ChatScreenWithTypingPreview() {
    SimpleChatAppTheme {
        val previewViewModel = ChatViewModel()
        
        // Add a sample message and show typing indicator
        LaunchedEffect(Unit) {
            previewViewModel.updateInputText("Can you help me?")
            previewViewModel.sendMessage()
        }
        
        ChatScreen(viewModel = previewViewModel)
    }
}