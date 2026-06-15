package com.moneytracker.app.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

object NotificationHelper {

    private const val CHANNEL_ID = "budget_alert"
    private const val CHANNEL_NAME = "预算提醒"

    fun createNotificationChannel(context: Context) {
        try {
            val channel = NotificationChannel(
                CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "当分类预算超支时发送提醒" }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        } catch (_: Exception) { }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else true
    }

    fun sendBudgetAlert(context: Context, categoryName: String, spent: Double, limit: Double) {
        try {
            if (!hasNotificationPermission(context)) return
            val percentage = ((spent / limit) * 100).toInt()
            val message = if (spent > limit) {
                "$categoryName 本月已超支！已花费 ${DateUtils.formatAmount(spent)}，预算 ${DateUtils.formatAmount(limit)}"
            } else {
                "$categoryName 本月已使用 $percentage%，花费 ${DateUtils.formatAmount(spent)}"
            }
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle("预算提醒")
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .build()
            NotificationManagerCompat.from(context).notify(categoryName.hashCode(), notification)
        } catch (_: Exception) { }
    }
}