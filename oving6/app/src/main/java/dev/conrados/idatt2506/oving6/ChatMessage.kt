package dev.conrados.idatt2506.oving6

data class ChatMessage(
    val text: String,
    val isSent: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

