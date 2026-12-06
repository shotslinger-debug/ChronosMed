package com.chronosmed.app.core.fcm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

object NotificationChannelInitializer {
    const val ALERTS_CHANNEL_ID = "chronosmed_alerts"
    private const val ALERTS_CHANNEL_NAME = "Alertas clínicas ChronosMed"
    private const val ALERTS_CHANNEL_DESCRIPTION =
        "Notificaciones de mediciones fuera de rango y actualizaciones del plan médico."

    fun ensureAlertsChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        val existing = manager.getNotificationChannel(ALERTS_CHANNEL_ID)
        if (existing != null) return

        val channel = NotificationChannel(
            ALERTS_CHANNEL_ID,
            ALERTS_CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = ALERTS_CHANNEL_DESCRIPTION
        }
        manager.createNotificationChannel(channel)
    }
}
