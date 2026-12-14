package com.example.notifications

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

object NotificationHelper {
    const val CHANNEL_ID = "treinotoon_daily_channel"
    private const val NOTIFICATION_ID = 4041

    private val intenseQuotes = listOf(
        "Bora, mulher! Cada série com a Thais Fit deixa glúteos e pernas mais fortes!",
        "Hoje é dia de superar sua marca na elevação pélvica e no agachamento!",
        "Foco total! Força feminina e constância transformam seus resultados.",
        "Seu treino do dia está pronto! Vamos evoluir mais 2,5 kg hoje?",
    )

    private val gentleQuotes = listOf(
        "Seu momento de autocuidado e força chegou! Bora treinar com a Thais Fit?",
        "Um passo de cada vez: postura firme, mente leve e treino concluído!",
        "Mantenha o ritmo da semana! Confira a animação da Thais Fit antes de começar.",
        "Constância vence tudo! Reserve seus minutos para cuidar do seu corpo hoje.",
    )

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = context.getString(R.string.notification_channel_desc)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun showDailyWorkoutNotification(
        context: Context,
        routineName: String,
        motivationalStyle: String,
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)

        val quotes = if (motivationalStyle == "Leve") gentleQuotes else intenseQuotes
        val quote = quotes[(System.currentTimeMillis() / 1000L).toInt().mod(quotes.size)]

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle("Thais Fit · Treino do Dia: $routineName")
            .setContentText(quote)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$quote\n\nRotina pronta offline com animações educativas."))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }
}
