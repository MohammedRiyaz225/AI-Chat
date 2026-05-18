package com.example.aichat.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.aichat.viewmodel.ChatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: ChatViewModel) {
    val selectedModel by viewModel.selectedModel.collectAsState()
    val selectedPersonality by viewModel.selectedPersonality.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val userEmail by viewModel.userEmail.collectAsState()

    var showPersonalityDialog by remember { mutableStateOf(false) }
    val personalities = listOf("Professional Assistant", "Code Expert", "Creative Writer", "Helpful AI")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F1A))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        if (userName.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.AccountCircle,
                    contentDescription = null,
                    tint = Color(0xFF6C63FF),
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(userName, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(userEmail, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                }
            }
            HorizontalDivider(color = Color(0xFF2A2A3E), modifier = Modifier.padding(vertical = 8.dp))
        }

        Text("General Settings", style = MaterialTheme.typography.titleLarge, color = Color.White)
        Spacer(Modifier.height(16.dp))

        SettingsItem(
            title = "App Theme",
            subtitle = "Switch between Dark and Cyberpunk mode",
            icon = Icons.Default.Palette,
            trailing = { Switch(checked = true, onCheckedChange = {}) }
        )

        HorizontalDivider(color = Color(0xFF2A2A3E), modifier = Modifier.padding(vertical = 8.dp))

        Text("AI Configuration", style = MaterialTheme.typography.titleLarge, color = Color.White)
        Spacer(Modifier.height(16.dp))

        SettingsItem(
            title = "Default Model",
            subtitle = selectedModel,
            icon = Icons.Default.SmartToy,
            onClick = { /* Open selection - could also be a dialog */ }
        )

        SettingsItem(
            title = "AI Personality",
            subtitle = selectedPersonality,
            icon = Icons.Default.Person,
            onClick = { showPersonalityDialog = true }
        )

        HorizontalDivider(color = Color(0xFF2A2A3E), modifier = Modifier.padding(vertical = 8.dp))

        Text("Data & Privacy", style = MaterialTheme.typography.titleLarge, color = Color.White)
        Spacer(Modifier.height(16.dp))

        SettingsItem(
            title = "Export Data",
            subtitle = "Export all chats as PDF or JSON",
            icon = Icons.Default.Download,
            onClick = { /* Trigger export */ }
        )

        SettingsItem(
            title = "Clear History",
            subtitle = "Permanently delete all conversations",
            icon = Icons.Default.Delete,
            onClick = { viewModel.clearHistory() },
            titleColor = Color.Red
        )

        SettingsItem(
            title = "Sign Out",
            subtitle = "Log out from your account",
            icon = Icons.Default.ExitToApp,
            onClick = { viewModel.logoutUser() },
            titleColor = Color.Red
        )

        Spacer(Modifier.height(32.dp))
        Text(
            "AIChat v1.0.0\nPowered by Groq & Llama 3",
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }

    if (showPersonalityDialog) {
        AlertDialog(
            onDismissRequest = { showPersonalityDialog = false },
            title = { Text("Choose AI Personality", color = Color.White) },
            containerColor = Color(0xFF1A1A2E),
            text = {
                Column {
                    personalities.forEach { personality ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.updatePersonality(personality)
                                    showPersonalityDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedPersonality == personality,
                                onClick = null,
                                colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF6C63FF))
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(personality, color = Color.White)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPersonalityDialog = false }) {
                    Text("Close", color = Color(0xFF6C63FF))
                }
            }
        )
    }
}

@Composable
fun SettingsItem(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    titleColor: Color = Color.White
) {
    Surface(
        onClick = { onClick?.invoke() },
        color = Color.Transparent,
        enabled = onClick != null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = Color(0xFF6C63FF), modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = titleColor, style = MaterialTheme.typography.bodyLarge)
                Text(subtitle, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
            }
            trailing?.invoke() ?: if (onClick != null) Icon(Icons.Default.ChevronRight, null, tint = Color.Gray) else Unit
        }
    }
}
