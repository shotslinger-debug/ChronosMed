package com.chronosmed.app.core.fcm

import android.Manifest
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.chronosmed.app.MainActivity
import com.chronosmed.app.R
import com.chronosmed.app.core.fcm.domain.usecase.RegisterDeviceTokenUseCase
import com.chronosmed.app.core.session.domain.repository.SessionManager
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ChronosMedMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var registerDeviceTokenUseCase: RegisterDeviceTokenUseCase

    @Inject
    lateinit var sessionManager: SessionManager

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        serviceScope.launch {
            if (!sessionManager.getAccessToken().isNullOrBlank()) {
                registerDeviceTokenUseCase(token)
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        NotificationChannelInitializer.ensureAlertsChannel(applicationContext)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val title = message.notification?.title
            ?: message.data["title"]
            ?: "Alerta clínica ChronosMed"
        val body = message.notification?.body
            ?: message.data["body"]
            ?: "Tienes una nueva actualización en tu seguimiento clínico."

        val deepLinkTarget = FcmDeepLinkParser.fromDataPayload(message.data)
        val launchIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            FcmDeepLinkParser.applyToIntent(this, deepLinkTarget)
        }

        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            deepLinkTarget.hashCode(),
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(
            applicationContext,
            NotificationChannelInitializer.ALERTS_CHANNEL_ID
        )
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notificationId = (System.currentTimeMillis() and 0x7FFFFFFF).toInt()
        NotificationManagerCompat.from(applicationContext).notify(notificationId, notification)
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}
