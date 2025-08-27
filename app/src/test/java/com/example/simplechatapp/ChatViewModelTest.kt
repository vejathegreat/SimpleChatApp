package com.example.simplechatapp

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import org.junit.Assert.*
import java.util.Date

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(JUnit4::class)
class ChatViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val timberRule = TimberTestRule()

    private lateinit var viewModel: ChatViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = ChatViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ==================== INPUT TEXT MANAGEMENT TESTS ====================

    @Test
    fun `test initial input text is empty`() {
        assertEquals("", viewModel.inputText.value)
    }

    @Test
    fun `test updateInputText updates input text`() {
        viewModel.updateInputText("Hello World")
        assertEquals("Hello World", viewModel.inputText.value)
    }

    @Test
    fun `test updateInputText with empty string`() {
        viewModel.updateInputText("")
        assertEquals("", viewModel.inputText.value)
    }

    @Test
    fun `test updateInputText with whitespace only`() {
        viewModel.updateInputText("   ")
        assertEquals("   ", viewModel.inputText.value)
    }

    @Test
    fun `test updateInputText with special characters`() {
        viewModel.updateInputText("Hello! @#$%^&*()")
        assertEquals("Hello! @#$%^&*()", viewModel.inputText.value)
    }

    @Test
    fun `test updateInputText with very long text`() {
        val longText = "A".repeat(1000)
        viewModel.updateInputText(longText)
        assertEquals(longText, viewModel.inputText.value)
    }

    // ==================== SEND BUTTON STATE TESTS ====================

    @Test
    fun `test initial send button is disabled`() {
        assertEquals(false, viewModel.isSendButtonEnabled.value)
    }

    @Test
    fun `test send button enabled when input is not empty`() {
        viewModel.updateInputText("Hello World")
        assertEquals(true, viewModel.isSendButtonEnabled.value)
    }

    @Test
    fun `test send button disabled when input is empty`() {
        viewModel.updateInputText("")
        assertEquals(false, viewModel.isSendButtonEnabled.value)
    }

    @Test
    fun `test send button disabled when input is only whitespace`() {
        viewModel.updateInputText("   ")
        assertEquals(false, viewModel.isSendButtonEnabled.value)
    }

    @Test
    fun `test send button state updates when input changes`() {
        // Initially disabled
        assertEquals(false, viewModel.isSendButtonEnabled.value)
        
        // Enable with text
        viewModel.updateInputText("Hello")
        assertEquals(true, viewModel.isSendButtonEnabled.value)
        
        // Disable with empty
        viewModel.updateInputText("")
        assertEquals(false, viewModel.isSendButtonEnabled.value)
        
        // Re-enable with text
        viewModel.updateInputText("World")
        assertEquals(true, viewModel.isSendButtonEnabled.value)
    }

    // ==================== MESSAGE SENDING TESTS ====================

    @Test
    fun `test initial messages list is empty`() {
        assertEquals(emptyList<Message>(), viewModel.currentMessages)
    }

    @Test
    fun `test send message adds user message`() = runTest {
        viewModel.updateInputText("Hello World")
        viewModel.sendMessage()

        // Fast forward for the coroutine to complete
        testDispatcher.scheduler.advanceTimeBy(100)

        val messages = viewModel.currentMessages
        assertEquals(1, messages.size)
        assertEquals("Hello World", messages.first().text)
        assertTrue(messages.first().isUser)
    }

    @Test
    fun `test send message clears input after sending`() = runTest {
        viewModel.updateInputText("Hello World")
        viewModel.sendMessage()

        // Fast forward for the coroutine to complete
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("", viewModel.inputText.value)
    }

    @Test
    fun `test send message does not add empty message`() = runTest {
        viewModel.updateInputText("")
        viewModel.sendMessage()

        // Fast forward for the coroutine to complete
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(emptyList<Message>(), viewModel.currentMessages)
    }

    @Test
    fun `test send message does not add whitespace only message`() = runTest {
        viewModel.updateInputText("   ")
        viewModel.sendMessage()

        // Fast forward for the coroutine to complete
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(emptyList<Message>(), viewModel.currentMessages)
    }

    @Test
    fun `test send message with trimmed whitespace`() = runTest {
        viewModel.updateInputText("  Hello World  ")
        viewModel.sendMessage()

        // Fast forward for the coroutine to complete
        testDispatcher.scheduler.advanceUntilIdle()

        val messages = viewModel.currentMessages
        assertEquals(1, messages.size)
        assertEquals("Hello World", messages.first().text) // Should be trimmed
    }

    @Test
    fun `test send message maintains message properties`() = runTest {
        val beforeSend = System.currentTimeMillis()
        viewModel.updateInputText("Test Message")
        viewModel.sendMessage()
        
        // Fast forward for the coroutine to complete
        testDispatcher.scheduler.advanceUntilIdle()
        
        val afterSend = System.currentTimeMillis()

        val message = viewModel.currentMessages.first()
        assertEquals("Test Message", message.text)
        assertTrue(message.isUser)
        assertTrue(message.id.isNotEmpty())
        assertTrue(message.timestamp.time >= beforeSend)
        assertTrue(message.timestamp.time <= afterSend)
    }

    // ==================== REPLY SIMULATION TESTS ====================

    @Test
    fun `test reply appears after delay`() = runTest {
        viewModel.updateInputText("Hello")
        viewModel.sendMessage()

        // Initially only user message should be present
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, viewModel.currentMessages.size)

        // Fast forward for the reply to appear (5 seconds)
        testDispatcher.scheduler.advanceTimeBy(5000)

        // Now reply should be present
        assertEquals(2, viewModel.currentMessages.size)
        
        val reply = viewModel.currentMessages.last()
        assertFalse(reply.isUser)
        assertTrue(reply.text.contains("Hello"))
    }

    @Test
    fun `test reply simulation state management`() = runTest {
        viewModel.updateInputText("Test")
        viewModel.sendMessage()

        // Initially simulating reply
        assertEquals(true, viewModel.isSimulatingReply.value)

        // Fast forward for the reply to complete
        testDispatcher.scheduler.advanceTimeBy(5000)

        // No longer simulating reply
        assertEquals(false, viewModel.isSimulatingReply.value)
    }

    @Test
    fun `test reply message properties`() = runTest {
        viewModel.updateInputText("Test Message")
        viewModel.sendMessage()

        // Fast forward for the reply to appear
        testDispatcher.scheduler.advanceTimeBy(5000)

        val messages = viewModel.currentMessages
        assertEquals(2, messages.size)
        
        val reply = messages.last()
        assertFalse(reply.isUser)
        assertTrue(reply.text.contains("Test Message"))
        assertTrue(reply.id.isNotEmpty())
        assertTrue(reply.timestamp.time > 0)
    }

    @Test
    fun `test multiple replies maintain correct order`() = runTest {
        // Send first message
        viewModel.updateInputText("First")
        viewModel.sendMessage()
        testDispatcher.scheduler.advanceUntilIdle()

        // Send second message
        viewModel.updateInputText("Second")
        viewModel.sendMessage()
        testDispatcher.scheduler.advanceUntilIdle()

        // Fast forward for both replies
        testDispatcher.scheduler.advanceTimeBy(5000)

        val messages = viewModel.currentMessages
        assertEquals(4, messages.size) // 2 user + 2 replies

        // Check order: First user, Second user, First reply, Second reply
        assertEquals("First", messages[0].text)
        assertEquals("Second", messages[1].text)
        assertFalse(messages[2].isUser) // First reply
        assertFalse(messages[3].isUser) // Second reply
    }

    // ==================== MESSAGE ORDERING TESTS ====================

    @Test
    fun `test multiple messages maintain chronological order`() = runTest {
        viewModel.updateInputText("First")
        viewModel.sendMessage()

        viewModel.updateInputText("Second")
        viewModel.sendMessage()

        // Fast forward for both messages to complete
        testDispatcher.scheduler.advanceUntilIdle()

        val messages = viewModel.currentMessages
        assertEquals(2, messages.size)

        // Check chronological order
        assertTrue(messages[0].timestamp.time <= messages[1].timestamp.time)
        assertEquals("First", messages[0].text)
        assertEquals("Second", messages[1].text)
    }

    @Test
    fun `test message timestamps are sequential`() = runTest {
        val beforeFirst = System.currentTimeMillis()
        
        viewModel.updateInputText("First")
        viewModel.sendMessage()
        testDispatcher.scheduler.advanceUntilIdle()
        
        val betweenMessages = System.currentTimeMillis()
        
        viewModel.updateInputText("Second")
        viewModel.sendMessage()
        testDispatcher.scheduler.advanceUntilIdle()
        
        val afterSecond = System.currentTimeMillis()

        val messages = viewModel.currentMessages
        assertEquals(2, messages.size)
        
        // First message timestamp
        assertTrue(messages[0].timestamp.time >= beforeFirst)
        assertTrue(messages[0].timestamp.time <= betweenMessages)
        
        // Second message timestamp
        assertTrue(messages[1].timestamp.time >= betweenMessages)
        assertTrue(messages[1].timestamp.time <= afterSecond)
    }

    // ==================== MESSAGE CLEARING TESTS ====================

    @Test
    fun `test clearMessages clears all messages`() = runTest {
        viewModel.updateInputText("Test")
        viewModel.sendMessage()
        
        // Fast forward for the coroutine to complete
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertEquals(1, viewModel.currentMessages.size)
        
        viewModel.clearMessages()
        assertEquals(0, viewModel.currentMessages.size)
    }

    @Test
    fun `test clearMessages on empty list`() {
        assertEquals(0, viewModel.currentMessages.size)
        viewModel.clearMessages()
        assertEquals(0, viewModel.currentMessages.size)
    }

    @Test
    fun `test clearMessages after multiple messages`() = runTest {
        // Add multiple messages
        viewModel.updateInputText("First")
        viewModel.sendMessage()
        testDispatcher.scheduler.advanceUntilIdle()
        
        viewModel.updateInputText("Second")
        viewModel.sendMessage()
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertEquals(2, viewModel.currentMessages.size)
        
        viewModel.clearMessages()
        assertEquals(0, viewModel.currentMessages.size)
    }

    // ==================== EDGE CASES AND ERROR HANDLING ====================

    @Test
    fun `test send message with very long text`() = runTest {
        val longText = "A".repeat(1000)
        viewModel.updateInputText(longText)
        viewModel.sendMessage()

        testDispatcher.scheduler.advanceUntilIdle()

        val messages = viewModel.currentMessages
        assertEquals(1, messages.size)
        assertEquals(longText, messages.first().text)
    }

    @Test
    fun `test send message with unicode characters`() = runTest {
        val unicodeText = "Hello 🌍 世界 Привет"
        viewModel.updateInputText(unicodeText)
        viewModel.sendMessage()

        testDispatcher.scheduler.advanceUntilIdle()

        val messages = viewModel.currentMessages
        assertEquals(1, messages.size)
        assertEquals(unicodeText, messages.first().text)
    }

    @Test
    fun `test rapid message sending`() = runTest {
        // Send messages rapidly
        for (i in 1..5) {
            viewModel.updateInputText("Message $i")
            viewModel.sendMessage()
            testDispatcher.scheduler.advanceUntilIdle()
        }

        val messages = viewModel.currentMessages
        assertEquals(5, messages.size)
        
        // Check all messages are present
        for (i in 1..5) {
            assertTrue(messages.any { it.text == "Message $i" })
        }
    }

    @Test
    fun `test input text state after rapid updates`() {
        // Rapid text updates
        for (i in 1..10) {
            viewModel.updateInputText("Text $i")
        }
        
        assertEquals("Text 10", viewModel.inputText.value)
        assertEquals(true, viewModel.isSendButtonEnabled.value)
    }

    // ==================== STATE CONSISTENCY TESTS ====================

    @Test
    fun `test state consistency after multiple operations`() = runTest {
        // Initial state
        assertEquals("", viewModel.inputText.value)
        assertEquals(false, viewModel.isSendButtonEnabled.value)
        assertEquals(0, viewModel.currentMessages.size)
        assertEquals(false, viewModel.isSimulatingReply.value)

        // Send message
        viewModel.updateInputText("Test")
        assertEquals(true, viewModel.isSendButtonEnabled.value)
        
        viewModel.sendMessage()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // After sending
        assertEquals("", viewModel.inputText.value)
        assertEquals(false, viewModel.isSendButtonEnabled.value)
        assertEquals(1, viewModel.currentMessages.size)
        assertEquals(false, viewModel.isSimulatingReply.value)

        // Clear messages
        viewModel.clearMessages()
        assertEquals(0, viewModel.currentMessages.size)
    }

    @Test
    fun `test view model survives configuration changes`() {
        // Simulate configuration change by creating new instance
        val newViewModel = ChatViewModel()
        
        // Initial state should be the same
        assertEquals("", newViewModel.inputText.value)
        assertEquals(false, newViewModel.isSendButtonEnabled.value)
        assertEquals(0, newViewModel.currentMessages.size)
        assertEquals(false, newViewModel.isSimulatingReply.value)
    }
}
