package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.OrderEntity
import com.example.data.model.OrderLineItem
import kotlinx.serialization.json.Json

object NotificationHelper {
    const val CHANNEL_ID = "poonam_cake_delivery_reminders"
    private const val CHANNEL_NAME = "Cake Delivery Reminders"
    private const val CHANNEL_DESC = "Alerts for cake orders scheduled for delivery today"

    private val json = Json { ignoreUnknownKeys = true }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = CHANNEL_DESC
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun sendTodayDeliveryReminders(
        context: Context,
        dueTodayOrders: List<OrderEntity>
    ): Int {
        if (dueTodayOrders.isEmpty()) return 0
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return 0

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            100,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val nm = NotificationManagerCompat.from(context)
        var sentCount = 0
        dueTodayOrders.forEachIndexed { index, order ->
            val cakeTitle = extractCakeSummary(order)
            val timeLabel = order.deliveryTime.ifBlank { "today" }
            val message = "Reminder: ${order.customerName}'s $cakeTitle is due for delivery today at $timeLabel!"

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher_round)
                .setContentTitle("Poonam Cake Delivery Due")
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build()

            try {
                nm.notify(2000 + index, notification)
                sentCount++
            } catch (_: SecurityException) {
                // Permission revoked mid-flight
            }
        }
        return sentCount
    }

    fun extractCakeSummary(order: OrderEntity): String {
        val items = try {
            json.decodeFromString<List<OrderLineItem>>(order.itemsJson)
        } catch (_: Exception) {
            emptyList()
        }
        val cakeItem = items.firstOrNull {
            it.category.equals("CAKES", ignoreCase = true) ||
                it.category.equals("Cakes", ignoreCase = true) ||
                it.name.contains("cake", ignoreCase = true)
        } ?: items.firstOrNull()
        return cakeItem?.name ?: "Cake Order"
    }
}
