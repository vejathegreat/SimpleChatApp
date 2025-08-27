package com.example.simplechatapp

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import timber.log.Timber
import java.util.Date

class MessageRepository {

    private val _messages = MutableStateFlow(emptyList<Message>())
    val messages: StateFlow<List<Message>> get() = _messages

    val currentMessages: List<Message> get() = _messages.value

    private val replyTemplates = listOf(
        "Thanks for sharing that! \"%s\"",
        "Interesting point about \"%s\"",
        "I see what you mean regarding \"%s\"",
        "That's a good observation: \"%s\"",
        "Thanks for letting me know about \"%s\"",
        "Hmm, I'll think about \"%s\"",
        "Oh, really? \"%s\"",
        "Got it: \"%s\"",
        "Good to know — \"%s\""
    )

    private fun updateMessages(newMessage: Message) {
        _messages.value = _messages.value + newMessage
        Timber.d("Added message: %s", newMessage.text)
    }

    suspend fun addUserMessage(text: String): Message =
        Message(
            id = System.currentTimeMillis().toString(),
            text = text,
            isUser = true,
            timestamp = Date()
        ).also { updateMessages(it) }

    suspend fun simulateReply(userMessage: String, delayMillis: Long = 5000L): Message {
        delay(delayMillis)
        val now = System.currentTimeMillis()
        val replyText = replyTemplates.random().format(userMessage)
        return Message(
            id = (now + 1).toString(),
            text = replyText,
            isUser = false,
            timestamp = Date(now)
        ).also { updateMessages(it) }
    }

    fun clearMessages() {
        _messages.value = emptyList()
        Timber.d("Cleared all messages")
    }

    fun getMessageCount(): Int = _messages.value.size
    fun getLastMessage(): Message? = _messages.value.lastOrNull()
}
