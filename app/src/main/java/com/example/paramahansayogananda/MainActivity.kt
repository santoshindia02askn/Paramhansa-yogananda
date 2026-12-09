package com.example.paramahansayogananda

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.widget.*

class MainActivity : Activity() {

    private val allChapters: List<ChapterItem> by lazy {
        GurusPart1Content.babajiChapters +
            GurusPart1Content.lahiriChapters +
            GurusPart2Content.yukteswarChapters +
            GurusPart2Content.yoganandaChapters +
            KriyaMeditationContent.kriyaChapters +
            KriyaMeditationContent.meditationChapters
    }

    private var currentTab = 0
    private var selectedGuruSection = SpiritualSection.BABAJI
    private var selectedKriyaMedSection = SpiritualSection.KRIYA
    private var selectedVectorCategory = "सभी (65)"
    private var searchQuery = ""

    private var activeChapter: ChapterItem? = null
    private var activeArtwork: VectorArtwork? = null

    private var meditationTimer: CountDownTimer? = null
    private var remainingMs = 15 * 60 * 1000L
    private var selectedMinutes = 15
    private var timerRunning = false
    private var timerLabel: TextView? = null

    private lateinit var rootContainer: LinearLayout
    private lateinit var contentContainer: FrameLayout
    private lateinit var navButtons: List<LinearLayout>

    private val prefs by lazy { getSharedPreferences("yogananda_app_prefs", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GitaQuotes.refreshFromInternet(this)

        rootContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF8EE"))
        }

        contentContainer = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        val bottomBar = buildBottomNavBar()
        rootContainer.addView(contentContainer)
        rootContainer.addView(bottomBar)
        setContentView(rootContainer)

        renderCurrentScreen()
    }

    override fun onBackPressed() {
        when {
            activeArtwork != null -> {
                activeArtwork = null
                renderCurrentScreen()
            }
            activeChapter != null -> {
                activeChapter = null
                renderCurrentScreen()
            }
            currentTab != 0 -> {
                currentTab = 0
                updateNavHighlight()
                renderCurrentScreen()
            }
            else -> super.onBackPressed()
        }
    }

