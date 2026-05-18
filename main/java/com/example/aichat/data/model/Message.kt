package com.example.aichat.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

data class Message(
    val id: Int = 0,
    val chatId: Int = 0,
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val imageUrl: String? = null,
    val rating: Int = 0, // 0 to 5 stars
    val isFavorite: Boolean = false
)
