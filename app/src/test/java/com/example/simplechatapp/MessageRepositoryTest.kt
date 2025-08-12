package com.example.simplechatapp

import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.Assert.*
import java.util.Date

class MessageRepositoryTest {

    @Test
    fun `test addUserMessage adds user message correctly`() = runTest {
        val repository = MessageRepository()
        val messageText = "Hello World"
        
        val message = repository.addUserMessage(messageText)
        
        assertEquals(messageText, message.text)
        assertTrue(message.isUser)
        assertNotNull(message.timestamp)
        assertNotNull(message.id)
        
        val messages = repository.messages.value
        assertEquals(1, messages.size)
        assertEquals(message, messages.first())
    }
    
    @Test
    fun `test simulateReply adds reply message correctly`() = runTest {
        val repository = MessageRepository()
        val userMessage = "Test message"
        
        // Add user message first
        repository.addUserMessage(userMessage)
        
        // Simulate reply with minimal delay for testing
        val reply = repository.simulateReply(userMessage, 100L)
        
        assertFalse(reply.isUser)
        assertTrue(reply.text.contains(userMessage))
        assertNotNull(reply.timestamp)
        assertNotNull(reply.id)
        
        val messages = repository.messages.value
        assertEquals(2, messages.size)
        assertEquals(reply, messages.last())
    }
    
    @Test
    fun `test clearMessages removes all messages`() = runTest {
        val repository = MessageRepository()
        
        // Add some messages
        repository.addUserMessage("Message 1")
        repository.addUserMessage("Message 2")
        
        assertEquals(2, repository.getMessageCount())
        
        // Clear messages
        repository.clearMessages()
        
        assertEquals(0, repository.getMessageCount())
        assertTrue(repository.messages.value.isEmpty())
    }
    
    @Test
    fun `test getMessageCount returns correct count`() = runTest {
        val repository = MessageRepository()
        
        assertEquals(0, repository.getMessageCount())
        
        repository.addUserMessage("Message 1")
        assertEquals(1, repository.getMessageCount())
        
        repository.addUserMessage("Message 2")
        assertEquals(2, repository.getMessageCount())
    }
    
    @Test
    fun `test getLastMessage returns correct message`() = runTest {
        val repository = MessageRepository()
        
        assertNull(repository.getLastMessage())
        
        val firstMessage = repository.addUserMessage("First")
        assertEquals(firstMessage, repository.getLastMessage())
        
        val secondMessage = repository.addUserMessage("Second")
        assertEquals(secondMessage, repository.getLastMessage())
    }
}