    override fun onDestroy() {
        meditationTimer?.cancel()
        super.onDestroy()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun isRead(id: String): Boolean = prefs.getBoolean("read_$id", false)
    private fun toggleRead(id: String) {
        prefs.edit().putBoolean("read_$id", !isRead(id)).apply()
    }
    private fun isBookmarked(id: String): Boolean = prefs.getBoolean("bm_$id", false)
    private fun toggleBookmark(id: String) {
        prefs.edit().putBoolean("bm_$id", !isBookmarked(id)).apply()
    }
    private fun readCount(): Int = allChapters.count { isRead(it.id) }

    private fun gradientCard(c1: String, c2: String, radiusDp: Int = 18): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.parseColor(c1), Color.parseColor(c2))
        ).apply {
            cornerRadius = dp(radiusDp).toFloat()
        }
    }

    private fun solidCard(bgHex: String, strokeHex: String? = null, radiusDp: Int = 16): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.parseColor(bgHex))
            cornerRadius = dp(radiusDp).toFloat()
            if (strokeHex != null) setStroke(dp(1), Color.parseColor(strokeHex))
        }
    }

    private fun createSvgWebView(svgXml: String, heightDp: Int): WebView {
        return WebView(this).apply {
            setBackgroundColor(Color.TRANSPARENT)
            settings.javaScriptEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(heightDp)
            )
            val html = "<html><body style='margin:0;padding:0;background:transparent;display:flex;justify-content:center;align-items:center;'>$svgXml</body></html>"
            loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
        }
    }

    private fun buildBottomNavBar(): LinearLayout {
        val items = listOf(
            "मुखपृष्ठ" to "ॐ",
            "गुरु-परंपरा" to "गुरु",
            "क्रिया व ध्यान" to "ध्यान",
            "गीता व चिंतन" to "गीता",
            "वेक्टर चित्र" to "चित्र"
        )
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#1A237E"))
            setPadding(dp(4), dp(8), dp(4), dp(8))
            elevation = dp(8).toFloat()
        }
        val list = mutableListOf<LinearLayout>()
        items.forEachIndexed { idx, pair ->
            val btn = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                setPadding(dp(4), dp(6), dp(4), dp(6))
                val iconTv = TextView(this@MainActivity).apply {
                    text = pair.second
                    textSize = 13f
                    setTypeface(null, Typeface.BOLD)
                    gravity = Gravity.CENTER
                }
                val labelTv = TextView(this@MainActivity).apply {
                    text = pair.first
                    textSize = 10f
                    gravity = Gravity.CENTER
                    setPadding(0, dp(2), 0, 0)
                }
                addView(iconTv)
                addView(labelTv)
                setOnClickListener {
                    activeChapter = null
                    activeArtwork = null
                    currentTab = idx
                    updateNavHighlight()
                    renderCurrentScreen()
                }
            }
            list.add(btn)
            bar.addView(btn)
        }
        navButtons = list
        updateNavHighlight()
        return bar
    }

    private fun updateNavHighlight() {
        navButtons.forEachIndexed { idx, btn ->
            val active = idx == currentTab
            btn.background = if (active) solidCard("#E65100", "#FFD54F", 12) else null
            for (i in 0 until btn.childCount) {
                val tv = btn.getChildAt(i) as TextView
                tv.setTextColor(if (active) Color.WHITE else Color.parseColor("#C5CAE9"))
            }
        }
    }

    private fun renderCurrentScreen() {
        contentContainer.removeAllViews()
        val ch = activeChapter
        val art = activeArtwork
        when {
            art != null -> contentContainer.addView(buildArtworkFullView(art))
            ch != null -> contentContainer.addView(buildChapterReaderView(ch))
            currentTab == 0 -> contentContainer.addView(buildHomeScreen())
            currentTab == 1 -> contentContainer.addView(buildGurusScreen())
            currentTab == 2 -> contentContainer.addView(buildKriyaMeditationScreen())
            currentTab == 3 -> contentContainer.addView(buildGitaReflectionsScreen())
            currentTab == 4 -> contentContainer.addView(buildVectorGalleryScreen())
        }
    }

    private fun buildHomeScreen(): ScrollView {
        val scroll = ScrollView(this)
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(24))
        }

        // Hero Banner
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = gradientCard("#E65100", "#4A148C", 20)
            setPadding(dp(16), dp(18), dp(16), dp(18))
        }
        val emblem = ImageView(this).apply {
            setImageResource(R.drawable.vec_sacred_om_lotus)
            layoutParams = LinearLayout.LayoutParams(dp(64), dp(64))
        }
        val heroTextCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), 0, 0, 0)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            addView(TextView(this@MainActivity).apply {
                text = "परमहंस योगानंद एवं क्रिया योग"
                textSize = 19f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
            })
            addView(TextView(this@MainActivity).apply {
                text = "4 महान गुरु • 125 अध्याय • 65 रंगीन वेक्टर चित्र"
                textSize = 12f
                setTextColor(Color.parseColor("#FFE082"))
                setPadding(0, dp(4), 0, dp(6))
            })
            addView(TextView(this@MainActivity).apply {
                text = "अध्ययन प्रगति: ${readCount()} / ${allChapters.size} अध्याय पूर्ण"
                textSize = 12f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
                background = solidCard("#33FFFFFF", null, 10)
                setPadding(dp(10), dp(4), dp(10), dp(4))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            })
        }
        hero.addView(emblem)
        hero.addView(heroTextCol)
        col.addView(hero)

        // Today's Gita Shloka Card
        val quote = GitaQuotes.todayQuote(this)
        col.addView(sectionHeader("आज का भगवद्गीता श्लोक", "#1A237E"))
        val gitaCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = solidCard("#FFFFFF", "#FFD54F", 16)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            addView(TextView(this@MainActivity).apply {
                text = quote.reference
                textSize = 12f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#E65100"))
            })
            addView(TextView(this@MainActivity).apply {
                text = quote.verse
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#1A237E"))
                setPadding(0, dp(6), 0, dp(6))
            })
            addView(TextView(this@MainActivity).apply {
                text = quote.meaning
                textSize = 13.5f
                setTextColor(Color.parseColor("#211A14"))
            })
            addView(TextView(this@MainActivity).apply {
                text = quote.message
                textSize = 12.5f
                setTextColor(Color.parseColor("#00695C"))
                setPadding(0, dp(8), 0, 0)
            })
        }
        col.addView(gitaCard)

        // Daily Reflection Card
        val ref = GitaQuotes.todayReflection()
        col.addView(sectionHeader("दैनिक आध्यात्मिक चिंतन", "#6A1B9A"))
        val refCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = gradientCard("#4A148C", "#AD1457", 16)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            addView(TextView(this@MainActivity).apply {
                text = "चिंतन #${ref.dayNumber}: ${ref.title}"
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#FFD54F"))
            })
            addView(TextView(this@MainActivity).apply {
                text = "“${ref.quote}”"
                textSize = 13.5f
                setTypeface(null, Typeface.ITALIC)
                setTextColor(Color.WHITE)
                setPadding(0, dp(6), 0, dp(6))
            })
            addView(TextView(this@MainActivity).apply {
                text = "${ref.reflection}\n\nअभ्यास: ${ref.practice}"
                textSize = 13f
                setTextColor(Color.parseColor("#F8BBD0"))
            })
        }
        col.addView(refCard)

        // All 6 Sections Quick Cards (80 + 20 + 25 = 125 Chapters)
        col.addView(sectionHeader("संपूर्ण 125 अध्यायों का ढाँचा", "#E65100"))
        SpiritualSection.values().forEach { sec ->
            val secChapters = allChapters.filter { it.section == sec }
            val done = secChapters.count { isRead(it.id) }
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = solidCard("#FFFFFF", sec.colorHex, 14)
                setPadding(dp(14), dp(12), dp(14), dp(12))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, dp(6), 0, dp(6)) }
                setOnClickListener {
                    if (sec == SpiritualSection.KRIYA || sec == SpiritualSection.MEDITATION) {
                        selectedKriyaMedSection = sec
                        currentTab = 2
                    } else {
                        selectedGuruSection = sec
                        currentTab = 1
                    }
                    updateNavHighlight()
                    renderCurrentScreen()
                }
                addView(TextView(this@MainActivity).apply {
                    text = sec.badgeText
                    textSize = 11f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.WHITE)
                    background = solidCard(sec.colorHex, null, 10)
                    setPadding(dp(10), dp(8), dp(10), dp(8))
                    gravity = Gravity.CENTER
                })
                addView(LinearLayout(this@MainActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(12), 0, 0, 0)
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    addView(TextView(this@MainActivity).apply {
                        text = sec.titleHi
                        textSize = 15.5f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(Color.parseColor("#211A14"))
                    })
                    addView(TextView(this@MainActivity).apply {
                        text = "${sec.subtitleHi} • पूर्ण: $done/${secChapters.size}"
                        textSize = 12f
                        setTextColor(Color.parseColor("#6D5D4E"))
                    })
                })
                addView(TextView(this@MainActivity).apply {
                    text = "खोलें ›"
                    textSize = 13f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.parseColor(sec.colorHex))
                })
            }
            col.addView(card)
        }

        // Featured Vector Artwork Preview
        col.addView(sectionHeader("दिव्य वेक्टर वॉलपेपर गैलरी (65 चित्र)", "#00695C"))
        val art = VectorGallery.artworks.first()
        val artPreview = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = solidCard("#FFFFFF", "#00695C", 16)
            setPadding(dp(12), dp(12), dp(12), dp(12))
            addView(createSvgWebView(art.svgXml, 220))
            addView(Button(this@MainActivity).apply {
                text = "सभी 65 रंगीन वेक्टर वॉलपेपर देखें"
                setTextColor(Color.WHITE)
                background = gradientCard("#00695C", "#1A237E", 12)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, dp(10), 0, 0) }
                setOnClickListener {
                    currentTab = 4
                    updateNavHighlight()
                    renderCurrentScreen()
                }
            })
        }
        col.addView(artPreview)

        scroll.addView(col)
        return scroll
    }

    private fun buildGurusScreen(): ScrollView {
        val scroll = ScrollView(this)
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(24))
        }

        val gurus = listOf(
            SpiritualSection.BABAJI,
            SpiritualSection.LAHIRI,
            SpiritualSection.YUKTESWAR,
            SpiritualSection.YOGANANDA
        )

        col.addView(TextView(this).apply {
            text = "महान गुरु-परंपरा (80 अध्याय)"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#1A237E"))
        })
        col.addView(TextView(this).apply {
            text = "प्रत्येक गुरु के 20 विस्तृत आध्यात्मिक अध्याय चुनें"
            textSize = 13f
            setTextColor(Color.parseColor("#6D5D4E"))
            setPadding(0, dp(2), 0, dp(12))
        })

        // Horizontal Guru Selector Chips
        val chipRow = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val chipInner = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        gurus.forEach { guru ->
            val selected = guru == selectedGuruSection
            val chip = TextView(this).apply {
                text = guru.titleHi
                textSize = 13.5f
                setTypeface(null, Typeface.BOLD)
                setTextColor(if (selected) Color.WHITE else Color.parseColor(guru.colorHex))
                background = if (selected) solidCard(guru.colorHex, null, 20) else solidCard("#FFFFFF", guru.colorHex, 20)
                setPadding(dp(14), dp(8), dp(14), dp(8))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, dp(8), 0) }
                setOnClickListener {
                    selectedGuruSection = guru
                    renderCurrentScreen()
                }
            }
            chipInner.addView(chip)
        }
        chipRow.addView(chipInner)
        col.addView(chipRow)

        // Selected Guru Banner
        val banner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = gradientCard(selectedGuruSection.colorHex, "#1A237E", 16)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(12), 0, dp(12)) }
            addView(TextView(this@MainActivity).apply {
                text = selectedGuruSection.titleHi
                textSize = 18f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
            })
            addView(TextView(this@MainActivity).apply {
                text = selectedGuruSection.subtitleHi
                textSize = 13f
                setTextColor(Color.parseColor(selectedGuruSection.accentHex))
                setPadding(0, dp(4), 0, 0)
            })
        }
        col.addView(banner)

        // 20 Chapters List
        val chapters = allChapters.filter { it.section == selectedGuruSection }
        chapters.forEach { ch -> col.addView(buildChapterRowCard(ch)) }

        scroll.addView(col)
        return scroll
    }

    private fun buildKriyaMeditationScreen(): ScrollView {
        val scroll = ScrollView(this)
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(24))
        }

        // Top Chakra Header + Timer
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = gradientCard("#AD1457", "#2E7D32", 18)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            addView(ImageView(this@MainActivity).apply {
                setImageResource(R.drawable.vec_kriya_chakra)
                layoutParams = LinearLayout.LayoutParams(dp(56), dp(56))
            })
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), 0, 0, 0)
                addView(TextView(this@MainActivity).apply {
                    text = "क्रिया योग (20) एवं ध्यान साधना (25)"
                    textSize = 16.5f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.WHITE)
                })
                addView(TextView(this@MainActivity).apply {
                    text = "कुल 45 प्रायोगिक विषय + ध्यान टाइमर"
                    textSize = 12f
                    setTextColor(Color.parseColor("#FFE082"))
                })
            })
        }
        col.addView(header)

        // Compact Meditation Timer Card
        col.addView(buildMeditationTimerCard())

        // Search across all 125 chapters
        val searchBox = EditText(this).apply {
            hint = "सभी 125 अध्यायों में खोजें..."
            setText(searchQuery)
            background = solidCard("#FFFFFF", "#E65100", 12)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(10), 0, dp(10)) }
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    searchQuery = s?.toString() ?: ""
                }
                override fun afterTextChanged(s: Editable?) {
                    // Refresh list only via button or when cleared to avoid losing focus while typing
                }
            })
        }
        val searchRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        searchBox.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        val goBtn = Button(this).apply {
            text = "खोजें"
            setTextColor(Color.WHITE)
            background = solidCard("#E65100", null, 10)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setOnClickListener { renderCurrentScreen() }
        }
        searchRow.addView(searchBox)
        searchRow.addView(Space(this).apply { layoutParams = LinearLayout.LayoutParams(dp(8), 1) })
        searchRow.addView(goBtn)
        col.addView(searchRow)

        if (searchQuery.isNotBlank()) {
            val matches = allChapters.filter {
                it.title.contains(searchQuery, true) ||
                    it.subtitle.contains(searchQuery, true) ||
                    it.content.contains(searchQuery, true)
            }
            col.addView(sectionHeader("खोज परिणाम (${matches.size})", "#E65100"))
            matches.forEach { col.addView(buildChapterRowCard(it)) }
        } else {
            // Section Switcher: Kriya (20) vs Meditation (25)
            val switchRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, dp(8), 0, dp(10)) }
            }
            listOf(SpiritualSection.KRIYA, SpiritualSection.MEDITATION).forEach { sec ->
                val sel = sec == selectedKriyaMedSection
                val b = Button(this).apply {
                    text = if (sec == SpiritualSection.KRIYA) "क्रिया योग (20)" else "ध्यान साधना (25)"
                    setTextColor(if (sel) Color.WHITE else Color.parseColor(sec.colorHex))
                    background = if (sel) solidCard(sec.colorHex, null, 12) else solidCard("#FFFFFF", sec.colorHex, 12)
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                        setMargins(dp(4), 0, dp(4), 0)
                    }
                    setOnClickListener {
                        selectedKriyaMedSection = sec
                        renderCurrentScreen()
                    }
                }
                switchRow.addView(b)
            }
            col.addView(switchRow)

            val list = allChapters.filter { it.section == selectedKriyaMedSection }
            list.forEach { col.addView(buildChapterRowCard(it)) }
        }

        scroll.addView(col)
        return scroll
    }

    private fun buildMeditationTimerCard(): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = solidCard("#FFFFFF", "#2E7D32", 16)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(10), 0, dp(4)) }
        }
        val tv = TextView(this).apply {
            text = formatTime(remainingMs)
            textSize = 26f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#2E7D32"))
            gravity = Gravity.CENTER
        }
        timerLabel = tv
        card.addView(TextView(this).apply {
            text = "दैनिक ध्यान टाइमर"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#1A237E"))
            gravity = Gravity.CENTER
        })
        card.addView(tv)

        val btnRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, 0)
        }
        listOf(5, 15, 25).forEach { mins ->
            btnRow.addView(Button(this).apply {
                text = "${mins} मि"
                textSize = 12f
                setTextColor(if (selectedMinutes == mins) Color.WHITE else Color.parseColor("#2E7D32"))
                background = if (selectedMinutes == mins) solidCard("#2E7D32", null, 10) else solidCard("#E8F5E9", "#2E7D32", 10)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    dp(36)
                ).apply { setMargins(dp(4), 0, dp(4), 0) }
                setOnClickListener {
                    meditationTimer?.cancel()
                    timerRunning = false
                    selectedMinutes = mins
                    remainingMs = mins * 60 * 1000L
                    tv.text = formatTime(remainingMs)
                }
            })
        }
        btnRow.addView(Button(this).apply {
            text = if (timerRunning) "रोकें" else "प्रारंभ"
            textSize = 12f
            setTextColor(Color.WHITE)
            background = solidCard("#E65100", null, 10)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                dp(36)
            ).apply { setMargins(dp(6), 0, 0, 0) }
            setOnClickListener {
                if (timerRunning) {
                    meditationTimer?.cancel()
                    timerRunning = false
                    text = "प्रारंभ"
                } else {
                    timerRunning = true
                    text = "रोकें"
                    meditationTimer = object : CountDownTimer(remainingMs, 1000) {
                        override fun onTick(millisUntilFinished: Long) {
                            remainingMs = millisUntilFinished
                            tv.text = formatTime(millisUntilFinished)
                        }
                        override fun onFinish() {
                            timerRunning = false
                            remainingMs = selectedMinutes * 60 * 1000L
                            tv.text = "ॐ शांति पूर्ण!"
                            Toast.makeText(this@MainActivity, "आपका ध्यान सत्र पूर्ण हुआ। ॐ शांति!", Toast.LENGTH_LONG).show()
                        }
                    }.start()
                }
            }
        })
        card.addView(btnRow)
        return card
    }

    private fun formatTime(ms: Long): String {
        val totalSec = ms / 1000
        val m = totalSec / 60
        val s = totalSec % 60
        return String.format("%02d:%02d", m, s)
    }

    private fun buildGitaReflectionsScreen(): ScrollView {
        val scroll = ScrollView(this)
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(24))
        }

        col.addView(TextView(this).apply {
            text = "श्रीमद्भगवद्गीता एवं दैनिक चिंतन"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#1A237E"))
        })
        col.addView(TextView(this).apply {
            text = "प्रमुख गीता श्लोक, हिंदी अर्थ और योगानंद जी का आध्यात्मिक संदेश"
            textSize = 13f
            setTextColor(Color.parseColor("#6D5D4E"))
            setPadding(0, dp(2), 0, dp(10))
        })

        GitaQuotes.allBuiltInQuotes.forEach { q ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = solidCard("#FFFFFF", "#FFD54F", 16)
                setPadding(dp(14), dp(12), dp(14), dp(12))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, dp(6), 0, dp(6)) }
                addView(TextView(this@MainActivity).apply {
                    text = q.reference
                    textSize = 12f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.parseColor("#E65100"))
                })
                addView(TextView(this@MainActivity).apply {
                    text = q.verse
                    textSize = 14.5f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.parseColor("#1A237E"))
                    setPadding(0, dp(6), 0, dp(6))
                })
                addView(TextView(this@MainActivity).apply {
                    text = q.meaning
                    textSize = 13f
                    setTextColor(Color.parseColor("#211A14"))
                })
                addView(TextView(this@MainActivity).apply {
                    text = q.message
                    textSize = 12.5f
                    setTextColor(Color.parseColor("#00695C"))
                    setPadding(0, dp(6), 0, 0)
                })
            }
            col.addView(card)
        }

        col.addView(sectionHeader("दैनिक आध्यात्मिक चिंतन (14 सूत्र)", "#4A148C"))
        GitaQuotes.dailyReflections.forEach { r ->
            val rCard = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = solidCard("#FFFFFF", "#6A1B9A", 14)
                setPadding(dp(14), dp(12), dp(14), dp(12))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, dp(5), 0, dp(5)) }
                addView(TextView(this@MainActivity).apply {
                    text = "दिवस ${r.dayNumber} • ${r.title}"
                    textSize = 14.5f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.parseColor("#4A148C"))
                })
                addView(TextView(this@MainActivity).apply {
                    text = "“${r.quote}”"
                    textSize = 13f
                    setTypeface(null, Typeface.ITALIC)
                    setTextColor(Color.parseColor("#C2185B"))
                    setPadding(0, dp(4), 0, dp(4))
                })
                addView(TextView(this@MainActivity).apply {
                    text = "${r.reflection}\n• अभ्यास: ${r.practice}"
                    textSize = 13f
                    setTextColor(Color.parseColor("#211A14"))
                })
            }
            col.addView(rCard)
        }

        scroll.addView(col)
        return scroll
    }

    private fun buildVectorGalleryScreen(): ScrollView {
        val scroll = ScrollView(this)
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(24))
        }

        col.addView(TextView(this).apply {
            text = "65 रंगीन वेक्टर वॉलपेपर व चित्र"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#1A237E"))
        })
        col.addView(TextView(this).apply {
            text = "मौलिक SVG वेक्टर कलाकृतियाँ — पूर्ण स्क्रीन देखने के लिए किसी भी चित्र पर टैप करें"
            textSize = 12.5f
            setTextColor(Color.parseColor("#6D5D4E"))
            setPadding(0, dp(2), 0, dp(10))
        })

        // Category filter chips
        val chipRow = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val chipInner = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        VectorGallery.categories.forEach { cat ->
            val sel = cat == selectedVectorCategory
            chipInner.addView(TextView(this).apply {
                text = cat
                textSize = 12.5f
                setTypeface(null, Typeface.BOLD)
                setTextColor(if (sel) Color.WHITE else Color.parseColor("#00695C"))
                background = if (sel) solidCard("#00695C", null, 18) else solidCard("#FFFFFF", "#00695C", 18)
                setPadding(dp(12), dp(7), dp(12), dp(7))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, dp(8), 0) }
                setOnClickListener {
                    selectedVectorCategory = cat
                    renderCurrentScreen()
                }
            })
        }
        chipRow.addView(chipInner)
        col.addView(chipRow)
        col.addView(Space(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(10)) })

        val filtered = if (selectedVectorCategory.startsWith("सभी")) {
            VectorGallery.artworks
        } else {
            VectorGallery.artworks.filter { it.category == selectedVectorCategory }
        }

        // 2-Column Grid of Real SVG Vector Graphics
        filtered.chunked(2).forEach { pair ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, dp(5), 0, dp(5)) }
            }
            pair.forEach { art ->
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = solidCard("#FFFFFF", art.primaryColor, 14)
                    setPadding(dp(8), dp(8), dp(8), dp(8))
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                        setMargins(dp(4), 0, dp(4), 0)
                    }
                    addView(createSvgWebView(art.svgXml, 190))
                    addView(TextView(this@MainActivity).apply {
                        text = "#${art.id} • ${art.title}"
                        textSize = 12f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(Color.parseColor("#211A14"))
                        setPadding(dp(4), dp(6), dp(4), dp(2))
                    })
                    addView(Button(this@MainActivity).apply {
                        text = "पूर्ण दृश्य"
                        textSize = 11.5f
                        setTextColor(Color.WHITE)
                        background = solidCard(art.primaryColor, null, 8)
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            dp(34)
                        ).apply { setMargins(0, dp(4), 0, 0) }
                        setOnClickListener {
                            activeArtwork = art
                            renderCurrentScreen()
                        }
                    })
                }
                row.addView(card)
            }
            if (pair.size == 1) {
                row.addView(Space(this).apply { layoutParams = LinearLayout.LayoutParams(0, 1, 1f) })
            }
            col.addView(row)
        }

        scroll.addView(col)
        return scroll
    }

    private fun buildArtworkFullView(art: VectorArtwork): ScrollView {
        val scroll = ScrollView(this)
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(24))
        }
        col.addView(Button(this).apply {
            text = "‹ गैलरी पर वापस जाएं"
            setTextColor(Color.WHITE)
            background = solidCard("#1A237E", null, 10)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setOnClickListener {
                activeArtwork = null
                renderCurrentScreen()
            }
        })
        col.addView(Space(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(12)) })
        col.addView(createSvgWebView(art.svgXml, 420))
        col.addView(TextView(this).apply {
            text = "#${art.id} • ${art.title}"
            textSize = 19f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#1A237E"))
            setPadding(0, dp(12), 0, dp(4))
        })
        col.addView(TextView(this).apply {
            text = "श्रेणी: ${art.category}\n${art.description}"
            textSize = 13.5f
            setTextColor(Color.parseColor("#211A14"))
        })

        val navRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(14), 0, 0)
        }
        val idx = VectorGallery.artworks.indexOfFirst { it.id == art.id }
        navRow.addView(Button(this).apply {
            text = "‹ पिछला चित्र"
            isEnabled = idx > 0
            setTextColor(Color.WHITE)
            background = solidCard(if (idx > 0) "#E65100" else "#BDBDBD", null, 10)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(0, 0, dp(6), 0)
            }
            setOnClickListener {
                if (idx > 0) {
                    activeArtwork = VectorGallery.artworks[idx - 1]
                    renderCurrentScreen()
                }
            }
        })
        navRow.addView(Button(this).apply {
            text = "अगला चित्र ›"
            isEnabled = idx < VectorGallery.artworks.size - 1
            setTextColor(Color.WHITE)
            background = solidCard(if (idx < VectorGallery.artworks.size - 1) "#00695C" else "#BDBDBD", null, 10)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(dp(6), 0, 0, 0)
            }
            setOnClickListener {
                if (idx < VectorGallery.artworks.size - 1) {
                    activeArtwork = VectorGallery.artworks[idx + 1]
                    renderCurrentScreen()
                }
            }
        })
        col.addView(navRow)

        scroll.addView(col)
        return scroll
    }

    private fun buildChapterRowCard(ch: ChapterItem): LinearLayout {
        val done = isRead(ch.id)
        val bm = isBookmarked(ch.id)
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = solidCard("#FFFFFF", if (done) "#2E7D32" else ch.section.colorHex, 14)
            setPadding(dp(12), dp(12), dp(12), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(5), 0, dp(5)) }
            setOnClickListener {
                activeChapter = ch
                renderCurrentScreen()
            }
            addView(TextView(this@MainActivity).apply {
                text = "${ch.number}"
                textSize = 14f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                background = solidCard(if (done) "#2E7D32" else ch.section.colorHex, null, 20)
                layoutParams = LinearLayout.LayoutParams(dp(36), dp(36))
            })
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), 0, dp(8), 0)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                addView(TextView(this@MainActivity).apply {
                    text = ch.title + if (bm) " ★" else ""
                    textSize = 14.5f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.parseColor("#211A14"))
                })
                addView(TextView(this@MainActivity).apply {
                    text = "${ch.subtitle} • ${ch.readMinutes} मि" + if (done) " • ✓ पूर्ण" else ""
                    textSize = 12f
                    setTextColor(Color.parseColor("#6D5D4E"))
                })
            })
            addView(TextView(this@MainActivity).apply {
                text = "पढ़ें ›"
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor(ch.section.colorHex))
            })
        }
    }

    private fun buildChapterReaderView(ch: ChapterItem): ScrollView {
        val scroll = ScrollView(this)
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(24))
        }

        // Top Bar
        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        topRow.addView(Button(this).apply {
            text = "‹ वापस"
            setTextColor(Color.WHITE)
            background = solidCard("#1A237E", null, 10)
            setOnClickListener {
                activeChapter = null
                renderCurrentScreen()
            }
        })
        topRow.addView(Space(this).apply { layoutParams = LinearLayout.LayoutParams(0, 1, 1f) })
        topRow.addView(Button(this).apply {
            text = if (isBookmarked(ch.id)) "★ बुकमार्क" else "☆ बुकमार्क"
            setTextColor(Color.WHITE)
            background = solidCard("#C2185B", null, 10)
            setOnClickListener {
                toggleBookmark(ch.id)
                renderCurrentScreen()
            }
        })
        col.addView(topRow)
        col.addView(Space(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(10)) })

        // Decorative SVG Header Banner
        val bannerSvg = VectorGallery.getHeaderBannerSvg(ch.vectorId, "${ch.section.titleHi} • अध्याय ${ch.number}")
        col.addView(createSvgWebView(bannerSvg, 120))

        col.addView(TextView(this).apply {
            text = ch.title
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#1A237E"))
            setPadding(0, dp(12), 0, dp(4))
        })
        col.addView(TextView(this).apply {
            text = "${ch.subtitle} • पठन समय: ${ch.readMinutes} मिनट"
            textSize = 12.5f
            setTextColor(Color.parseColor("#E65100"))
            setPadding(0, 0, 0, dp(12))
        })

        // Main Reading Card
        val bodyCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = solidCard("#FFFFFF", "#FFD54F", 16)
            setPadding(dp(16), dp(16), dp(16), dp(16))
            addView(TextView(this@MainActivity).apply {
                text = ch.content
                textSize = 15.5f
                setLineSpacing(dp(4).toFloat(), 1.15f)
                setTextColor(Color.parseColor("#211A14"))
            })
        }
        col.addView(bodyCard)

        // Sadhana Tip Card
        val tipCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = gradientCard("#00695C", "#2E7D32", 14)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(12), 0, dp(12)) }
            addView(TextView(this@MainActivity).apply {
                text = "आज का साधना अभ्यास"
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#FFE082"))
            })
            addView(TextView(this@MainActivity).apply {
                text = ch.sadhanaTip
                textSize = 14f
                setTextColor(Color.WHITE)
                setPadding(0, dp(4), 0, 0)
            })
        }
        col.addView(tipCard)

        // Mark as Read button
        col.addView(Button(this).apply {
            val done = isRead(ch.id)
            text = if (done) "✓ पढ़ा हुआ चिह्नित (बदलें)" else "पढ़ा हुआ चिह्नित करें ✓"
            setTextColor(Color.WHITE)
            background = solidCard(if (done) "#2E7D32" else "#E65100", null, 12)
            setOnClickListener {
                toggleRead(ch.id)
                renderCurrentScreen()
            }
        })

        // Prev / Next Chapter Navigation across all 125 chapters
        val idx = allChapters.indexOfFirst { it.id == ch.id }
        val navRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(10), 0, 0)
        }
        navRow.addView(Button(this).apply {
            text = "‹ पिछला अध्याय"
            isEnabled = idx > 0
            setTextColor(Color.WHITE)
            background = solidCard(if (idx > 0) "#4A148C" else "#BDBDBD", null, 10)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(0, 0, dp(6), 0)
            }
            setOnClickListener {
                if (idx > 0) {
                    activeChapter = allChapters[idx - 1]
                    renderCurrentScreen()
                }
            }
        })
        navRow.addView(Button(this).apply {
            text = "अगला अध्याय ›"
            isEnabled = idx < allChapters.size - 1
            setTextColor(Color.WHITE)
            background = solidCard(if (idx < allChapters.size - 1) "#1A237E" else "#BDBDBD", null, 10)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(dp(6), 0, 0, 0)
            }
            setOnClickListener {
                if (idx < allChapters.size - 1) {
                    activeChapter = allChapters[idx + 1]
                    renderCurrentScreen()
                }
            }
        })
        col.addView(navRow)

        scroll.addView(col)
        return scroll
    }

    private fun sectionHeader(title: String, colorHex: String): TextView {
        return TextView(this).apply {
            text = title
            textSize = 16.5f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(colorHex))
            setPadding(0, dp(16), 0, dp(8))
        }
    }
}
