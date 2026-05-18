package com.example.aichat.network

import com.example.aichat.data.model.ChatRequest
import com.example.aichat.data.model.ChatResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface ApiService {
    @POST("v1/chat/completions")
    suspend fun sendMessage(
        @Header("Authorization") authHeader: String,
        @Body request: ChatRequest
    ): ChatResponse

    @POST("v1/chat/completions")
    @retrofit2.http.Streaming
    suspend fun sendMessageStream(
        @Header("Authorization") authHeader: String,
        @Body request: ChatRequest
    ): retrofit2.Response<okhttp3.ResponseBody>
}
