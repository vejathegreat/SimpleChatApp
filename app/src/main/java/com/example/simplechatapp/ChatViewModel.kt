package com.example.simplechatapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {

    private val repository = MessageRepository()
    
    val messages: StateFlow<List<Message>> = repository.messages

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
                e.printStackTrace()
            }
        }
    }

    private fun updateSendButtonState() {
        _isSendButtonEnabled.value = _inputText.value.trim().isNotEmpty()
    }
    
    fun clearMessages() {
        repository.clearMessages()
    }
}