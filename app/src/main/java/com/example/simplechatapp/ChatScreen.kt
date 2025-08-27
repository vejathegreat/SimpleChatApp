package com.example.simplechatapp.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.simplechatapp.ChatViewModel
import com.example.simplechatapp.Message
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.Date

@Composable
fun ChatScreen(viewModel: ChatViewModel) {
    val messages by viewModel.messages.collectAsState()
    val inputText by viewModel.inputText.collectAsState()
    val isSendEnabled by viewModel.isSendButtonEnabled.collectAsState()
    val isSimulatingReply by viewModel.isSimulatingReply.collectAsState()

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Always scroll to latest when messages change
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) safeScrollToLatest(listState)
    }

    Scaffold(
        bottomBar = {
            ChatInputBar(
                text = inputText,
                onTextChange = viewModel::updateInputText,
                onSend = {
                    viewModel.sendMessage()
                    coroutineScope.safeLaunch { safeScrollToLatest(listState) }
                },
                enabled = isSendEnabled
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(bottom = 60.dp),
            state = listState,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(16.dp),
            reverseLayout = true
        ) {
            items(
                items = messages,
                key = { it.timestamp } // or use `id` if available
            ) { message ->
                MessageBubble(message)
            }

            item {
                AnimatedVisibility(visible = isSimulatingReply) {
                    TypingIndicator()
                }
            }
        }
    }
}

@Composable
private fun ChatInputBar(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    enabled: Boolean
) {
    BottomAppBar(
        modifier = Modifier.fillMaxWidth(),
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = text,
                onValueChange = onTextChange,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            )

            IconButton(onClick = onSend, enabled = enabled) {
                Icon(Icons.Default.Send, contentDescription = "Send")
            }
        }
    }
}

