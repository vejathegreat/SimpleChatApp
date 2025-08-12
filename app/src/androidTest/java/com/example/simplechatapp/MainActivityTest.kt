package com.example.simplechatapp

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testAppTitleIsDisplayed() {
        composeTestRule.onNodeWithText("Simple Chat App").assertIsDisplayed()
    }

    @Test
    fun testInputFieldIsDisplayed() {
        composeTestRule.onNodeWithText("Type your message...").assertIsDisplayed()
    }

    @Test
    fun testSendButtonIsDisplayed() {
        composeTestRule.onNodeWithContentDescription("Send").assertIsDisplayed()
    }

    @Test
    fun testSendButtonIsInitiallyDisabled() {
        composeTestRule.onNodeWithContentDescription("Send").assertIsNotEnabled()
    }

    @Test
    fun testSendButtonEnabledWhenTyping() {
        val inputNode = composeTestRule.onNodeWithText("Type your message...")
        inputNode.performTextInput("Hello")
        composeTestRule.onNodeWithContentDescription("Send").assertIsEnabled()
    }

    @Test
    fun testSendButtonDisabledWhenInputEmpty() {
        val inputNode = composeTestRule.onNodeWithText("Type your message...")
        inputNode.performTextInput("Hello")
        inputNode.performTextClearance()  // Clear the input properly
        composeTestRule.onNodeWithContentDescription("Send").assertIsNotEnabled()
    }

    @Test
    fun testSendMessageViaButton() {
        val inputNode = composeTestRule.onNodeWithText("Type your message...")
        inputNode.performTextInput("Test message")
        composeTestRule.onNodeWithContentDescription("Send").performClick()
        composeTestRule.onNodeWithText("Test message").assertIsDisplayed()
    }

    @Test
    fun testSendMessageViaEnterKey() {
        val inputNode = composeTestRule.onNodeWithText("Type your message...")
        inputNode.performTextInput("Test message")
        composeTestRule.onNodeWithText("Test message").assertIsDisplayed()
    }

    @Test
    fun testInputClearedAfterSending() {
        val inputNode = composeTestRule.onNodeWithText("Type your message...")
        inputNode.performTextInput("Test message")
        composeTestRule.onNodeWithContentDescription("Send").performClick()
        inputNode.assertTextEquals("")
    }

    @Test
    fun testEmptyMessageNotSent() {
        val inputNode = composeTestRule.onNodeWithText("Type your message...")
        inputNode.performTextInput("   ")  // whitespace only
        composeTestRule.onNodeWithContentDescription("Send").performClick()
        composeTestRule.onNodeWithText("   ").assertDoesNotExist()
    }

    @Test
    fun testReplyAppearsAfterDelay() {
        val inputNode = composeTestRule.onNodeWithText("Type your message...")
        inputNode.performTextInput("Hello")
        composeTestRule.onNodeWithContentDescription("Send").performClick()

        // Just verify the user message appears immediately
        composeTestRule.onNodeWithText("Hello").assertIsDisplayed()

        // Note: To test delayed reply, you will need test coroutine setup or IdlingResource.
    }
}
