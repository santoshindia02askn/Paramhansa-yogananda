package com.example.paramahansayogananda

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import java.util.Calendar

class DailyQuoteNotifications : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            scheduleDaily(context)
            return
        }

        createChannel(context)
        val kind = intent?.getStringExtra(EXTRA_KIND) ?: KIND_GITA
        val openApp = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            702,
            openApp,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = if (kind == KIND_SADHANA) {
            NotificationCompat.Builder(context, SADHANA_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_my_calendar)
                .setContentTitle("दैनिक साधना अभ्यास — सुबह 7:00 बजे")
                .setContentText("आज का दैनिक साधना अभ्यास ऑनलाइन देखें (बिना सेव किए)।")
                .setStyle(
                    NotificationCompat.BigTextStyle().bigText(
                        "आज का दैनिक साधना अभ्यास सुबह 7:00 बजे ऑनलाइन उपलब्ध है। ऐप खोलकर आज का एक अभ्यास देखें।"
                    )
                )
                .setContentIntent(contentIntent)
                .setAutoCancel(true)
                .build()
        } else {
            val quote = GitaQuotes.today(context)
            val fullText = "${quote.reference}\n${quote.verse}\n\n${quote.meaning}\n\nआज का संदेश: ${quote.message}"
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("आज का भगवद्गीता श्लोक — सुबह 7:00 बजे")
                .setContentText("${quote.reference}: ${quote.meaning}")
                .setStyle(NotificationCompat.BigTextStyle().bigText(fullText))
                .setContentIntent(contentIntent)
                .setAutoCancel(true)
                .build()
        }

        try {
            NotificationManagerCompat.from(context).notify(
                if (kind == KIND_SADHANA) 6001 else 7002,
                notification
            )
        } catch (_: SecurityException) {
        }
    }

    companion object {
        private const val CHANNEL_ID = "daily_gita_quote"
        private const val SADHANA_CHANNEL_ID = "daily_sadhana_practice"
        private const val EXTRA_KIND = "notification_kind"
        private const val KIND_GITA = "gita"
        private const val KIND_SADHANA = "sadhana"

        fun createChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(NotificationManager::class.java)
                manager.createNotificationChannel(
                    NotificationChannel(
                        CHANNEL_ID,
                        "दैनिक गीता श्लोक",
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply {
                        description = "प्रतिदिन सुबह 7:00 बजे ऑनलाइन गीता श्लोक"
                    }
                )
                manager.createNotificationChannel(
                    NotificationChannel(
                        SADHANA_CHANNEL_ID,
                        "दैनिक साधना अभ्यास",
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply {
                        description = "प्रतिदिन सुबह 7:00 बजे दैनिक साधना अभ्यास"
                    }
                )
            }
        }

        fun scheduleDaily(context: Context) {
            schedule(context, KIND_SADHANA, 7, 6001)
            schedule(context, KIND_GITA, 7, 7002)
        }

        private fun schedule(context: Context, kind: String, hour: Int, requestCode: Int) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, DailyQuoteNotifications::class.java)
                .putExtra(EXTRA_KIND, kind)
            val pending = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val now = Calendar.getInstance()
            val first = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= now.timeInMillis) add(Calendar.DAY_OF_YEAR, 1)
            }
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                first.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pending
            )
        }
    }
}