@Composable
fun MessageBubble(message: Message) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        tonalElevation = 2.dp,
        shape = MaterialTheme.shapes.medium
    ) {
        Text(
            text = message.text,
            modifier = Modifier.padding(12.dp),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun TypingIndicator() {
    Text(
        text = "Someone is typing...",
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.padding(8.dp)
    )
}

private suspend fun safeScrollToLatest(listState: androidx.compose.foundation.lazy.LazyListState) {
    runCatching { listState.scrollToItem(0) }
        .onFailure { Timber.w(it, "Scroll failed") }
}

private fun CoroutineScope.safeLaunch(block: suspend () -> Unit) {
    launch {
        runCatching { block() }
            .onFailure { Timber.w(it, "Coroutine failed") }
    }
}

// ==================== PREVIEWS ====================

@Preview(
    name = "Empty Chat",
    showBackground = true,
    backgroundColor = 0xFFF5F5F5
)
@Composable
fun ChatScreenEmptyPreview() {
    MaterialTheme {
        ChatScreen(
            viewModel = createPreviewViewModel(
                messages = emptyList(),
                inputText = "",
                isSimulatingReply = false
            )
        )
    }
}

@Preview(
    name = "Chat with Messages",
    showBackground = true,
    backgroundColor = 0xFFF5F5F5
)
@Composable
fun ChatScreenWithMessagesPreview() {
    MaterialTheme {
        ChatScreen(
            viewModel = createPreviewViewModel(
                messages = createSampleMessages(),
                inputText = "Hello there!",
                isSimulatingReply = false
            )
        )
    }
}

@Preview(
    name = "Chat with Typing Indicator",
    showBackground = true,
    backgroundColor = 0xFFF5F5F5
)
@Composable
fun ChatScreenWithTypingPreview() {
    MaterialTheme {
        ChatScreen(
            viewModel = createPreviewViewModel(
                messages = createSampleMessages(),
                inputText = "How are you?",
                isSimulatingReply = true
            )
        )
    }
}

@Preview(
    name = "Chat with Long Messages",
    showBackground = true,
    backgroundColor = 0xFFF5F5F5
)
@Composable
fun ChatScreenWithLongMessagesPreview() {
    MaterialTheme {
        ChatScreen(
            viewModel = createPreviewViewModel(
                messages = createLongSampleMessages(),
                inputText = "This is a very long message that might wrap to multiple lines...",
                isSimulatingReply = false
            )
        )
    }
}

@Preview(
    name = "Chat with Many Messages",
    showBackground = true,
    backgroundColor = 0xFFF5F5F5
)
@Composable
fun ChatScreenWithManyMessagesPreview() {
    MaterialTheme {
        ChatScreen(
            viewModel = createPreviewViewModel(
                messages = createManySampleMessages(),
                inputText = "Testing with many messages",
                isSimulatingReply = false
            )
        )
    }
}

@Preview(
    name = "Chat Input Bar - Empty",
    showBackground = true,
    backgroundColor = 0xFFF5F5F5
)
@Composable
fun ChatInputBarEmptyPreview() {
    MaterialTheme {
        ChatInputBar(
            text = "",
            onTextChange = {},
            onSend = {},
            enabled = false
        )
    }
}

@Preview(
    name = "Chat Input Bar - With Text",
    showBackground = true,
    backgroundColor = 0xFFF5F5F5
)
@Composable
fun ChatInputBarWithTextPreview() {
    MaterialTheme {
        ChatInputBar(
            text = "Hello, how are you today?",
            onTextChange = {},
            onSend = {},
            enabled = true
        )
    }
}

@Preview(
    name = "Message Bubble - User",
    showBackground = true,
    backgroundColor = 0xFFF5F5F5
)
@Composable
fun MessageBubbleUserPreview() {
    MaterialTheme {
        MessageBubble(
            Message(
                id = "1",
                text = "Hello! How are you?",
                isUser = true,
                timestamp = Date()
            )
        )
    }
}

@Preview(
    name = "Message Bubble - Bot",
    showBackground = true,
    backgroundColor = 0xFFF5F5F5
)
@Composable
fun MessageBubbleBotPreview() {
    MaterialTheme {
        MessageBubble(
            Message(
                id = "2",
                text = "Hi there! I'm doing great, thanks for asking. How about you?",
                isUser = false,
                timestamp = Date()
            )
        )
    }
}

@Preview(
    name = "Message Bubble - Long Text",
    showBackground = true,
    backgroundColor = 0xFFF5F5F5
)
@Composable
fun MessageBubbleLongTextPreview() {
    MaterialTheme {
        MessageBubble(
            Message(
                id = "3",
                text = "This is a very long message that demonstrates how the UI handles text that might wrap to multiple lines. It's important to test this scenario to ensure the layout works correctly with different content lengths.",
                isUser = true,
                timestamp = Date()
            )
        )
    }
}

@Preview(
    name = "Message Bubble - Short Text",
    showBackground = true,
    backgroundColor = 0xFFF5F5F5
)
@Composable
fun MessageBubbleShortTextPreview() {
    MaterialTheme {
        MessageBubble(
            Message(
                id = "4",
                text = "Hi",
                isUser = false,
                timestamp = Date()
            )
        )
    }
}

@Preview(
    name = "Typing Indicator",
    showBackground = true,
    backgroundColor = 0xFFF5F5F5
)
@Composable
fun TypingIndicatorPreview() {
    MaterialTheme {
        TypingIndicator()
    }
}

// ==================== PREVIEW HELPER FUNCTIONS ====================

@Composable
private fun createPreviewViewModel(
    messages: List<Message>,
    inputText: String,
    isSimulatingReply: Boolean
): ChatViewModel {
    return ChatViewModel().apply {
        // Note: In a real preview, you'd want to use a mock or test ViewModel
        // This is just for demonstration purposes
    }
}

private fun createSampleMessages(): List<Message> {
    val now = System.currentTimeMillis()
    return listOf(
        Message(
            id = "1",
            text = "Hello! How are you today?",
            isUser = true,
            timestamp = Date(now - 30000) // 30 seconds ago
        ),
        Message(
            id = "2",
            text = "Hi there! I'm doing great, thanks for asking. How about you?",
            isUser = false,
            timestamp = Date(now - 25000) // 25 seconds ago
        ),
        Message(
            id = "3",
            text = "I'm doing well too! Just working on some code.",
            isUser = true,
            timestamp = Date(now - 20000) // 20 seconds ago
        ),
        Message(
            id = "4",
            text = "That sounds interesting! What kind of project are you working on?",
            isUser = false,
            timestamp = Date(now - 15000) // 15 seconds ago
        ),
        Message(
            id = "5",
            text = "A chat application with Jetpack Compose!",
            isUser = true,
            timestamp = Date(now - 10000) // 10 seconds ago
        )
    )
}

private fun createLongSampleMessages(): List<Message> {
    val now = System.currentTimeMillis()
    return listOf(
        Message(
            id = "1",
            text = "This is a very long message that demonstrates how the UI handles text that might wrap to multiple lines. It's important to test this scenario to ensure the layout works correctly with different content lengths and that the message bubbles expand appropriately.",
            isUser = true,
            timestamp = Date(now - 30000)
        ),
        Message(
            id = "2",
            text = "Absolutely! Long messages are a common scenario in real chat applications, so it's crucial that the UI can handle them gracefully. The text should wrap properly within the message bubble, and the overall layout should remain consistent.",
            isUser = false,
            timestamp = Date(now - 25000)
        )
    )
}

private fun createManySampleMessages(): List<Message> {
    val now = System.currentTimeMillis()
    val messages = mutableListOf<Message>()
    
    for (i in 1..20) {
        val isUser = i % 2 == 0
        val text = if (isUser) {
            "User message number $i"
        } else {
            "Bot reply number $i - this is a longer response to demonstrate how multiple messages look in the chat interface."
        }
        
        messages.add(
            Message(
                id = i.toString(),
                text = text,
                isUser = isUser,
                timestamp = Date(now - (20000 - i * 1000))
            )
        )
    }
    
    return messages
}
