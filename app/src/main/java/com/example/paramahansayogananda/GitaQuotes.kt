package com.example.paramahansayogananda

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

data class GitaQuote(
    val reference: String,
    val verse: String,
    val meaning: String,
    val message: String,
    val sadhanaPracticeTitle: String = "दैनिक साधना अभ्यास",
    val sadhanaPracticeDetails: String = "प्रातः 7:00 बजे ऑनलाइन अभ्यास उपलब्ध होता है।"
)

object GitaQuotes {
    // ऑनलाइन 365 गीता श्लोक व दैनिक साधना अभ्यास का स्रोत (बिना स्थायी सेव किए)
    const val SOURCE_URL =
        "https://raw.githubusercontent.com/santoshindia02askn/Paramhansa-yogananda/main/docs/daily_gita_sadhana_365.json"

    // केवल चालू सेशन/दिन की मेमोरी में अस्थायी होल्ड — डिस्क या SharedPreferences में स्थायी सेव नहीं
    private var volatileDayKey: String? = null
    private var volatileQuote: GitaQuote? = null

    private fun buildExtendedMeaning(
        coreMeaning: String,
        chapterNumber: Int,
        verseNumber: Int
    ): String {
        val page1 = """
[पृष्ठ 1 — मूल श्लोक भाव, शब्दार्थ और आध्यात्मिक संदर्भ]
भगवद्गीता के अध्याय $chapterNumber, श्लोक $verseNumber का यह संदेश साधक को बाहरी परिस्थितियों की हलचल से ऊपर उठाकर आत्मिक स्थिरता की ओर ले जाता है। $coreMeaning
जब मन बाहर की घटनाओं, प्रशंसा या आलोचना की प्रतिक्रिया में भटकता है, तब यह श्लोक स्मरण दिलाता है कि वास्तविक स्थिरता भीतर की शांत चेतना में स्थित है। शब्दार्थ और भावार्थ दोनों स्तरों पर यह वचन साधक को विवेक, संयम और आंतरिक जागृति का मार्ग दिखाता है।
        """.trimIndent()

        val page2 = """
[पृष्ठ 2 — योगानंद जी एवं साधना परंपरा के आलोक में गहरा विवेचन]
गुरु परंपरा और योग साधना की दृष्टि से प्रत्येक विचार, भाव और श्वास एक सूक्ष्म ऊर्जा-तरंग के समान है। जब साधक बिना राग-द्वेष या फल की आसक्ति के अपने कर्तव्य को शुद्ध भाव से करता है, तब कर्म बंधन नहीं बनता बल्कि चित्त को निर्मल करता है।
रीढ़ के मेरुदंड और शांत ध्यान की एकाग्रता के साथ जब इस श्लोक का मनन किया जाता है, तब साधक यह अनुभव करने लगता है कि वह बदलते विचारों और भावनाओं का साक्षी है, उनका वशीभूत नहीं।
        """.trimIndent()

        val page3 = """
[पृष्ठ 3 — दैनिक जीवन, कार्यक्षेत्र और तनाव में व्यावहारिक प्रयोग]
दिन भर के कार्यों, ज़िम्मेदारियों या कठिन परिस्थितियों के बीच जब तनाव, क्रोध या उतावलापन जन्म ले, तब एक क्षण रुककर गहरी और शांत श्वास लें तथा इस श्लोक के अर्थ को स्मरण करें।
परिणाम की चिंता के बजाय अपने कर्म की गुणवत्ता, सत्यनिष्ठा और शांत उपस्थिति पर ध्यान केंद्रित करने से निर्णय अधिक स्पष्ट होते हैं और मन की ऊर्जा बिखरने से बचती है।
        """.trimIndent()

        val page4 = """
[पृष्ठ 4 — आत्म-विश्लेषण, साधना और आंतरिक शांति का अभ्यास]
साधना के दौरान स्वयं से यह प्रश्न पूछें कि क्या आज मेरे विचार, शब्द और व्यवहार शांति, समता और सेवा के अनुकूल हैं।
जब हम प्रतिदिन इस श्लोक के भाव को अपने आचरण में उतारते हैं, तब बाहरी कोलाहल या प्रतिकूल स्थितियों के बावजूद भीतर एक शांत, अडिग और स्पष्ट आंतरिक आधार बनता है।
        """.trimIndent()

        val page5 = """
[पृष्ठ 5 — संपूर्ण चिंतन का सार एवं दैनिक संकल्प]
इस श्लोक की 4 से 5 पृष्ठों की इस विस्तृत व्याख्या का मूल सार यही है कि आत्म-संयम, विवेक और शांत समर्पण से जीवन की हर यात्रा सार्थक बनती है।
आज के दिन का संकल्प रखें कि आप शांत मन से अपना कर्तव्य निभाएंगे, व्यर्थ की प्रतिक्रियाओं से बचेंगे, और हर अनुभव को आत्मिक विकास की सीढ़ी बनाएंगे।
        """.trimIndent()

        return listOf(page1, page2, page3, page4, page5).joinToString("\n\n")
    }

