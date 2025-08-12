package com.example.simplechatapp

import java.util.Date

data class Message(
    val id: String,
    val text: String,
    val isUser: Boolean,
    val timestamp: Date
)
