package com.example.simplechatapp

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Date

class MessageRepository {
    
    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()
    
    private val replyTemplates = listOf(
        "Reply to: \"%s\""
    )
    
    suspend fun addMessage(message: Message) {
        val updatedMessages = _messages.value.toMutableList()
        updatedMessages.add(message)
        _messages.value = updatedMessages
    }
    
    suspend fun addUserMessage(text: String): Message {
        val userMessage = Message(
            id = System.currentTimeMillis().toString(),
            text = text,
            isUser = true,
            timestamp = Date()
        )
        addMessage(userMessage)
        return userMessage
    }
    
    suspend fun simulateReply(userMessage: String, delayMillis: Long = 5000L): Message {
        delay(delayMillis)
        
        val now = System.currentTimeMillis()
        val replyText = replyTemplates.random().format(userMessage)
        
        val replyMessage = Message(
            id = (now + 1).toString(),
            text = replyText,
            isUser = false,
            timestamp = Date(now)
        )
        
        addMessage(replyMessage)
        return replyMessage
    }
    
    fun clearMessages() {
        _messages.value = emptyList()
    }
    
    fun getMessageCount(): Int = _messages.value.size
    
    fun getLastMessage(): Message? = _messages.value.lastOrNull()
}
