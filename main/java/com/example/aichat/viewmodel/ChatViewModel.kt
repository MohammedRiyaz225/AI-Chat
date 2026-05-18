package com.example.aichat.viewmodel

import android.app.Application
import android.net.Uri
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.aichat.data.model.Message
import com.example.aichat.data.model.ChatSession
import com.example.aichat.data.repository.ChatRepository
import android.content.Intent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.flatMapLatest
import java.io.InputStream

class ChatViewModel(
    application: Application,
    private val repository: ChatRepository,
    private val settingsRepository: com.example.aichat.data.repository.SettingsRepository
) : AndroidViewModel(application) {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _streamingMessage = MutableStateFlow<String?>(null)
    val streamingMessage: StateFlow<String?> = _streamingMessage.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // --- Multi-Chat Session State ---
    private val _currentChatId = MutableStateFlow<Int?>(null)
    val currentChatId: StateFlow<Int?> = _currentChatId.asStateFlow()

    val allSessions = repository.allChatSessions.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    // Configuration States
    val selectedModel = settingsRepository.selectedModel.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), "llama-3.3-70b-versatile"
    )

    val selectedPersonality = settingsRepository.selectedPersonality.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), "Professional Assistant"
    )

    val selectedCodeTheme = settingsRepository.selectedCodeTheme.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), "Cyberpunk"
    )

    val isLoggedIn = settingsRepository.isLoggedIn.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), false
    )

    val userName = settingsRepository.userName.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), ""
    )

    val userEmail = settingsRepository.userEmail.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), ""
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    private val _selectedImageUri = MutableStateFlow<Uri?>(null)
    val selectedImageUri: StateFlow<Uri?> = _selectedImageUri.asStateFlow()

    private var streamingJob: Job? = null
    private var selectedImageBase64: String? = null

    // Reactive messages flow: switches whenever currentChatId or searchQuery changes
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val messages: StateFlow<List<Message>> = _currentChatId.flatMapLatest { id ->
        if (id == null) kotlinx.coroutines.flow.flowOf(emptyList())
        else repository.getAllMessages(id)
    }.combine(_searchQuery) { allMsgs: List<Message>, query: String ->
        if (query.isBlank()) allMsgs
        else allMsgs.filter { it.text.contains(query, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    private var lastInputText: String? = null

    init {
        // Automatically select the last session or create one
        viewModelScope.launch {
            val sessions = repository.allChatSessions.first()
            if (sessions.isNotEmpty()) {
                _currentChatId.value = sessions.first().id
            } else {
                createNewChat("New Chat")
            }
        }
    }

    fun createNewChat(title: String = "New Chat") {
        viewModelScope.launch {
            val newId = repository.createNewChat(title)
            _currentChatId.value = newId
        }
    }

    fun switchChat(chatId: Int) {
        _currentChatId.value = chatId
    }

    fun deleteChat(chatId: Int) {
        viewModelScope.launch {
            repository.deleteChatSession(chatId)
            // If we deleted the current chat, switch to another or create new
            if (_currentChatId.value == chatId) {
                val remaining = allSessions.value.filter { it.id != chatId }
                if (remaining.isNotEmpty()) {
                    _currentChatId.value = remaining.first().id
                } else {
                    createNewChat()
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateInputText(text: String) {
        _inputText.value = text
    }

    fun onImageSelected(uri: Uri?) {
        _selectedImageUri.value = uri
        if (uri != null) {
            viewModelScope.launch {
                selectedImageBase64 = convertUriToBase64(uri)
            }
        } else {
            selectedImageBase64 = null
        }
    }

    private suspend fun convertUriToBase64(uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val context = getApplication<Application>()
            val options = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { 
                android.graphics.BitmapFactory.decodeStream(it, null, options)
            }
            val maxDimension = 1024
            var sampleSize = 1
            if (options.outHeight > maxDimension || options.outWidth > maxDimension) {
                val halfHeight = options.outHeight / 2
                val halfWidth = options.outWidth / 2
                while (halfHeight / sampleSize >= maxDimension && halfWidth / sampleSize >= maxDimension) {
                    sampleSize *= 2
                }
            }
            val decodeOptions = android.graphics.BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = context.contentResolver.openInputStream(uri)?.use {
                android.graphics.BitmapFactory.decodeStream(it, null, decodeOptions)
            } ?: return@withContext null
            val outputStream = java.io.ByteArrayOutputStream()
            bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 80, outputStream)
            val base64 = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
            "data:image/jpeg;base64,$base64"
        } catch (e: Exception) { null }
    }

    fun sendMessage(text: String) {
        val chatId = _currentChatId.value ?: return
        if (text.isBlank() && selectedImageBase64 == null) return
        if (_isLoading.value) return
        
        lastInputText = text
        val imageToSend = selectedImageBase64
        val imageUriToStore = _selectedImageUri.value?.toString()
        
        _error.value = null
        _selectedImageUri.value = null
        selectedImageBase64 = null

        streamingJob = viewModelScope.launch {
            // If this is the first message in this session, update its title
            if (messages.value.isEmpty()) {
                val newTitle = if (text.isNotBlank()) {
                    if (text.length > 25) text.take(22) + "..." else text
                } else "Image Chat"
                repository.updateSessionTitle(chatId, newTitle)
            }

            repository.sendUserMessage(chatId, text, imageUriToStore)
            val currentMsgs = messages.value
            _isLoading.value = true
            try {
                repository.getAiResponseStream(
                    chatId = chatId,
                    history = currentMsgs,
                    modelName = selectedModel.value,
                    personality = selectedPersonality.value,
                    currentImageBase64 = imageToSend
                ).collect { chunk ->
                    _streamingMessage.value = chunk
                }
            } catch (e: Exception) {
                val errMsg = "❌ Failed: ${e.localizedMessage ?: e.message ?: "Unknown network error"}"
                _error.value = errMsg
                repository.sendAiMessage(chatId, errMsg)
            } finally {
                _isLoading.value = false
                _streamingMessage.value = null
                streamingJob = null
            }
        }
    }

    fun stopStreaming() {
        streamingJob?.cancel()
        streamingJob = null
        _isLoading.value = false
        _streamingMessage.value = null
    }

    fun updateModel(model: String) {
        viewModelScope.launch { settingsRepository.saveModel(model) }
    }

    fun updateCodeTheme(theme: String) {
        viewModelScope.launch { settingsRepository.saveCodeTheme(theme) }
    }

    fun updatePersonality(personality: String) {
        viewModelScope.launch { settingsRepository.savePersonality(personality) }
    }

    fun loginUser(name: String, email: String) {
        viewModelScope.launch {
            settingsRepository.saveLoginState(true, name, email)
        }
    }

    fun logoutUser() {
        viewModelScope.launch {
            settingsRepository.logout()
        }
    }

    fun retryLastMessage() {
        lastInputText?.let { sendMessage(it) }
    }

    fun regenerateLastResponse() {
        if (_isLoading.value) return
        viewModelScope.launch {
            val currentMsgs = messages.value
            val lastUserMsg = currentMsgs.lastOrNull { it.isUser }
            if (lastUserMsg != null) {
                val lastMsg = currentMsgs.lastOrNull()
                if (lastMsg != null && !lastMsg.isUser) {
                    repository.deleteMessage(lastMsg)
                }
                sendMessage(lastUserMsg.text)
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun updateRating(timestamp: Long, rating: Int) {
        viewModelScope.launch {
            repository.updateRating(timestamp, rating)
        }
    }

    fun updateFavorite(timestamp: Long, isFavorite: Boolean) {
        viewModelScope.launch {
            repository.updateFavorite(timestamp, isFavorite)
        }
    }

    fun scheduleReminder(title: String, timeInMillis: Long) {
        val intent = Intent(getApplication(), com.example.aichat.receiver.DailyTipReceiver::class.java)
        val pendingIntent = android.app.PendingIntent.getBroadcast(
            getApplication(),
            0,
            intent,
            android.app.PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager = getApplication<android.app.Application>().getSystemService(android.content.Context.ALARM_SERVICE) as android.app.AlarmManager
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExact(android.app.AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
            } else {
                alarmManager.set(android.app.AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
            }
        } else {
            alarmManager.setExact(android.app.AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
        }
    }

    /** Factory to inject [ChatRepository] into the ViewModel */
    class Factory(
        private val application: Application,
        private val repository: ChatRepository,
        private val settingsRepository: com.example.aichat.data.repository.SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
                return ChatViewModel(application, repository, settingsRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
