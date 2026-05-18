package com.example.aichat.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import java.io.File
import androidx.work.ListenableWorker

class CleanupWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): ListenableWorker.Result {
        return try {
            val cacheDir = applicationContext.cacheDir
            val files = cacheDir.listFiles()
            files?.forEach { file ->
                if (file.isFile && file.name.startsWith("temp_image_")) {
                    file.delete()
                }
            }
            ListenableWorker.Result.success()
        } catch (e: Exception) {
            ListenableWorker.Result.failure()
        }
    }
}
