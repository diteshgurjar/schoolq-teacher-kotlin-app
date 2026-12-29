package com.educore.core.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

object NotificationChannels {
    const val CHANNEL_TRANSPORT = "educore_transport_trip"
    const val CHANNEL_EMERGENCY = "educore_emergency_sos"
    const val CHANNEL_ATTENDANCE = "educore_attendance"
    const val CHANNEL_ACADEMICS = "educore_academics"
    const val CHANNEL_GENERAL = "educore_general"

    fun ensureAll(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channels = listOf(
            NotificationChannel(CHANNEL_TRANSPORT, "Live Bus Trip & GPS", NotificationManager.IMPORTANCE_LOW),
            NotificationChannel(CHANNEL_EMERGENCY, "Emergency & SOS Alerts", NotificationManager.IMPORTANCE_HIGH),
            NotificationChannel(CHANNEL_ATTENDANCE, "Attendance & Leaves", NotificationManager.IMPORTANCE_DEFAULT),
            NotificationChannel(CHANNEL_ACADEMICS, "Homework, Exams & Notices", NotificationManager.IMPORTANCE_DEFAULT),
            NotificationChannel(CHANNEL_GENERAL, "School Announcements", NotificationManager.IMPORTANCE_DEFAULT)
        )
        channels.forEach { mgr.createNotificationChannel(it) }
    }

    fun showAlert(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String
    ) {
        ensureAll(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(
                if (channelId == CHANNEL_EMERGENCY) NotificationCompat.PRIORITY_HIGH
                else NotificationCompat.PRIORITY_DEFAULT
            )
            .setAutoCancel(true)
        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        }
    }
}
