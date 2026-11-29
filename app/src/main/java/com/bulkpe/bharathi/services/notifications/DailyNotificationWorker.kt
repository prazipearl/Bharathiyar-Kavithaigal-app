package com.bulkpe.bharathi.services.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.bulkpe.bharathi.MainActivity
import com.bulkpe.bharathi.R
import com.bulkpe.bharathi.data.repository.PoemRepository

class DailyNotificationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        const val CHANNEL_ID = "daily_poem"
        const val NOTIFICATION_ID = 1001
    }

    override suspend fun doWork(): Result {
        val repo = PoemRepository(applicationContext)
        val poem = repo.getDailyPoem() ?: return Result.failure()

        val firstLine = poem.tamilPoem.lines().firstOrNull()?.take(80) ?: ""

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_edit)
            .setContentTitle("📜 ${poem.tamilTitle}")
            .setContentText(firstLine)
            .setStyle(NotificationCompat.BigTextStyle().bigText(firstLine))
            .setColor(Color.parseColor("#713D32"))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, notification)

        return Result.success()
    }
}
