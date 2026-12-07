package com.chronosmed.app.core.fcm

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.chronosmed.app.MainActivity
import com.chronosmed.app.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class AppointmentReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        NotificationChannelInitializer.ensureAlertsChannel(applicationContext)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return Result.success()
        }

        val title = inputData.getString(KEY_TITLE) ?: "Recordatorio de cita médica"
        val body = inputData.getString(KEY_BODY) ?: "Tienes una cita médica próxima."

        val launchIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            FcmDeepLinkParser.applyToIntent(this, FcmDeepLinkTarget.PatientPlan)
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            title.hashCode(),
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

        val id = (System.currentTimeMillis() and 0x7FFFFFFF).toInt()
        NotificationManagerCompat.from(applicationContext).notify(id, notification)
        return Result.success()
    }

    companion object {
        const val KEY_TITLE = "reminder_title"
        const val KEY_BODY = "reminder_body"
        private const val ONE_DAY_MS = 24 * 60 * 60 * 1000L
        private const val TWO_HOURS_MS = 2 * 60 * 60 * 1000L

        fun scheduleReminders(
            context: Context,
            planId: String,
            doctorName: String,
            appointmentEpochMs: Long?
        ) {
            val workManager = WorkManager.getInstance(context)
            val workName24h = "chronosmed_appt_24h_$planId"
            val workName2h = "chronosmed_appt_2h_$planId"

            if (appointmentEpochMs == null) {
                workManager.cancelUniqueWork(workName24h)
                workManager.cancelUniqueWork(workName2h)
                return
            }

            val now = System.currentTimeMillis()
            val timeFormatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val apptLabel = timeFormatter.format(Date(appointmentEpochMs))
            val docLabel = doctorName.ifBlank { "tu médico" }

            val delay24h = (appointmentEpochMs - ONE_DAY_MS) - now
            if (delay24h > 0L) {
                enqueueReminder(
                    workManager = workManager,
                    uniqueWorkName = workName24h,
                    delayMs = delay24h,
                    title = "Recordatorio: cita médica mañana",
                    body = "Tienes cita con $docLabel el $apptLabel."
                )
            } else {
                workManager.cancelUniqueWork(workName24h)
            }

            val delay2h = (appointmentEpochMs - TWO_HOURS_MS) - now
            if (delay2h > 0L) {
                enqueueReminder(
                    workManager = workManager,
                    uniqueWorkName = workName2h,
                    delayMs = delay2h,
                    title = "Tu cita médica es en 2 horas",
                    body = "Cita con $docLabel a las ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(appointmentEpochMs))}."
                )
            } else {
                workManager.cancelUniqueWork(workName2h)
            }
        }

        private fun enqueueReminder(
            workManager: WorkManager,
            uniqueWorkName: String,
            delayMs: Long,
            title: String,
            body: String
        ) {
            val input = Data.Builder()
                .putString(KEY_TITLE, title)
                .putString(KEY_BODY, body)
                .build()
            val request = OneTimeWorkRequestBuilder<AppointmentReminderWorker>()
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .setInputData(input)
                .build()
            workManager.enqueueUniqueWork(uniqueWorkName, ExistingWorkPolicy.REPLACE, request)
        }
    }
}
