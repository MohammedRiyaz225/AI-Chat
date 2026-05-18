package com.example.aichat.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.aichat.services.NotificationHelper

class DailyTipReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val notificationHelper = NotificationHelper(context)
        val tips = listOf(
            "Did you know? You can upload images to analyze them with AI!",
            "Tip: Ask me to write code in any language.",
            "Reminder: Check your chat history for past insights.",
            "Try switching AI models for different perspectives."
        )
        notificationHelper.showNotification(
            "AI Tip of the Day",
            tips.random()
        )
    }
}
