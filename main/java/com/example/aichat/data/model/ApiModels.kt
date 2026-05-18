package com.example.aichat.data.model

data class ChatRequest(
    val model: String = "llama-3.3-70b-versatile",
    val messages: List<ApiMessage>,
    val max_tokens: Int = 1024,
    val temperature: Double = 0.7,
    val stream: Boolean = false
)

data class ApiMessage(
    val role: String,
    val content: Any // Can be String or List<ContentItem>
)

data class ContentItem(
    val type: String,
    val text: String? = null,
    val image_url: ImageUrl? = null
)

data class ImageUrl(
    val url: String
)

data class ChatResponse(
    val id: String?,
    val choices: List<Choice>?
)

data class Choice(
    val message: ApiMessage?
)

