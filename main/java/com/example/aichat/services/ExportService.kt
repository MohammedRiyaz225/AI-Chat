package com.example.aichat.services

import android.content.ContentValues
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.aichat.data.model.Message
import java.io.OutputStream

class ExportService(private val context: Context) {

    fun exportAsTxt(fileName: String, content: String): Boolean {
        return try {
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, "$fileName.txt")
                put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
            }

            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            uri?.let {
                resolver.openOutputStream(it)?.use { outputStream ->
                    outputStream.write(content.toByteArray())
                }
                true
            } ?: false
        } catch (e: Exception) {
            false
        }
    }

    fun exportAsPdf(fileName: String, messages: List<Message>): Boolean {
        return try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas: Canvas = page.canvas
            val paint = Paint()

            paint.textSize = 12f
            var y = 40f

            canvas.drawText("AIChat Transcript - ${java.util.Date()}", 40f, y, paint)
            y += 30f

            messages.forEach { msg ->
                if (y > 800) {
                    // In a real app, handle multiple pages. Simplified here.
                    return@forEach
                }
                val role = if (msg.isUser) "USER: " else "AI: "
                paint.color = if (msg.isUser) Color.BLUE else Color.BLACK
                canvas.drawText("$role ${msg.text.take(60)}...", 40f, y, paint)
                y += 20f
            }

            pdfDocument.finishPage(page)

            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, "$fileName.pdf")
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
            }

            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            uri?.let {
                resolver.openOutputStream(it)?.use { outputStream ->
                    pdfDocument.writeTo(outputStream)
                }
                pdfDocument.close()
                true
            } ?: run {
                pdfDocument.close()
                false
            }
        } catch (e: Exception) {
            false
        }
    }
}
