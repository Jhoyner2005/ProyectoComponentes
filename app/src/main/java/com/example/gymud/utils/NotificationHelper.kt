package com.example.gymud.utils

import android.Manifest
import android.R
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.gymud.MainActivity
import kotlin.random.Random

object NotificationHelper {
    private const val CHANNEL_ID = "gymud_motivation_channel"
    private const val CHANNEL_NAME = "Motivación GYMUD"
    private const val NOTIFICATION_ID = 1001

    private val motivationalMessages = listOf(
        "¡Es hora de entrenar! Tu único límite eres tú.",
        "¡Cada gota de sudor te acerca más a tu objetivo! Dale con todo hoy.",
        "El dolor de hoy será la fuerza de mañana. ¡A darlo todo en el GYM!",
        "No esperes el momento perfecto, tómalo y hazlo perfecto. ¡A entrenar!",
        "Tu cuerpo puede soportar casi todo, es tu mente a la que tienes que convencer. ¡Vamos!",
        "Un buen entrenamiento es la mejor terapia. ¡Levántate y entrena!",
        "La disciplina le gana a la motivación cuando esta última desaparece. ¡Constancia!",
        "Hoy es un gran día para superar tus propias marcas. ¡Tú puedes!"
    )

    @SuppressLint("MissingPermission")
    fun showMotivationalNotification(context: Context) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notificaciones con frases motivacionales para entrenar"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val randomMessage = motivationalMessages[Random.nextInt(motivationalMessages.size)]

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_menu_compass)
            .setContentTitle("💪 ¡Motivación GYMUD!")
            .setContentText(randomMessage)
            .setStyle(NotificationCompat.BigTextStyle().bigText(randomMessage))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                notificationManager.notify(NOTIFICATION_ID, notification)
            }
        } else {
            notificationManager.notify(NOTIFICATION_ID, notification)
        }
    }
}
