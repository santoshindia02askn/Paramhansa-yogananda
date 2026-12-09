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
        val openApp = Intent(context, MainActivity::class.java)
        val contentIntent = PendingIntent.getActivity(context, 702, openApp, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = if (kind == KIND_MEDITATION) {
            NotificationCompat.Builder(context, MEDITATION_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_my_calendar)
                .setContentTitle("ध्यान का समय — सुबह 6:00 बजे")
                .setContentText("15 मिनट शांत बैठें, श्वास पर ध्यान दें और भीतर की शांति का अनुभव करें।")
                .setStyle(NotificationCompat.BigTextStyle().bigText("🧘 अब आपकी दैनिक ध्यान साधना का समय है। शांत स्थान पर बैठें, रीढ़ सहज सीधी रखें और 5, 10, 15 या 20 मिनट ध्यान करें।"))
                .setContentIntent(contentIntent).setAutoCancel(true).build()
        } else {
            val quote = GitaQuotes.today(context)
            val fullText = "${quote.reference}\n${quote.verse}\n\n${quote.meaning}\n\nआज का संदेश: ${quote.message}"
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("आज का भगवद्गीता संदेश — सुबह 7 बजे")
                .setContentText("${quote.reference}: ${quote.meaning}")
                .setStyle(NotificationCompat.BigTextStyle().bigText(fullText))
                .setContentIntent(contentIntent).setAutoCancel(true).build()
        }
        try { NotificationManagerCompat.from(context).notify(if (kind == KIND_MEDITATION) 6001 else 7002, notification) } catch (_: SecurityException) { }
    }

    companion object {
        private const val CHANNEL_ID = "daily_gita_quote"
        private const val MEDITATION_CHANNEL_ID = "daily_meditation"
        private const val EXTRA_KIND = "notification_kind"
        private const val KIND_GITA = "gita"
        private const val KIND_MEDITATION = "meditation"

        fun createChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(NotificationManager::class.java)
                manager.createNotificationChannel(NotificationChannel(CHANNEL_ID, "दैनिक गीता संदेश", NotificationManager.IMPORTANCE_DEFAULT).apply { description = "प्रतिदिन सुबह 7 बजे भगवद्गीता का श्लोक और संदेश" })
                manager.createNotificationChannel(NotificationChannel(MEDITATION_CHANNEL_ID, "दैनिक ध्यान स्मरण", NotificationManager.IMPORTANCE_DEFAULT).apply { description = "प्रतिदिन सुबह 6 बजे ध्यान साधना का स्मरण" })
            }
        }

        fun scheduleDaily(context: Context) {
            schedule(context, KIND_MEDITATION, 6, 6001)
            schedule(context, KIND_GITA, 7, 7002)
        }

        private fun schedule(context: Context, kind: String, hour: Int, requestCode: Int) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, DailyQuoteNotifications::class.java).putExtra(EXTRA_KIND, kind)
            val pending = PendingIntent.getBroadcast(context, requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val now = Calendar.getInstance()
            val first = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= now.timeInMillis) add(Calendar.DAY_OF_YEAR, 1)
            }
            alarmManager.setInexactRepeating(AlarmManager.RTC_WAKEUP, first.timeInMillis, AlarmManager.INTERVAL_DAY, pending)
        }
    }
}
