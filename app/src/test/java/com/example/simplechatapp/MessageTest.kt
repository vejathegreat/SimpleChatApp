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

    // ==================== EDGE CASES TESTS ====================

    @Test
    fun `test message with empty text`() {
        val message = Message("1", "", false, Date())
        assertEquals("", message.text)
        assertFalse(message.isUser)
    }

    @Test
    fun `test message with very long text`() {
        val longText = "A".repeat(1000)
        val message = Message("1", longText, true, Date())
        assertEquals(longText, message.text)
        assertEquals(1000, message.text.length)
    }

    @Test
    fun `test message with unicode characters`() {
        val unicodeText = "Hello 🌍 世界 Привет 🚀"
        val message = Message("1", unicodeText, false, Date())
        assertEquals(unicodeText, message.text)
        assertTrue(message.text.contains("🌍"))
        assertTrue(message.text.contains("世界"))
    }

    @Test
    fun `test message with special characters`() {
        val specialText = "!@#$%^&*()_+-=[]{}|;':\",./<>?"
        val message = Message("1", specialText, true, Date())
        assertEquals(specialText, message.text)
    }

    @Test
    fun `test message with whitespace only`() {
        val whitespaceText = "   \t\n\r   "
        val message = Message("1", whitespaceText, false, Date())
        assertEquals(whitespaceText, message.text)
    }

    // ==================== ID VALIDATION TESTS ====================

    @Test
    fun `test message with numeric id`() {
        val message = Message("12345", "Test", true, Date())
        assertEquals("12345", message.id)
    }

    @Test
    fun `test message with uuid style id`() {
        val uuidId = "550e8400-e29b-41d4-a716-446655440000"
        val message = Message(uuidId, "Test", false, Date())
        assertEquals(uuidId, message.id)
    }

    @Test
    fun `test message with empty id`() {
        val message = Message("", "Test", true, Date())
        assertEquals("", message.id)
    }

    @Test
    fun `test message with very long id`() {
        val longId = "A".repeat(100)
        val message = Message(longId, "Test", false, Date())
        assertEquals(longId, message.id)
        assertEquals(100, message.id.length)
    }

    // ==================== TIMESTAMP TESTS ====================

    @Test
    fun `test message with current timestamp`() {
        val beforeCreation = System.currentTimeMillis()
        val message = Message("1", "Test", true, Date())
        val afterCreation = System.currentTimeMillis()

        assertTrue(message.timestamp.time >= beforeCreation)
        assertTrue(message.timestamp.time <= afterCreation)
    }

    @Test
    fun `test message with past timestamp`() {
        val pastTime = Date(System.currentTimeMillis() - 86400000) // 1 day ago
        val message = Message("1", "Test", false, pastTime)
        assertEquals(pastTime, message.timestamp)
        assertTrue(message.timestamp.time < System.currentTimeMillis())
    }

    @Test
    fun `test message with future timestamp`() {
        val futureTime = Date(System.currentTimeMillis() + 86400000) // 1 day from now
        val message = Message("1", "Test", true, futureTime)
        assertEquals(futureTime, message.timestamp)
        assertTrue(message.timestamp.time > System.currentTimeMillis())
    }

    @Test
    fun `test message with epoch timestamp`() {
        val epochTime = Date(0L)
        val message = Message("1", "Test", false, epochTime)
        assertEquals(epochTime, message.timestamp)
        assertEquals(0L, message.timestamp.time)
    }

    @Test
    fun `test message with very old timestamp`() {
        val oldTime = Date(-86400000000000L) // Very old date
        val message = Message("1", "Test", true, oldTime)
        assertEquals(oldTime, message.timestamp)
        assertTrue(message.timestamp.time < 0)
    }

    // ==================== USER TYPE TESTS ====================

    @Test
    fun `test user message properties`() {
        val message = Message("1", "User message", true, Date())
        assertTrue(message.isUser)
        assertFalse(!message.isUser)
    }

    @Test
    fun `test bot message properties`() {
        val message = Message("1", "Bot reply", false, Date())
        assertFalse(message.isUser)
        assertTrue(!message.isUser)
    }

    // ==================== DATA INTEGRITY TESTS ====================

    @Test
    fun `test message data immutability`() {
        val originalTimestamp = Date()
        val message = Message("1", "Test", true, originalTimestamp)
        
        // Verify original data is unchanged
        assertEquals("1", message.id)
        assertEquals("Test", message.text)
        assertTrue(message.isUser)
        assertEquals(originalTimestamp, message.timestamp)
        
        // Create modified copy
        val modified = message.copy(text = "Modified", isUser = false)
        
        // Verify original is unchanged
        assertEquals("Test", message.text)
        assertTrue(message.isUser)
        
        // Verify modified has new values
        assertEquals("Modified", modified.text)
        assertFalse(modified.isUser)
    }

    @Test
    fun `test message hash code consistency`() {
        val timestamp = Date()
        val message1 = Message("1", "Test", true, timestamp)
        val message2 = Message("1", "Test", true, timestamp)
        
        assertEquals(message1.hashCode(), message2.hashCode())
        
        val message3 = Message("2", "Test", true, timestamp)
        assertNotEquals(message1.hashCode(), message3.hashCode())
    }

    @Test
    fun `test message toString format`() {
        val timestamp = Date(1234567890000L) // Fixed timestamp for consistent testing
        val message = Message("test-id", "Hello World", true, timestamp)
        val toString = message.toString()
        
        assertTrue(toString.contains("test-id"))
        assertTrue(toString.contains("Hello World"))
        assertTrue(toString.contains("true"))
        assertTrue(toString.contains("Message"))
    }

    // ==================== COMPARISON TESTS ====================

    @Test
    fun `test message comparison by timestamp`() {
        val earlier = Message("1", "First", true, Date(1000L))
        val later = Message("2", "Second", false, Date(2000L))
        
        assertTrue(earlier.timestamp.before(later.timestamp))
        assertTrue(later.timestamp.after(earlier.timestamp))
    }

    @Test
    fun `test message comparison by id`() {
        val message1 = Message("1", "Test", true, Date())
        val message2 = Message("2", "Test", true, Date())
        
        assertNotEquals(message1.id, message2.id)
        assertNotEquals(message1, message2)
    }

    // ==================== STRESS TESTS ====================

    @Test
    fun `test multiple message creation`() {
        val messages = mutableListOf<Message>()
        val baseTime = System.currentTimeMillis()
        
        for (i in 1..100) {
            val message = Message(
                id = "msg_$i",
                text = "Message number $i",
                isUser = i % 2 == 0,
                timestamp = Date(baseTime + i)
            )
            messages.add(message)
        }
        
        assertEquals(100, messages.size)
        
        // Verify all messages are unique
        val uniqueIds = messages.map { it.id }.toSet()
        assertEquals(100, uniqueIds.size)
        
        // Verify user/bot distribution
        val userMessages = messages.count { it.isUser }
        val botMessages = messages.count { !it.isUser }
        assertEquals(50, userMessages)
        assertEquals(50, botMessages)
    }

    @Test
    fun `test message with maximum text length`() {
        val maxText = "A".repeat(10000)
        val message = Message("1", maxText, false, Date())
        
        assertEquals(maxText, message.text)
        assertEquals(10000, message.text.length)
        
        // Verify text integrity
        assertTrue(message.text.all { it == 'A' })
    }

    // ==================== BOUNDARY TESTS ====================

    @Test
    fun `test message with single character text`() {
        val message = Message("1", "A", true, Date())
        assertEquals("A", message.text)
        assertEquals(1, message.text.length)
    }

    @Test
    fun `test message with single character id`() {
        val message = Message("A", "Test", false, Date())
        assertEquals("A", message.id)
        assertEquals(1, message.id.length)
    }

    @Test
    fun `test message with null safe properties`() {
        // This test verifies that the data class handles null values properly
        // Since all properties are non-null, this should compile and work correctly
        val message = Message("1", "Test", true, Date())
        
        // Verify all properties are accessible and non-null
        assertNotNull(message.id)
        assertNotNull(message.text)
        assertNotNull(message.timestamp)
        assertNotNull(message.isUser)
    }
}
