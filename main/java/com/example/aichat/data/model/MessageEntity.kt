package com.example.aichat.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val chatId: Int = 0,
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val imageUrl: String? = null,
    val rating: Int = 0,
    val isFavorite: Boolean = false
)

// Extension functions to convert between MessageEntity and Message
fun MessageEntity.toMessage() = Message(
    id = id,
    text = text, 
    isUser = isUser, 
    timestamp = timestamp, 
    imageUrl = imageUrl,
    rating = rating,
    isFavorite = isFavorite,
    chatId = chatId
)

fun Message.toEntity() = MessageEntity(
    id = id,
    text = text, 
    isUser = isUser, 
    timestamp = timestamp, 
    imageUrl = imageUrl,
    rating = rating,
    isFavorite = isFavorite,
    chatId = chatId
)
