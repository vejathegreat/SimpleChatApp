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

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(JUnit4::class)
class ChatViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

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
    fun `test send message adds user message`() = runTest {
        viewModel.updateInputText("Hello World")
        viewModel.sendMessage()

        // Fast forward for the coroutine to complete
        testDispatcher.scheduler.advanceTimeBy(100)

        val messages = viewModel.messages.value
        assertEquals(1, messages.size)
        assertEquals("Hello World", messages.first().text)
        assertTrue(messages.first().isUser)
    }

    @Test
    fun `test send message clears input`() = runTest {
        viewModel.updateInputText("Hello World")
        viewModel.sendMessage()

        // Fast forward for the coroutine to complete
        testDispatcher.scheduler.advanceTimeBy(100)

        assertEquals("", viewModel.inputText.value)
    }

    @Test
    fun `test send message does not add empty message`() = runTest {
        viewModel.updateInputText("")
        viewModel.sendMessage()

        // Fast forward for the coroutine to complete
        testDispatcher.scheduler.advanceTimeBy(100)

        assertEquals(emptyList<Message>(), viewModel.messages.value)
    }

    @Test
    fun `test send message does not add whitespace only message`() = runTest {
        viewModel.updateInputText("   ")
        viewModel.sendMessage()

        // Fast forward for the coroutine to complete
        testDispatcher.scheduler.advanceTimeBy(100)

        assertEquals(emptyList<Message>(), viewModel.messages.value)
    }

    @Test
    fun `test reply appears after delay`() = runTest {
        viewModel.updateInputText("Hello")
        viewModel.sendMessage()

        // Initially only user message should be present
        testDispatcher.scheduler.advanceTimeBy(100)
        assertEquals(1, viewModel.messages.value.size)

        // Fast forward for the reply to appear
        testDispatcher.scheduler.advanceTimeBy(5000)

        // Now reply should be present
        assertEquals(2, viewModel.messages.value.size)
        
        val reply = viewModel.messages.value.last()
        assertFalse(reply.isUser)
        assertTrue(reply.text.contains("Hello"))
    }

    @Test
    fun `test multiple messages maintain order`() = runTest {
        viewModel.updateInputText("First")
        viewModel.sendMessage()

        viewModel.updateInputText("Second")
        viewModel.sendMessage()

        // Fast forward for both messages and replies
        testDispatcher.scheduler.advanceTimeBy(100)

        val messages = viewModel.messages.value
        assertEquals(2, messages.size) // 2 user messages

        // Check order: First user message, Second user message
        assertEquals("First", messages[0].text)
        assertEquals("Second", messages[1].text)
    }

    @Test
    fun `test message timestamps are set`() = runTest {
        val beforeSend = System.currentTimeMillis()
        viewModel.updateInputText("Test")
        viewModel.sendMessage()
        
        // Fast forward for the coroutine to complete
        testDispatcher.scheduler.advanceTimeBy(100)
        
        val afterSend = System.currentTimeMillis()

        val message = viewModel.messages.value.first()
        assertTrue(message.timestamp.time >= beforeSend)
        assertTrue(message.timestamp.time <= afterSend)
    }

    @Test
    fun `test clearMessages clears all messages`() = runTest {
        viewModel.updateInputText("Test")
        viewModel.sendMessage()
        
        // Fast forward for the coroutine to complete
        testDispatcher.scheduler.advanceTimeBy(100)
        
        assertEquals(1, viewModel.messages.value.size)
        
        viewModel.clearMessages()
        assertEquals(0, viewModel.messages.value.size)
    }
}
