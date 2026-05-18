package com.example.aichat.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aichat.ui.theme.*

@Composable
fun GlassmorphicTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Message...",
    shape: Shape = RoundedCornerShape(20.dp),
    containerColor: Color = Color(0xFF16162A).copy(alpha = 0.8f)
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.blur(0.2.dp),
        placeholder = { Text(placeholder, color = Color(0xFF666680)) },
        shape = shape,
        maxLines = 5,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF6C63FF),
            unfocusedBorderColor = Color(0xFF2A2A3E),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            cursorColor = Color(0xFF6C63FF),
            focusedContainerColor = containerColor,
            unfocusedContainerColor = containerColor
        )
    )
}

@Composable
fun NeonSendButton(
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "neon")
    val glow by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .size(48.dp)
            .scale(if (enabled) glow else 1f)
            .background(
                brush = if (enabled) Brush.linearGradient(listOf(Color(0xFF6C63FF), Color(0xFF48B1E5)))
                        else Brush.linearGradient(listOf(Color(0xFF2A2A3E), Color(0xFF2A2A3E))),
                shape = CircleShape
            )
    ) {
        Icon(
            Icons.Default.Send,
            contentDescription = "Send",
            tint = if (enabled) Color.White else Color(0xFF555570),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun CustomRatingBar(
    rating: Int,
    onRatingChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        repeat(5) { index ->
            val isSelected = index < rating
            IconButton(
                onClick = { onRatingChange(index + 1) },
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = if (isSelected) Icons.Filled.Star 
                                 else Icons.Filled.StarBorder,
                    contentDescription = null,
                    tint = if (isSelected) Color(0xFFFFD700) else Color.Gray,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun TypingIndicator(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp))
            .background(Color(0xFF1E1E2E))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BouncingDot(delayMs = 0)
        BouncingDot(delayMs = 150)
        BouncingDot(delayMs = 300)
    }
}

@Composable
fun BouncingDot(delayMs: Int) {
    val infiniteTransition = rememberInfiniteTransition(label = "dot_bounce_$delayMs")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(delayMs)
        ),
        label = "scale_$delayMs"
    )
    Box(
        modifier = Modifier
            .size(8.dp)
            .scale(scale)
            .background(Brand500, CircleShape)
    )
}

// --- Markdown Rendering Components ---

@Composable
fun MarkdownText(text: String, modifier: Modifier = Modifier, color: Color = Color.Unspecified) {
    val blocks = remember(text) { splitIntoBlocks(text) }
    Column(modifier = modifier) {
        blocks.forEach { block ->
            when (block) {
                is MarkdownBlock.Code -> {
                    CodeBlock(code = block.content, language = block.language)
                }
                is MarkdownBlock.Text -> {
                    Text(text = block.annotatedString, color = color)
                }
            }
        }
    }
}

sealed class MarkdownBlock {
    data class Text(val annotatedString: AnnotatedString) : MarkdownBlock()
    data class Code(val content: String, val language: String?) : MarkdownBlock()
}

fun splitIntoBlocks(text: String): List<MarkdownBlock> {
    val blocks = mutableListOf<MarkdownBlock>()
    val regex = Regex("""```([\s\S]*?)```""")
    var lastIndex = 0
    
    regex.findAll(text).forEach { match ->
        if (match.range.first > lastIndex) {
            val plainText = text.substring(lastIndex, match.range.first)
            if (plainText.isNotBlank()) {
                blocks.add(MarkdownBlock.Text(parseMarkdown(plainText)))
            }
        }
        val fullCode = match.groupValues[1]
        val lines = fullCode.trim().lines()
        val language = if (lines.isNotEmpty() && lines[0].isNotBlank() && !lines[0].contains(" ")) lines[0] else null
        val codeContent = if (language != null) lines.drop(1).joinToString("\n") else fullCode.trim()
        blocks.add(MarkdownBlock.Code(codeContent, language))
        lastIndex = match.range.last + 1
    }
    
    if (lastIndex < text.length) {
        val remaining = text.substring(lastIndex)
        if (remaining.isNotBlank()) {
            blocks.add(MarkdownBlock.Text(parseMarkdown(remaining)))
        }
    }
    return blocks
}

// ============================================================
// CODE THEME SYSTEM
// ============================================================

data class CodeTheme(
    val name: String,
    val background: Color,
    val headerBg: Color,
    val languageLabel: Color,
    val codeText: Color,
    val lineNumbers: Color,
    val headerBorder: Color
)

