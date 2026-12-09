package com.example.paramahansayogananda

import android.Manifest
import android.app.Activity
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private val cream = Color.rgb(250, 241, 228)
    private val saff = Color.rgb(140, 79, 30)
    private val brown = Color.rgb(74, 48, 30)
    private var meditationTimer: CountDownTimer? = null
    private var remainingMs = 15 * 60 * 1000L
    private var selectedMinutes = 15
    private var timerLabel: TextView? = null

    private fun root() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(26, 24, 26, 20)
        setBackgroundColor(cream)
    }

    private fun btn(s: String, f: () -> Unit) = Button(this).apply {
        text = s; textSize = 17f; setTextColor(Color.WHITE)
        background = GradientDrawable().apply { cornerRadius = 28f; setColor(saff) }
        setOnClickListener { f() }
        layoutParams = LinearLayout.LayoutParams(-1, 58).apply { setMargins(0, 6, 0, 6) }
    }

    private fun card(s: String) = TextView(this).apply {
        text = s; textSize = 17f; setTextColor(brown); setPadding(20, 18, 20, 18)
        background = GradientDrawable().apply {
            cornerRadius = 24f; setColor(Color.rgb(255, 250, 243)); setStroke(2, Color.rgb(220, 190, 150))
        }
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 8, 0, 8) }
    }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        DailyQuoteNotifications.createChannel(this)
        requestNotificationPermissionIfNeeded()
        DailyQuoteNotifications.scheduleDaily(this)
        GitaQuotes.refreshFromInternet(this)
        home()
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7001)
        }
    }

    private fun home() {
        val r = root()
        r.addView(title("ॐ  परमहंस योगानंद"))
        r.addView(card("आत्मज्ञान • क्रिया योग • भगवद्गीता\n\nएक शांत आध्यात्मिक यात्रा — योगानंदजी और उनकी गुरु-परंपरा की प्रेरणाओं के साथ।\n\n🌅 प्रतिदिन सुबह 7:00 बजे भगवद्गीता का श्लोक और संदेश मिलेगा।\n\n🧘 प्रतिदिन सुबह 6:00 बजे ध्यान साधना का notification आएगा।\n\n📖 इंटरनेट उपलब्ध होने पर 365 अलग-अलग गीता श्लोक डाउनलोड होकर फोन में सेव होंगे।"))
        r.addView(btn("🕉  चार महान गुरु") {
            page("चार महान गुरु", "महावतार बाबाजी\nअनादि क्रिया योग परंपरा के महान योगी के रूप में श्रद्धा से स्मरण।\n\nलाहिड़ी महाशय\nगृहस्थ जीवन में योग-साधना का आदर्श और क्रिया योग के प्रमुख आचार्य।\n\nश्री युक्तेश्वर गिरि\nविवेक, अनुशासन और आत्मज्ञान की गहरी शिक्षाओं के गुरु।\n\nपरमहंस योगानंद\nक्रिया योग और आत्म-साक्षात्कार का संदेश दुनिया तक पहुँचाने वाले महान योगी।")
        })
        r.addView(btn("📖  आज का गीता श्लोक") {
            val q = GitaQuotes.today(this)
            page("आज का भगवद्गीता श्लोक", "${q.reference}\n\n${q.verse}\n\nसरल अर्थ:\n${q.meaning}\n\nआज का आध्यात्मिक संदेश:\n${q.message}")
        })
        r.addView(btn("🧘  ध्यान करें — सुबह 6 बजे | 15 मिनट") { meditationPage() })
        r.addView(btn("🌿  क्रिया योग") {
            page("क्रिया योग", "क्रिया योग को योगानंदजी की शिक्षाओं में आत्म-अनुशासन, ध्यान और ईश्वर-साक्षात्कार की दिशा में महत्वपूर्ण साधना के रूप में समझाया गया है।\n\nशुरुआत के लिए नियमित ध्यान, प्रार्थना और एकाग्रता पर ध्यान दें। उन्नत क्रिया योग तकनीकें योग्य गुरु से सीखें।")
        })
        r.addView(btn("📚  योगी की आत्मकथा") {
            page("योगी की आत्मकथा", "‘Autobiography of a Yogi’ परमहंस योगानंदजी के जीवन, गुरु-परंपरा और आध्यात्मिक अनुभवों से परिचित कराती है।\n\nऐप में पुस्तक की सामग्री को अपने शब्दों में संक्षेप और प्रेरणा के रूप में प्रस्तुत किया जाएगा।")
        })
        setContentView(r)
    }

    private fun meditationPage() {
        meditationTimer?.cancel()
        remainingMs = selectedMinutes * 60 * 1000L
        val r = root()
        r.addView(title("🧘 ध्यान साधना"))
        r.addView(card("शांत स्थान पर बैठें। रीढ़ सहज रूप से सीधी रखें, आँखें धीरे से बंद करें और श्वास को बिना जोर लगाए महसूस करें। विचार आएँ तो शांतिपूर्वक ध्यान वापस श्वास पर ले आएँ।"))
        r.addView(TextView(this).apply {
            text = "ध्यान की अवधि चुनें"; textSize = 18f; setTextColor(brown); gravity = Gravity.CENTER
            setPadding(8, 12, 8, 4)
        })
        val choices = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        listOf(5, 10, 15, 20).forEach { mins ->
            val b = Button(this).apply {
                text = "$mins मिनट"; textSize = 13f
                setOnClickListener {
                    meditationTimer?.cancel(); selectedMinutes = mins; remainingMs = mins * 60 * 1000L
                    updateTimerLabel();
                }
            }
            choices.addView(b, LinearLayout.LayoutParams(0, 52, 1f).apply { setMargins(2, 4, 2, 4) })
        }
        r.addView(choices)
        timerLabel = TextView(this).apply {
            textSize = 38f; setTextColor(saff); gravity = Gravity.CENTER; setPadding(8, 24, 8, 24)
        }
        r.addView(timerLabel)
        updateTimerLabel()
        r.addView(btn("▶ शुरू करें") { startMeditationTimer() })
        r.addView(btn("↻ फिर से शुरू करें") {
            meditationTimer?.cancel(); remainingMs = selectedMinutes * 60 * 1000L; updateTimerLabel()
        })
        r.addView(btn("← वापस") { meditationTimer?.cancel(); home() })
        setContentView(r)
    }

    private fun updateTimerLabel() {
        val totalSeconds = (remainingMs + 999) / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        timerLabel?.text = String.format("%02d:%02d", minutes, seconds)
    }

    private fun startMeditationTimer() {
        meditationTimer?.cancel()
        if (remainingMs <= 0L) remainingMs = selectedMinutes * 60 * 1000L
        meditationTimer = object : CountDownTimer(remainingMs, 1000) {
            override fun onTick(millisUntilFinished: Long) { remainingMs = millisUntilFinished; updateTimerLabel() }
            override fun onFinish() {
                remainingMs = 0; updateTimerLabel()
                Toast.makeText(this@MainActivity, "आपका ध्यान समय पूरा हुआ। शांति और कृतज्ञता के साथ आँखें खोलें।", Toast.LENGTH_LONG).show()
            }
        }.start()
    }

    private fun page(h: String, body: String) {
        val r = root(); r.addView(title(h))
        val sv = ScrollView(this); sv.addView(card(body))
        r.addView(sv, LinearLayout.LayoutParams(-1, 0, 1f))
        r.addView(btn("← वापस") { home() }); setContentView(r)
    }

    private fun title(s: String, x: Float = 28f) = TextView(this).apply {
        text = s; textSize = x; setTextColor(saff); gravity = Gravity.CENTER; setPadding(8, 10, 8, 14)
    }
}
