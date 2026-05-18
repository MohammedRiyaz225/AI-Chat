package com.example.aichat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.aichat.data.repository.ChatRepository
import com.example.aichat.ui.ChatScreen
import com.example.aichat.ui.theme.AIChatTheme
import com.example.aichat.ui.navigation.NavGraph
import com.example.aichat.viewmodel.ChatViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: ChatViewModel by viewModels {
        val db = (application as AIChatApplication).database
        val settingsRepo = com.example.aichat.data.repository.SettingsRepository(application)
        ChatViewModel.Factory(application, ChatRepository(db.chatDao()), settingsRepo)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Request notification permission for Android 13+
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
        }

        enableEdgeToEdge()
        setContent {
            AIChatTheme {
                NavGraph(viewModel = viewModel)
            }
        }
    }
}
