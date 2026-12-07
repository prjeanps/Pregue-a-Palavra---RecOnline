package com.example.model

import java.util.UUID

enum class ChatSender {
    USER,
    AI
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: ChatSender,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isStreaming: Boolean = false,
    val suggestedFollowUps: List<String> = emptyList(),
    val categoryBadge: String? = null
)

data class AiTopicCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val iconType: String,
    val prompts: List<String>
)
