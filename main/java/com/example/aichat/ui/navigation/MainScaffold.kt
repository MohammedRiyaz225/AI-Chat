package com.example.aichat.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import java.util.Calendar
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.ui.unit.dp
import com.example.aichat.ui.ChatScreen
import com.example.aichat.ui.components.PromptGrid
import com.example.aichat.ui.screens.SettingsScreen
import com.example.aichat.viewmodel.ChatViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(viewModel: ChatViewModel) {
    val context = LocalContext.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { 4 })
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val tabs = listOf("Chats", "Models", "Prompts", "Favorites")
    val tabIcons = listOf(Icons.Default.Chat, Icons.Default.SmartToy, Icons.Default.Notes, Icons.Default.Favorite)

    val sessions by viewModel.allSessions.collectAsState()
    val currentChatId by viewModel.currentChatId.collectAsState()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Color(0xFF1A1A2E),
                drawerContentColor = Color.White
            ) {
                Spacer(Modifier.height(12.dp))
                Text(
                    "AIChat History",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                HorizontalDivider(color = Color(0xFF2A2A3E))
                
                // New Chat Button
                NavigationDrawerItem(
                    label = { Text("Start New Chat", color = Color(0xFF6C63FF), fontWeight = FontWeight.Bold) },
                    selected = false,
                    onClick = { 
                        viewModel.createNewChat()
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Add, null, tint = Color(0xFF6C63FF)) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                HorizontalDivider(color = Color(0xFF2A2A3E), modifier = Modifier.padding(vertical = 8.dp))

                // List of Sessions
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(sessions) { session ->
                        NavigationDrawerItem(
                            label = { Text(session.title) },
                            selected = session.id == currentChatId,
                            onClick = { 
                                viewModel.switchChat(session.id)
                                scope.launch { drawerState.close() }
                            },
                            icon = { Icon(Icons.Default.ChatBubbleOutline, null) },
                            badge = {
                                IconButton(onClick = { viewModel.deleteChat(session.id) }) {
                                    Icon(Icons.Default.Delete, null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                                }
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                }

                HorizontalDivider(color = Color(0xFF2A2A3E))
                NavigationDrawerItem(
                    label = { Text("Settings") },
                    selected = false,
                    onClick = { /* Navigate to Settings or switch Tab */ },
                    icon = { Icon(Icons.Default.Settings, null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                Spacer(Modifier.height(12.dp))
            }
        }
    ) {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                Column {
                    TopAppBar(
                        title = { Text("AIChat", color = Color.White) },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, "Menu", tint = Color.White)
                            }
                        },
                        actions = {
                            IconButton(onClick = { 
                                val calendar = Calendar.getInstance()
                                android.app.DatePickerDialog(
                                    context,
                                    { _, year, month, day ->
                                        android.app.TimePickerDialog(
                                            context,
                                            { _, hour, minute ->
                                                val reminderTime = Calendar.getInstance().apply {
                                                    set(year, month, day, hour, minute)
                                                }.timeInMillis
                                                viewModel.scheduleReminder("AI Chat Reminder", reminderTime)
                                                Toast.makeText(context, "Reminder Set!", Toast.LENGTH_SHORT).show()
                                            },
                                            calendar.get(Calendar.HOUR_OF_DAY),
                                            calendar.get(Calendar.MINUTE),
                                            false
                                        ).show()
                                    },
                                    calendar.get(Calendar.YEAR),
                                    calendar.get(Calendar.MONTH),
                                    calendar.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            }) {
                                Icon(Icons.Default.CalendarMonth, null, tint = Color.White)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color(0xFF0F0F1A),
                            scrolledContainerColor = Color(0xFF1A1A3A)
                        ),
                        scrollBehavior = scrollBehavior
                    )
                    TabRow(
                        selectedTabIndex = pagerState.currentPage,
                        containerColor = Color(0xFF0F0F1A),
                        contentColor = Color(0xFF6C63FF),
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[pagerState.currentPage]),
                                color = Color(0xFF6C63FF)
                            )
                        }
                    ) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = pagerState.currentPage == index,
                                onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                                text = { Text(title) },
                                icon = { Icon(tabIcons[index], contentDescription = null) }
                            )
                        }
                    }
                }
            }
        ) { padding ->
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.padding(padding).fillMaxSize(),
                userScrollEnabled = true
            ) { page ->
                when (page) {
                    0 -> ChatScreen(viewModel = viewModel)
                    1 -> ModelsScreen(viewModel = viewModel)
                    2 -> PromptGrid(onPromptSelected = { prompt ->
                        viewModel.updateInputText(prompt)
                        scope.launch {
                            pagerState.animateScrollToPage(0)
                        }
                    })
                    3 -> FavoritesScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun MainHome(viewModel: ChatViewModel) {
    MainScaffold(viewModel = viewModel)
}

@Composable
fun ModelsScreen(viewModel: ChatViewModel) {
    val selectedModel by viewModel.selectedModel.collectAsState()
    val models = listOf(
        "llama-3.3-70b-versatile" to "High-performance versatile model",
        "mixtral-8x7b-32768" to "Efficient and intelligent MoE model",
        "llama-3.1-8b-instant" to "Fast, low-latency text model",
        "gemma2-9b-it" to "Google's lightweight instruction-tuned model"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFF0F0F1A)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Select AI Model", style = MaterialTheme.typography.titleLarge, color = Color.White)
            Spacer(Modifier.height(8.dp))
        }
        items(models) { (id, desc) ->
            Card(
                onClick = { viewModel.updateModel(id) },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedModel == id) Color(0xFF1E1E2E) else Color(0xFF16162A)
                ),
                border = if (selectedModel == id) BorderStroke(1.dp, Color(0xFF6C63FF)) else null
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.SmartToy,
                        null,
                        tint = if (selectedModel == id) Color(0xFF6C63FF) else Color.Gray
                    )
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(id, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(desc, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun FavoritesScreen(viewModel: ChatViewModel) {
    val messages by viewModel.messages.collectAsState(initial = emptyList())
    val favorites = messages.filter { it.isFavorite }

    if (favorites.isEmpty()) {
        Box(Modifier.fillMaxSize().background(Color(0xFF0F0F1A)), contentAlignment = Alignment.Center) {
            Text("No favorites yet", color = Color.Gray)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(Color(0xFF0F0F1A)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(favorites) { message ->
                // Simplified Favorite Bubble
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1A1A2E))
                        .padding(12.dp)
                ) {
                    Text(message.text, color = Color.White)
                }
            }
        }
    }
}
