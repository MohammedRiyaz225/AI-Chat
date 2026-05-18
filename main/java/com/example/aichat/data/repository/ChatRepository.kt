package com.example.aichat.data.repository

import com.example.aichat.BuildConfig
import com.example.aichat.data.model.ApiMessage
import com.example.aichat.data.model.ChatRequest
import com.example.aichat.data.model.ContentItem
import com.example.aichat.data.model.ImageUrl
import com.example.aichat.data.model.ChatSession
import com.example.aichat.data.model.Message
import com.example.aichat.data.model.toEntity
import com.example.aichat.data.model.toMessage
import com.example.aichat.network.RetrofitClient
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import okhttp3.ResponseBody
import java.io.BufferedReader

class ChatRepository(private val chatDao: ChatDao) {

    // API key read from BuildConfig
    private val apiKey = BuildConfig.GROQ_API_KEY
    private val apiService = RetrofitClient.apiService

    // --- Chat Session Logic ---

    val allChatSessions: Flow<List<ChatSession>> = chatDao.getAllChatSessions()

    suspend fun createNewChat(title: String): Int {
        val session = ChatSession(title = title)
        return chatDao.insertChatSession(session).toInt()
    }

    suspend fun deleteChatSession(sessionId: Int) {
        chatDao.deleteMessagesForSession(sessionId)
        chatDao.deleteChatSession(sessionId)
    }

    suspend fun updateSessionTitle(sessionId: Int, title: String) {
        chatDao.updateChatSessionTitle(sessionId, title)
    }

    // --- Message Logic ---

    fun getAllMessages(chatId: Int): Flow<List<Message>> = chatDao.getAllMessages(chatId).map { entities ->
        entities.map { it.toMessage() }
    }

    suspend fun sendUserMessage(chatId: Int, text: String, imageUrl: String? = null) {
        val userMessage = Message(chatId = chatId, text = text, isUser = true, imageUrl = imageUrl)
        chatDao.insertMessage(userMessage.toEntity())
    }

    suspend fun sendAiMessage(chatId: Int, text: String) {
        val aiMessage = Message(chatId = chatId, text = text, isUser = false)
        chatDao.insertMessage(aiMessage.toEntity())
    }

    suspend fun deleteMessage(message: Message) {
        chatDao.deleteMessage(message.toEntity())
    }

    /**
     * Streams the AI response chunk by chunk and saves it to the specific chatId.
     */
    fun getAiResponseStream(
        chatId: Int,
        history: List<Message>,
        modelName: String,
        personality: String,
        currentImageBase64: String? = null
    ): Flow<String> = flow {
        if (apiKey.isBlank()) {
            val errMsg = "Please add your Groq API key in local.properties."
            emit(errMsg)
            chatDao.insertMessage(Message(chatId = chatId, text = errMsg, isUser = false).toEntity())
            return@flow
        }

        val hasImage = history.any { it.imageUrl != null } || currentImageBase64 != null
        val actualModel = if (hasImage) {
            "llama-3.2-11b-vision-preview"
        } else {
            when (modelName) {
                "llama-3.3-70b" -> "llama-3.3-70b-versatile"
                "mixtral-8x7b" -> "mixtral-8x7b-32768"
                "gemma2-9b" -> "gemma2-9b-it"
                else -> modelName
            }
        }

        val apiMessages = buildList {
            add(getSystemPrompt(personality))
            val historyToUse = history.takeLast(10)
            historyToUse.forEachIndexed { index, msg ->
                val isLastMessage = index == historyToUse.lastIndex
                val content: Any = if (msg.isUser && isLastMessage && currentImageBase64 != null) {
                    listOf(
                        ContentItem(type = "text", text = msg.text),
                        ContentItem(
                            type = "image_url",
                            image_url = ImageUrl(url = currentImageBase64)
                        )
                    )
                } else {
                    msg.text
                }

                add(ApiMessage(
                    role = if (msg.isUser) "user" else "assistant",
                    content = content
                ))
            }
        }

        val request = ChatRequest(model = actualModel, messages = apiMessages, stream = true)
        val response = apiService.sendMessageStream("Bearer $apiKey", request)

        if (!response.isSuccessful) {
            val errorBody = response.errorBody()?.string() ?: "Unknown error"
            val errMsg = "❌ API Error (${response.code()}): $errorBody"
            emit(errMsg)
            chatDao.insertMessage(Message(chatId = chatId, text = errMsg, isUser = false).toEntity())
            return@flow
        }

        val responseBody = response.body()
        if (responseBody == null) {
            val errMsg = "❌ Empty response from server."
            emit(errMsg)
            chatDao.insertMessage(Message(chatId = chatId, text = errMsg, isUser = false).toEntity())
            return@flow
        }

        responseBody.byteStream().bufferedReader().use { reader ->
            var fullResponse = ""
            while (true) {
                val line = reader.readLine() ?: break
                if (line.startsWith("data: ")) {
                    val data = line.substring(6)
                    if (data == "[DONE]") break

                    try {
                        val chunk = Gson().fromJson(data, StreamResponse::class.java)
                        val content = chunk.choices?.firstOrNull()?.delta?.content ?: ""
                        if (content.isNotEmpty()) {
                            fullResponse += content
                            emit(fullResponse)
                        }
                    } catch (e: Exception) { }
                }
            }
            if (fullResponse.isNotEmpty()) {
                chatDao.insertMessage(Message(chatId = chatId, text = fullResponse, isUser = false).toEntity())
            }
        }
    }

    private fun getSystemPrompt(personality: String): ApiMessage {
        val markdownInstruction = " Always use markdown for formatting. For any code snippets, use triple backticks (```) followed by the language name."
        val content = when (personality) {
            "Professional Assistant" -> "You are a professional AI assistant.$markdownInstruction"
            "Code Expert" -> "You are an expert software engineer. Provide high-quality code examples with explanations.$markdownInstruction"
            "Creative Writer" -> "You are a creative storyteller."
            else -> "You are a helpful AI assistant.$markdownInstruction"
        }
        return ApiMessage(role = "system", content = content)
    }

    suspend fun clearHistory() {
        chatDao.clearAllMessages()
    }

    suspend fun updateRating(timestamp: Long, rating: Int) {
        chatDao.updateRating(timestamp, rating)
    }

    suspend fun updateFavorite(timestamp: Long, isFavorite: Boolean) {
        chatDao.updateFavorite(timestamp, isFavorite)
    }
}

// Helper models for streaming
data class StreamResponse(val choices: List<StreamChoice>?)
data class StreamChoice(val delta: StreamDelta?)
data class StreamDelta(val content: String?)
