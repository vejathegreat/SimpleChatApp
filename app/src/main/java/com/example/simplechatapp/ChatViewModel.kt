package com.example.simplechatapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

class ChatViewModel : ViewModel() {

    private val repository = MessageRepository()
    
    val messages: StateFlow<List<Message>> = repository.messages
    
    // Synchronous getter for testing
    val currentMessages: List<Message> get() = repository.currentMessages

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    private val _isSendButtonEnabled = MutableStateFlow(false)
    val isSendButtonEnabled: StateFlow<Boolean> = _isSendButtonEnabled.asStateFlow()

    private val _isSimulatingReply = MutableStateFlow(false)
    val isSimulatingReply: StateFlow<Boolean> = _isSimulatingReply.asStateFlow()

    init {
        updateSendButtonState()
    }

    fun updateInputText(text: String) {
        _inputText.value = text
        updateSendButtonState()
    }

    fun sendMessage() {
        val text = _inputText.value.trim()
        if (text.isEmpty()) return

        viewModelScope.launch {
            try {
                repository.addUserMessage(text)

                _inputText.value = ""
                updateSendButtonState()

                _isSimulatingReply.value = true
                repository.simulateReply(text)
                _isSimulatingReply.value = false
                
            } catch (e: Exception) {
                Timber.e(e, "Failed to send message: %s", e.message)
                // Could add user-facing error handling here
            }
        }
    }

    private fun updateSendButtonState() {
        _isSendButtonEnabled.value = _inputText.value.trim().isNotEmpty()
    }
    
    fun clearMessages() {
        try {
            repository.clearMessages()
        } catch (e: Exception) {
            Timber.e(e, "Failed to clear messages: %s", e.message)
        }
    }
}
