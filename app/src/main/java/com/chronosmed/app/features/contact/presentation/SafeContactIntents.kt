package com.chronosmed.app.features.contact.presentation

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

object SafeContactIntents {

    fun openEmail(
        context: Context,
        email: String,
        subject: String = "Consulta ChronosMed"
    ): Boolean {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:${Uri.encode(email)}?subject=${Uri.encode(subject)}")
        }
        return launchSafely(context, intent)
    }

    fun openPhone(
        context: Context,
        phoneNumber: String
    ): Boolean {
        val sanitized = phoneNumber.filter { it.isDigit() || it == '+' }
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$sanitized")
        }
        return launchSafely(context, intent)
    }

    fun openWhatsApp(
        context: Context,
        phoneNumber: String,
        message: String = "Hola, me comunico desde ChronosMed."
    ): Boolean {
        val digitsOnly = phoneNumber.filter { it.isDigit() }
        val uri = Uri.parse("https://wa.me/$digitsOnly?text=${Uri.encode(message)}")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        return launchSafely(context, intent)
    }

    private fun launchSafely(context: Context, intent: Intent): Boolean {
        return try {
            if (intent.resolveActivity(context.packageManager) == null) {
                false
            } else {
                context.startActivity(intent)
                true
            }
        } catch (_: ActivityNotFoundException) {
            false
        }
    }
}
