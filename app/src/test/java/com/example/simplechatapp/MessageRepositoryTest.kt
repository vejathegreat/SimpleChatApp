package com.example.simplechatapp

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MessageRepositoryTest {

    private lateinit var repository: MessageRepository

    @Before
    fun setup() {
        repository = MessageRepository()
        repository.clearMessages()
    }

    @Test
    fun testAddUserMessage() = runTest {
        val text = "User message"
        val userMessage = repository.addUserMessage(text)

        assertEquals(1, repository.getMessageCount())
        assertEquals(text, userMessage.text)
        assertTrue(userMessage.isUser)
    }

    @Test
    fun testSimulateReply() = runTest {
        val userText = "Hi there"
        val reply = repository.simulateReply(userText, delayMillis = 10L) // short delay for test

        assertEquals(1, repository.getMessageCount())
        assertFalse(reply.isUser)
        assertTrue(reply.text.contains(userText))
    }

    @Test
    fun testClearMessages() = runTest {
        repository.addUserMessage("Message 1")
        repository.addUserMessage("Message 2")
        assertEquals(2, repository.getMessageCount())

        repository.clearMessages()
        assertEquals(0, repository.getMessageCount())
        assertNull(repository.getLastMessage())
    }

    @Test
    fun testGetMessageCountAndLastMessage() = runTest {
        assertEquals(0, repository.getMessageCount())
        assertNull(repository.getLastMessage())

        val m1 = repository.addUserMessage("First")
        val m2 = repository.addUserMessage("Second")

        assertEquals(2, repository.getMessageCount())
        assertEquals(m2.id, repository.getLastMessage()?.id)
    }

    @Test
    fun testMessageOrdering() = runTest {
        val firstMessage = repository.addUserMessage("First message")
        val secondMessage = repository.addUserMessage("Second message")

        val messages = repository.currentMessages
        assertEquals(2, messages.size)
        assertEquals(firstMessage.id, messages[0].id)
        assertEquals(secondMessage.id, messages[1].id)
    }

    @Test
    fun testSimulateReplyWithCustomDelay() = runTest {
        val userText = "Test message"
        val customDelay = 100L
        
        val startTime = System.currentTimeMillis()
        val reply = repository.simulateReply(userText, delayMillis = customDelay)
        val endTime = System.currentTimeMillis()
        
        // Verify the reply was created correctly
        assertFalse(reply.isUser)
        assertTrue(reply.text.contains(userText))
        assertEquals(1, repository.getMessageCount())
    }

    @Test
    fun testMultipleUserMessages() = runTest {
        val messages = listOf("Hello", "How are you?", "Nice to meet you!")
        
        messages.forEach { text ->
            val message = repository.addUserMessage(text)
            assertEquals(text, message.text)
            assertTrue(message.isUser)
        }
        
        assertEquals(messages.size, repository.getMessageCount())
    }

    @Test
    fun testSimulateReplyAfterUserMessage() = runTest {
        // Add user message first
        val userMessage = repository.addUserMessage("Hello")
        assertEquals(1, repository.getMessageCount())
        
        // Simulate reply
        val reply = repository.simulateReply("Hello", delayMillis = 10L)
        assertEquals(2, repository.getMessageCount())
        
        // Verify both messages are present
        val allMessages = repository.currentMessages
        assertEquals(2, allMessages.size)
        assertTrue(allMessages[0].isUser) // First message should be user
        assertFalse(allMessages[1].isUser) // Second message should be bot reply
    }
}