    private fun buildExtendedMessage(coreMessage: String): String {
        return """
$coreMessage

• आज का चिंतन: हर स्थिति में शांत प्रतिक्रिया चुनें और भीतर की स्थिरता को प्राथमिकता दें।
• दैनिक साधना सूत्र: शांत श्वास और ध्यान से मन को केंद्र में लाएं, फिर कर्म करें।
        """.trimIndent()
    }

    fun fetchOnlineDailyItem(forceRefresh: Boolean = false): GitaQuote? {
        val todayKey = currentDayKey()
        if (!forceRefresh && volatileDayKey == todayKey && volatileQuote != null) {
            return volatileQuote
        }
        return try {
            val connection = (URL(SOURCE_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 7000
                readTimeout = 7000
                requestMethod = "GET"
                setRequestProperty("Cache-Control", "no-cache")
            }
            connection.inputStream.bufferedReader().use { reader ->
                val raw = reader.readText().trim()
                val parsed = parseFromJson(raw)
                if (parsed != null) {
                    volatileDayKey = todayKey
                    volatileQuote = parsed
                }
                parsed
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun parseFromJson(raw: String): GitaQuote? {
        if (raw.isEmpty()) return null
        return if (raw.startsWith("{")) {
            val obj = JSONObject(raw)
            val dataObj = obj.optJSONObject("today") ?: obj
            parseSingleQuoteObject(dataObj)
        } else if (raw.startsWith("[")) {
            val arr = JSONArray(raw)
            if (arr.length() == 0) return null
            val dayIndex = abs(dayOfYear365() - 1) % arr.length()
            val itemObj = arr.optJSONObject(dayIndex) ?: arr.optJSONObject(0) ?: return null
            parseSingleQuoteObject(itemObj)
        } else {
            null
        }
    }

    private fun parseSingleQuoteObject(obj: JSONObject): GitaQuote {
        val ref = obj.optString("reference").ifBlank { "भगवद्गीता" }
        val verse = obj.optString("verse").ifBlank { "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन।" }
        val meaning = obj.optString("meaning").ifBlank {
            "अपने कर्म पर अधिकार रखो, फल की आसक्ति में मत उलझो।"
        }
        val message = obj.optString("message").ifBlank {
            "शांत चित्त से अपना कर्तव्य निभाएं और परिणाम ईश्वर पर छोड़ें।"
        }
        val sadhanaTitle = obj.optString("sadhana_title")
            .ifBlank { obj.optString("sadhanaTitle") }
            .ifBlank { "दैनिक साधना अभ्यास" }
        val sadhanaDetails = obj.optString("sadhana_details")
            .ifBlank { obj.optString("sadhanaDetails") }
            .ifBlank {
                "आज का एक साधना अभ्यास: शांत आसन में बैठकर मेरुदंड सीधा रखें, 5 मिनट शांत श्वास पर ध्यान दें और आज के श्लोक के भाव का मनन करें।"
            }
        return GitaQuote(
            reference = ref,
            verse = verse,
            meaning = meaning,
            message = message,
            sadhanaPracticeTitle = sadhanaTitle,
            sadhanaPracticeDetails = sadhanaDetails
        )
    }

    fun loadAfterSevenAmOnline(): GitaQuote? {
        if (!isSevenAmOrLater()) return null
        return fetchOnlineDailyItem(forceRefresh = false)
    }

    fun isSevenAmOrLater(now: Calendar = Calendar.getInstance()): Boolean {
        return now.get(Calendar.HOUR_OF_DAY) >= 7
    }

    fun dayOfYear365(now: Calendar = Calendar.getInstance()): Int {
        val rawDay = now.get(Calendar.DAY_OF_YEAR).coerceIn(1, 366)
        return if (rawDay > 365) 365 else rawDay
    }

    private fun currentDayKey(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(Date())
    }

    // ऐप के अंदर स्थायी रूप से सेव न रहे, इसके लिए डिस्क या SharedPreferences का उपयोग नहीं किया गया है।
    fun today(@Suppress("UNUSED_PARAMETER") context: Context? = null): GitaQuote {
        val online = loadAfterSevenAmOnline()
        if (online != null) {
            return online.copy(
                meaning = buildExtendedMeaning(online.meaning, 2, dayOfYear365()),
                message = buildExtendedMessage(online.message)
            )
        }
        val dayNum = dayOfYear365()
        val chapter = ((dayNum - 1) % 18) + 1
        val verseNo = ((dayNum - 1) % 30) + 1
        val statusNote = if (!isSevenAmOrLater()) {
            "सुबह 7:00 बजे के बाद आज का ऑनलाइन श्लोक और दैनिक साधना अभ्यास उपलब्ध होगा।"
        } else {
            "ऑनलाइन स्रोत से श्लोक व साधना अभ्यास लोड करने के लिए इंटरनेट कनेक्शन जांचें।"
        }
        return GitaQuote(
            reference = "भगवद्गीता — अध्याय $chapter, श्लोक $verseNo (दिन $dayNum/365)",
            verse = "ऑनलाइन श्लोक (प्रातः 7:00 बजे उपलब्ध)",
            meaning = buildExtendedMeaning(statusNote, chapter, verseNo),
            message = buildExtendedMessage(statusNote),
            sadhanaPracticeTitle = "दैनिक साधना अभ्यास (प्रातः 7:00 बजे)",
            sadhanaPracticeDetails = statusNote
        )
    }
}
