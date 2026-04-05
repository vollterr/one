package com.example.openweights.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import okhttp3.OkHttpClient
import okhttp3.Request

class ListingMonitorWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val url = inputData.getString(KEY_QUERY_URL) ?: return Result.failure()
        val keyword = inputData.getString(KEY_KEYWORD) ?: "listing"
        val response = client.newCall(Request.Builder().url(url).build()).execute()
        if (!response.isSuccessful) return Result.retry()

        val body = response.body?.string().orEmpty()
        val match = "<a[^>]*href=\"([^\"]+)\"[^>]*>(.*?)</a>".toRegex(RegexOption.IGNORE_CASE)
            .findAll(body)
            .map { it.groupValues[1] to it.groupValues[2].replace(Regex("<[^>]+>"), "") }
            .firstOrNull { (_, title) -> title.contains(keyword, true) }

        if (match != null) {
            notify(match.second, match.first)
        }
        return Result.success()
    }

    private fun notify(title: String, url: String) {
        val channelId = "agent_alerts"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Agent alerts", NotificationManager.IMPORTANCE_DEFAULT)
            applicationContext.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("New listing found")
            .setContentText("$title → $url")
            .setStyle(NotificationCompat.BigTextStyle().bigText("$title\n$url"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat.from(applicationContext).notify((0..99999).random(), notification)
    }

    companion object {
        const val KEY_QUERY_URL = "query_url"
        const val KEY_KEYWORD = "keyword"
        private val client = OkHttpClient()
    }
}