val codeThemes: Map<String, CodeTheme> = mapOf(
    "Cyberpunk" to CodeTheme(
        name = "Cyberpunk",
        background = Color(0xFF0D0D14),
        headerBg = Color(0xFF12122A),
        languageLabel = Color(0xFF00FFCC),
        codeText = Color(0xFF76D7C4),
        lineNumbers = Color(0xFF3A3A6A),
        headerBorder = Color(0xFF6C63FF)
    ),
    "Monokai" to CodeTheme(
        name = "Monokai",
        background = Color(0xFF272822),
        headerBg = Color(0xFF1E1F1C),
        languageLabel = Color(0xFFE6DB74),
        codeText = Color(0xFFF8F8F2),
        lineNumbers = Color(0xFF75715E),
        headerBorder = Color(0xFFE6DB74)
    ),
    "Nord" to CodeTheme(
        name = "Nord",
        background = Color(0xFF2E3440),
        headerBg = Color(0xFF242933),
        languageLabel = Color(0xFF88C0D0),
        codeText = Color(0xFFD8DEE9),
        lineNumbers = Color(0xFF4C566A),
        headerBorder = Color(0xFF88C0D0)
    ),
    "GitHub Dark" to CodeTheme(
        name = "GitHub Dark",
        background = Color(0xFF0D1117),
        headerBg = Color(0xFF161B22),
        languageLabel = Color(0xFF58A6FF),
        codeText = Color(0xFFC9D1D9),
        lineNumbers = Color(0xFF30363D),
        headerBorder = Color(0xFF58A6FF)
    )
)

val LocalCodeTheme = compositionLocalOf { codeThemes["Cyberpunk"]!! }

@Composable
fun CodeBlock(code: String, language: String?) {
    val theme = LocalCodeTheme.current
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            kotlinx.coroutines.delay(2000)
            copied = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(12.dp))
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(theme.headerBg)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (language != null) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = theme.headerBorder.copy(alpha = 0.15f),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = language.uppercase(),
                        color = theme.languageLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = theme.name,
                color = theme.languageLabel.copy(alpha = 0.5f),
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("code", code))
                    copied = true
                },
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = if (copied) Icons.Default.Done else Icons.Default.ContentCopy,
                    contentDescription = if (copied) "Copied" else "Copy code",
                    tint = if (copied) Color(0xFF4CAF50) else theme.languageLabel.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Box(Modifier.fillMaxWidth().height(1.dp).background(theme.headerBorder.copy(alpha = 0.4f)))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(theme.background)
                .padding(12.dp)
                .horizontalScroll(rememberScrollState())
        ) {
            val lines = code.lines()
            Row {
                Column(modifier = Modifier.padding(end = 12.dp)) {
                    lines.forEachIndexed { index, _ ->
                        Text(
                            text = (index + 1).toString(),
                            color = theme.lineNumbers,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            lineHeight = 20.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.End,
                            modifier = Modifier.widthIn(min = 24.dp)
                        )
                    }
                }
                Column {
                    lines.forEach { line ->
                        Text(
                            text = line,
                            color = theme.codeText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}


fun parseMarkdown(text: String): AnnotatedString {
    return buildAnnotatedString {
        var current = 0
        val regex = Regex("""(### .*?(\n|${'$'})|\*\*.*?\*\*|`.*?`|^[-*]\s.*${'$'})""", RegexOption.MULTILINE)
        val matches = regex.findAll(text)

        matches.forEach { match ->
            if (match.range.first > current) {
                append(text.substring(current, match.range.first))
            }
            val content = match.value
            when {
                content.startsWith("### ") -> {
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Brand500)) {
                        append(content.substring(4).trim())
                    }
                    append("\n")
                }
                content.startsWith("**") -> {
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = Color.White)) {
                        append(content.removeSurrounding("**"))
                    }
                }
                content.startsWith("`") -> {
                    withStyle(style = SpanStyle(fontFamily = FontFamily.Monospace, background = Color.Black.copy(alpha = 0.3f), color = Brand300)) {
                        append(content.removeSurrounding("`"))
                    }
                }
                content.startsWith("-") || content.startsWith("*") -> {
                    withStyle(style = SpanStyle(color = Brand500)) { append(" • ") }
                    append(content.substring(2))
                }
            }
            current = match.range.last + 1
        }
        if (current < text.length) append(text.substring(current))
    }
}
