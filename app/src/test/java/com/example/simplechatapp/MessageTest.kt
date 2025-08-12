package com.example.simplechatapp

import org.junit.Test
import org.junit.Assert.*
import java.util.Date

class MessageTest {

    @Test
    fun `test message creation with valid data`() {
        val timestamp = Date()
        val message = Message(
            id = "1",
            text = "Hello World",
            isUser = true,
            timestamp = timestamp
        )

        assertEquals("1", message.id)
        assertEquals("Hello World", message.text)
        assertTrue(message.isUser)
        assertEquals(timestamp, message.timestamp)
    }

    @Test
    fun `test message equality`() {
        val timestamp = Date()
        val message1 = Message("1", "Test", true, timestamp)
        val message2 = Message("1", "Test", true, timestamp)
        val message3 = Message("2", "Test", true, timestamp)

        assertEquals(message1, message2)
        assertNotEquals(message1, message3)
    }

    @Test
    fun `test message copy`() {
        val original = Message("1", "Original", true, Date())
        val copied = original.copy(text = "Modified")

        assertEquals("1", copied.id)
        assertEquals("Modified", copied.text)
        assertEquals(original.isUser, copied.isUser)
        assertEquals(original.timestamp, copied.timestamp)
    }
}
