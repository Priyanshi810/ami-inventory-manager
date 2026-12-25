package com.ami.inventory.notifications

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
import com.ami.inventory.MainActivity
import com.ami.inventory.R
import com.ami.inventory.data.models.FinishedProduct
import com.ami.inventory.data.models.RawMaterial

object LowStockNotifier {
    private const val CHANNEL_ID = "stocksense_low_stock"
    private const val CHANNEL_NAME = "Low Stock Alerts"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Alerts when raw materials or finished products drop below minimum stock"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun hasPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun notifyLowStockIfNeeded(
        context: Context,
        rawMaterials: List<RawMaterial>,
        finishedProducts: List<FinishedProduct>,
        alreadyNotifiedIds: MutableSet<String>
    ) {
        if (!hasPermission(context)) return
        ensureChannel(context)

        val lowMaterials = rawMaterials.filter { it.isLowStock }
        val lowProducts = finishedProducts.filter { it.currentStock < it.minStockThreshold }

        // Reset tracking for items that have been restocked
        val currentLowIds = (lowMaterials.map { "rm_${it.id}" } + lowProducts.map { "fg_${it.id}" }).toSet()
        alreadyNotifiedIds.retainAll(currentLowIds)

        val newLowLabels = mutableListOf<String>()
        lowMaterials.forEach { mat ->
            val key = "rm_${mat.id}"
            if (alreadyNotifiedIds.add(key)) {
                newLowLabels.add("${mat.name} (${mat.currentStock} ${mat.unit})")
            }
        }
        lowProducts.forEach { prod ->
            val key = "fg_${prod.id}"
            if (alreadyNotifiedIds.add(key)) {
                newLowLabels.add("${prod.shortDisplayName} (${prod.currentStock} u)")
            }
        }

        if (newLowLabels.isEmpty()) return

        val title = if (newLowLabels.size == 1) {
            "Low Stock Alert"
        } else {
            "${newLowLabels.size} Low Stock Alerts"
        }
        val body = if (newLowLabels.size == 1) {
            newLowLabels.first()
        } else {
            newLowLabels.take(3).joinToString(", ") + if (newLowLabels.size > 3) " +${newLowLabels.size - 3} more" else ""
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(1001, notification)
    }
}
