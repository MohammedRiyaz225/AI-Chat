package com.example.aichat.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class PromptTemplate(val title: String, val prompt: String, val color: Color)

@Composable
fun PromptGrid(onPromptSelected: (String) -> Unit) {
    val prompts = listOf(
        PromptTemplate("Professional", "Help me draft a professional email about...", Color(0xFF6C63FF)),
        PromptTemplate("Creative", "Write a short story starting with...", Color(0xFF48B1E5)),
        PromptTemplate("Code Expert", "Explain how this Kotlin code works:", Color(0xFF4CAF50)),
        PromptTemplate("Summary", "Summarize the following text in 3 bullet points:", Color(0xFFFF9800)),
        PromptTemplate("Translation", "Translate this text to Spanish:", Color(0xFFE91E63)),
        PromptTemplate("Math Tutor", "Solve this math problem step-by-step:", Color(0xFF9C27B0))
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(prompts) { item ->
            PromptCard(item, onPromptSelected)
        }
    }
}

@Composable
fun PromptCard(template: PromptTemplate, onClick: (String) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick(template.prompt) },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(template.color.copy(alpha = 0.1f), Color.Transparent)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    template.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Template",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
        }
    }
}
