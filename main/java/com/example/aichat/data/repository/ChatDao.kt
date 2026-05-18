package com.example.aichat.data.repository

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.aichat.data.model.ChatSession
import com.example.aichat.data.model.MessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {

    // --- Chat Session Management ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatSession(session: ChatSession): Long

    @Query("SELECT * FROM chat_sessions ORDER BY startTime DESC")
    fun getAllChatSessions(): Flow<List<ChatSession>>

    @Query("DELETE FROM chat_sessions WHERE id = :sessionId")
    suspend fun deleteChatSession(sessionId: Int)

    @Query("DELETE FROM messages WHERE chatId = :sessionId")
    suspend fun deleteMessagesForSession(sessionId: Int)

    @Query("UPDATE chat_sessions SET title = :title WHERE id = :sessionId")
    suspend fun updateChatSessionTitle(sessionId: Int, title: String)

    // --- Message Management ---
    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY timestamp ASC")
    fun getAllMessages(chatId: Int): Flow<List<MessageEntity>>

    // Save a single message
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    // Clear all chat history
    @Query("DELETE FROM messages")
    suspend fun clearAllMessages()

    @androidx.room.Delete
    suspend fun deleteMessage(message: MessageEntity)

    @Query("UPDATE messages SET rating = :rating WHERE id = (SELECT id FROM messages WHERE timestamp = :timestamp LIMIT 1)")
    suspend fun updateRating(timestamp: Long, rating: Int)

    @Query("UPDATE messages SET isFavorite = :isFavorite WHERE id = (SELECT id FROM messages WHERE timestamp = :timestamp LIMIT 1)")
    suspend fun updateFavorite(timestamp: Long, isFavorite: Boolean)
}
