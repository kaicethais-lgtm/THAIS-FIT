package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class WorkoutReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val hour = intent.getIntExtra(EXTRA_HOUR, 18)
        val minute = intent.getIntExtra(EXTRA_MINUTE, 30)
        val routineName = intent.getStringExtra(EXTRA_ROUTINE_NAME) ?: "Treino A · Glúteos & Posteriores"
        val style = intent.getStringExtra(EXTRA_STYLE) ?: "Intenso"

        NotificationHelper.showDailyWorkoutNotification(
            context = context,
            routineName = routineName,
            motivationalStyle = style,
        )

        // Reschedule for the next day at the user's preferred time
        WorkoutReminderScheduler.scheduleDailyReminder(
            context = context,
            hour = hour,
            minute = minute,
            routineName = routineName,
            motivationalStyle = style,
        )
    }

    companion object {
        const val EXTRA_HOUR = "extra_hour"
        const val EXTRA_MINUTE = "extra_minute"
        const val EXTRA_ROUTINE_NAME = "extra_routine_name"
        const val EXTRA_STYLE = "extra_style"
    }
}
