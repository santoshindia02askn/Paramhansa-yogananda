package com.example.paramahansayogananda

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private enum class ScreenMode {
        HOME,
        SECTION_LIST,
        READER
    }

    private var currentScreen = ScreenMode.HOME
    private var selectedCategory: SectionCategory? = null
    private var selectedGuruFilter: GuruId? = null
    private var selectedItem: SpiritualItem? = null

    private lateinit var rootScroll: ScrollView
    private lateinit var mainContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTheme(R.style.Theme_ParamahansaLight)
        DailyQuoteNotifications.createChannel(this)
        DailyQuoteNotifications.scheduleDaily(this)

        rootScroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#FAF7F0"))
            isFillViewport = true
        }
        mainContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(24))
            setBackgroundColor(Color.parseColor("#FAF7F0"))
        }
        rootScroll.addView(
            mainContainer,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
        setContentView(rootScroll)
        renderCurrentScreen()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        when (currentScreen) {
            ScreenMode.READER -> {
                currentScreen = ScreenMode.SECTION_LIST
                selectedItem = null
                renderCurrentScreen()
            }
            ScreenMode.SECTION_LIST -> {
                currentScreen = ScreenMode.HOME
                selectedCategory = null
                selectedGuruFilter = null
                renderCurrentScreen()
            }
            ScreenMode.HOME -> {
                @Suppress("DEPRECATION")
                super.onBackPressed()
            }
        }
    }

    private fun renderCurrentScreen() {
        mainContainer.removeAllViews()
        when (currentScreen) {
            ScreenMode.HOME -> renderHomeScreen()
            ScreenMode.SECTION_LIST -> renderSectionListScreen()
            ScreenMode.READER -> renderReaderScreen()
        }
        rootScroll.scrollTo(0, 0)
    }

    private fun renderHomeScreen() {
        // शीर्ष लोगो कार्ड — परमहंस योगानंद जी का फ़ोटो
        val headerCard = createLightCard("#FFFFFF", "#D8CBB0")
        val headerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val logoView = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(76), dp(88)).apply {
                rightMargin = dp(12)
            }
            scaleType = ImageView.ScaleType.FIT_CENTER
            setImageDrawable(VectorGallery.getAppLogoDrawable(this@MainActivity))
        }

        val titleCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        titleCol.addView(TextView(this).apply {
            text = "परमहंस योगानंद साधना"
            textSize = 19f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.parseColor("#221E1A"))
        })
        titleCol.addView(TextView(this).apply {
            text = "गुरु परंपरा • क्रिया योग • ध्यान साधना • गीता"
            textSize = 12f
            setTextColor(Color.parseColor("#5A5248"))
            setPadding(0, dp(4), 0, 0)
        })

        headerRow.addView(logoView)
        headerRow.addView(titleCol)
        headerCard.addView(headerRow)
        mainContainer.addView(headerCard)

        // बॉक्स-टाइप आइकॉन: चारों गुरुओं के बॉक्स (उन्हीं गुरुओं के फ़ोटो के साथ)
        mainContainer.addView(sectionHeading("चारों गुरु (बॉक्स आइकॉन)"))
        val guruGrid = GridLayout(this).apply {
            columnCount = 2
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        GuruId.entries.forEach { guru ->
            val box = createBoxIconCard(
                title = guru.displayName,
                subtitle = "न्यूनतम 10 पेज / खंड",
                imageDrawable = VectorGallery.getGuruDrawable(this, guru)
            ) {
                selectedCategory = SectionCategory.GURUS
                selectedGuruFilter = guru
                currentScreen = ScreenMode.SECTION_LIST
                renderCurrentScreen()
            }
            val params = GridLayout.LayoutParams().apply {
                width = 0
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(dp(5), dp(5), dp(5), dp(5))
            }
            guruGrid.addView(box, params)
        }
        mainContainer.addView(guruGrid)

        // बॉक्स-टाइप आइकॉन: मुख्य सेक्शन
        mainContainer.addView(sectionHeading("मुख्य सेक्शन (बॉक्स आइकॉन)"))
        val sectionGrid = GridLayout(this).apply {
            columnCount = 2
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val mainBoxes = listOf(
            Triple(
                "चारों गुरु (सभी खंड)",
                "20-पेज रूपरेखा • ≥10 पेज",
                SectionCategory.GURUS
            ),
            Triple(
                "क्रिया योग",
                "25 पेज परिचय + 20 विषय (≥10 पेज)",
                SectionCategory.KRIYA_YOGA
            ),
            Triple(
                "ध्यान साधना",
                "25 विषय • प्रत्येक ≥10 पेज",
                SectionCategory.MEDITATION
            ),
            Triple(
                "गीता के 18 अध्याय",
                "मूल गीता • प्रत्येक 9–10 पेज",
                SectionCategory.GITA_CHAPTERS
            )
        )

        mainBoxes.forEach { (title, sub, category) ->
            val box = createBoxIconCard(
                title = title,
                subtitle = sub,
                imageDrawable = VectorGallery.getAppLogoDrawable(this)
            ) {
                selectedCategory = category
                selectedGuruFilter = null
                currentScreen = ScreenMode.SECTION_LIST
                renderCurrentScreen()
            }
            val params = GridLayout.LayoutParams().apply {
                width = 0
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(dp(5), dp(5), dp(5), dp(5))
            }
            sectionGrid.addView(box, params)
        }
        mainContainer.addView(sectionGrid)

        // दैनिक ऑनलाइन गीता श्लोक व दैनिक साधना अभ्यास (सुबह 7:00 बजे के बाद ऑनलाइन, बिना स्थायी सेव किए)
        mainContainer.addView(sectionHeading("दैनिक ऑनलाइन (सुबह 7:00 बजे • बिना सेव किए)"))
        val dailyItem = GitaQuotes.today(this)
        val dailyCard = createLightCard("#FFFFFF", "#D8CBB0")
        dailyCard.addView(TextView(this).apply {
            text = dailyItem.reference
            textSize = 15f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.parseColor("#8B5E2B"))
        })
        dailyCard.addView(TextView(this).apply {
            text = dailyItem.verse
            textSize = 14f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.parseColor("#221E1A"))
            setPadding(0, dp(6), 0, dp(6))
        })
        dailyCard.addView(TextView(this).apply {
            text = dailyItem.meaning
            textSize = 13f
            setTextColor(Color.parseColor("#221E1A"))
        })
        dailyCard.addView(TextView(this).apply {
            text = "\n${dailyItem.sadhanaPracticeTitle}\n${dailyItem.sadhanaPracticeDetails}"
            textSize = 13f
            setTextColor(Color.parseColor("#5A5248"))
        })
        mainContainer.addView(dailyCard)
    }

    private fun renderSectionListScreen() {
        val category = selectedCategory ?: SectionCategory.GURUS
        val headerTitle = selectedGuruFilter?.displayName ?: category.title

        val topCard = createLightCard("#F7EFE2", "#D8CBB0")
        topCard.addView(TextView(this).apply {
            text = headerTitle
            textSize = 18f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.parseColor("#221E1A"))
        })
        topCard.addView(TextView(this).apply {
            text = "${category.subtitle}  •  वापसी के लिए मोबाइल Back बटन दबाएं"
            textSize = 12f
            setTextColor(Color.parseColor("#5A5248"))
            setPadding(0, dp(4), 0, 0)
        })
        mainContainer.addView(topCard)

        val items = getItemsForCategory(category, selectedGuruFilter)
        items.forEach { item ->
            val card = createLightCard("#FFFFFF", "#E2D7C1")
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            item.guruId?.let { gid ->
                row.addView(ImageView(this).apply {
                    layoutParams = LinearLayout.LayoutParams(dp(56), dp(68)).apply {
                        rightMargin = dp(10)
                    }
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    setImageDrawable(VectorGallery.getGuruDrawable(this@MainActivity, gid))
                })
            }

            val textCol = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            textCol.addView(TextView(this).apply {
                text = item.title
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(Color.parseColor("#221E1A"))
            })
            textCol.addView(TextView(this).apply {
                text = "${item.subtitle} • ${item.pageTargetLabel}"
                textSize = 12f
                setTextColor(Color.parseColor("#5A5248"))
                setPadding(0, dp(3), 0, 0)
            })

            row.addView(textCol)
            card.addView(row)
            card.setOnClickListener {
                selectedItem = item
                currentScreen = ScreenMode.READER
                renderCurrentScreen()
            }
            mainContainer.addView(card)
        }
    }

    private fun renderReaderScreen() {
        val item = selectedItem ?: return
        val readerCard = createLightCard("#FFFFFF", "#D8CBB0")

        item.guruId?.let { gid ->
            readerCard.addView(ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams(dp(96), dp(114)).apply {
                    bottomMargin = dp(10)
                }
                scaleType = ImageView.ScaleType.FIT_CENTER
                setImageDrawable(VectorGallery.getGuruDrawable(this@MainActivity, gid))
            })
        }

        readerCard.addView(TextView(this).apply {
            text = item.title
            textSize = 17f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.parseColor("#221E1A"))
        })
        readerCard.addView(TextView(this).apply {
            text = "${item.subtitle} • ${item.pageTargetLabel} • Back बटन से वापस जाएं"
            textSize = 12f
            setTextColor(Color.parseColor("#8B5E2B"))
            setPadding(0, dp(4), 0, dp(10))
        })
        readerCard.addView(TextView(this).apply {
            text = item.content
            textSize = 14f
            setLineSpacing(dp(4).toFloat(), 1.15f)
            setTextColor(Color.parseColor("#221E1A"))
        })
        mainContainer.addView(readerCard)
    }

    private fun getItemsForCategory(
        category: SectionCategory,
        guruFilter: GuruId?
    ): List<SpiritualItem> {
        return when (category) {
            SectionCategory.GURUS -> {
                val allGuruItems = GurusPart1Content.items() + GurusPart2Content.items()
                if (guruFilter != null) {
                    allGuruItems.filter { it.guruId == guruFilter }
                } else {
                    allGuruItems
                }
            }
            SectionCategory.KRIYA_YOGA -> {
                listOf(KriyaMeditationContent.kriyaOverview25Pages()) + KriyaMeditationContent.kriya20Topics()
            }
            SectionCategory.MEDITATION -> {
                KriyaMeditationContent.meditation25Topics()
            }
            SectionCategory.GITA_CHAPTERS -> {
                KriyaMeditationContent.gita18Chapters()
            }
        }
    }

    private fun createBoxIconCard(
        title: String,
        subtitle: String,
        imageDrawable: android.graphics.drawable.Drawable,
        onClick: () -> Unit
    ): LinearLayout {
        return createLightCard("#FFFFFF", "#D8CBB0").apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            addView(ImageView(this@MainActivity).apply {
                layoutParams = LinearLayout.LayoutParams(dp(84), dp(100)).apply {
                    bottomMargin = dp(6)
                }
                scaleType = ImageView.ScaleType.FIT_CENTER
                setImageDrawable(imageDrawable)
            })
            addView(TextView(this@MainActivity).apply {
                text = title
                textSize = 13f
                gravity = Gravity.CENTER
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(Color.parseColor("#221E1A"))
            })
            addView(TextView(this@MainActivity).apply {
                text = subtitle
                textSize = 11f
                gravity = Gravity.CENTER
                setTextColor(Color.parseColor("#5A5248"))
                setPadding(0, dp(2), 0, 0)
            })
            setOnClickListener { onClick() }
        }
    }

    private fun createLightCard(bgHex: String, borderHex: String): LinearLayout {
        val shape = GradientDrawable().apply {
            setColor(Color.parseColor(bgHex))
            cornerRadius = dp(12).toFloat()
            setStroke(dp(1), Color.parseColor(borderHex))
        }
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = shape
            setPadding(dp(12), dp(12), dp(12), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(10)
            }
        }
    }

    private fun sectionHeading(label: String): TextView {
        return TextView(this).apply {
            text = label
            textSize = 14f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.parseColor("#221E1A"))
            setPadding(dp(2), dp(8), dp(2), dp(6))
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
