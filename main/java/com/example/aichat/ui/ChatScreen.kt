package com.example.aichat.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.aichat.data.model.Message
import com.example.aichat.ui.components.*
import com.example.aichat.viewmodel.ChatViewModel
import kotlinx.coroutines.launch
import java.util.*

@Composable
fun ChatScreen(
    viewModel: ChatViewModel
) {
    val filteredMessages by viewModel.messages.collectAsState(initial = emptyList())
    val isLoading by viewModel.isLoading.collectAsState()
    val streamingMessage by viewModel.streamingMessage.collectAsState()
    val selectedImageUri by viewModel.selectedImageUri.collectAsState()
    
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val inputText by viewModel.inputText.collectAsState()

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        viewModel.onImageSelected(uri)
    }

    // Auto-scroll logic
    LaunchedEffect(filteredMessages.size, streamingMessage) {
        if (filteredMessages.isNotEmpty()) {
            listState.animateScrollToItem(filteredMessages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F1A))
    ) {
        // Message List
        Box(modifier = Modifier.weight(1f)) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(filteredMessages) { _, message ->
                    ChatBubbleWrapper(
                        message = message,
                        onRatingChange = { rating -> viewModel.updateRating(message.timestamp, rating) },
                        onFavoriteToggle = { fav -> viewModel.updateFavorite(message.timestamp, fav) }
                    )
                }

                if (streamingMessage != null) {
                    item {
                        AiBubble(text = streamingMessage!!, isLoading = false)
                    }
                } else if (isLoading) {
                    item {
                        TypingIndicator()
                    }
                }
            }
        }

        // Input Area
        Surface(
            color = Color(0xFF1A1A2E).copy(alpha = 0.9f),
            modifier = Modifier.blur(0.5.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (selectedImageUri != null) {
                    Box(modifier = Modifier.padding(bottom = 8.dp).size(80.dp).clip(RoundedCornerShape(8.dp))) {
                        AsyncImage(model = selectedImageUri, contentDescription = null, modifier = Modifier.fillMaxSize())
                        IconButton(onClick = { viewModel.onImageSelected(null) }, modifier = Modifier.align(Alignment.TopEnd).size(20.dp).background(Color.Black.copy(alpha = 0.6f), CircleShape)) {
                            Icon(Icons.Default.Close, null, tint = Color.White, modifier = Modifier.size(12.dp))
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    ModelSelector(
                        selectedModel = viewModel.selectedModel.collectAsState().value,
                        onModelSelected = { viewModel.updateModel(it) }
                    )
                    
                    Spacer(Modifier.width(8.dp))

                    IconButton(
                        onClick = { imagePickerLauncher.launch("image/*") },
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                color = Color(0xFF16162A).copy(alpha = 0.8f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = Color(0xFF2A2A3E),
                                shape = RoundedCornerShape(12.dp)
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = "Attach Image",
                            tint = Color(0xFF00FFCC),
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(Modifier.width(8.dp))
                    
                    GlassmorphicTextField(
                        value = inputText,
                        onValueChange = { viewModel.updateInputText(it) },
                        modifier = Modifier.weight(1f),
                        placeholder = if (selectedImageUri != null) "Ask about this image..." else "Ask anything..."
                    )

                    Spacer(Modifier.width(8.dp))

                    NeonSendButton(
                        onClick = {
                            viewModel.sendMessage(inputText)
                            viewModel.updateInputText("")
                        },
                        enabled = inputText.isNotBlank() || selectedImageUri != null
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModelSelector(
    selectedModel: String,
    onModelSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val models = listOf("llama-3.3-70b", "mixtral-8x7b", "gemma2-9b")

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.width(130.dp)
    ) {
        OutlinedTextField(
            value = selectedModel.substringBefore("-"),
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFF6C63FF),
                unfocusedBorderColor = Color(0xFF2A2A3E)
            ),
            modifier = Modifier.menuAnchor(),
            textStyle = MaterialTheme.typography.labelSmall
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color(0xFF1A1A2E))
        ) {
            models.forEach { model ->
                DropdownMenuItem(
                    text = { Text(model, color = Color.White) },
                    onClick = {
                        onModelSelected(model)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun ChatBubbleWrapper(
    message: Message,
    onRatingChange: (Int) -> Unit,
    onFavoriteToggle: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start
    ) {
        if (message.isUser) {
            UserBubble(message.text, message.imageUrl)
        } else {
            AiBubble(
                text = message.text,
                isLoading = false,
                rating = message.rating,
                isFavorite = message.isFavorite,
                onRatingChange = onRatingChange,
                onFavoriteToggle = onFavoriteToggle
            )
        }
    }
}

@Composable
fun UserBubble(text: String, imageUrl: String? = null) {
    Column(
        horizontalAlignment = Alignment.End,
        modifier = Modifier.widthIn(max = 280.dp)
    ) {
        if (!imageUrl.isNullOrEmpty()) {
            Box(
                modifier = Modifier
                    .padding(bottom = 6.dp)
                    .size(180.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF16162A))
                    .border(1.dp, Color(0xFF2A2A3E), RoundedCornerShape(16.dp))
            ) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = "Uploaded image",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }
        if (text.isNotBlank()) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF6C63FF), Color(0xFF48B1E5))))
                    .padding(12.dp)
            ) {
                MarkdownText(text = text, color = Color.White)
            }
        }
    }
}

@Composable
fun AiBubble(
    text: String,
    isLoading: Boolean,
    rating: Int = 0,
    isFavorite: Boolean = false,
    onRatingChange: (Int) -> Unit = {},
    onFavoriteToggle: (Boolean) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp))
            .background(Color(0xFF1E1E2E))
            .padding(12.dp)
    ) {
        MarkdownText(text = text, color = Color(0xFFE0E0E0))
        
        if (!isLoading) {
            Row(
                modifier = Modifier.padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CustomRatingBar(rating = rating, onRatingChange = onRatingChange)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { onFavoriteToggle(!isFavorite) }, modifier = Modifier.size(24.dp)) {
                    Icon(
                        if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        null,
                        tint = if (isFavorite) Color.Red else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}