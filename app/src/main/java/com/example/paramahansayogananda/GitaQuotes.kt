package com.example.paramahansayogananda

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar

 data class GitaQuote(val reference: String, val verse: String, val meaning: String, val message: String)

object GitaQuotes {
    private const val PREFS = "gita_verses_cache"
    private const val CACHE_KEY = "verses_json"
    private const val SOURCE_URL = "https://raw.githubusercontent.com/AdiyogiArts/gita-json/main/base.json"

    // A small built-in fallback is shown until the complete verse collection is cached.
    private val fallback = listOf(
        GitaQuote("अध्याय 2 • श्लोक 47", "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन।\nमा कर्मफलहेतुर्भूर्मा ते सङ्गोऽस्त्वकर्मणि॥", "तुम्हारा अधिकार कर्म करने में है, उसके फल पर नहीं।", "अपने कर्म को श्रद्धा और ईमानदारी से करो। परिणाम की चिंता छोड़कर अपना सर्वोत्तम दो।"),
        GitaQuote("अध्याय 2 • श्लोक 14", "मात्रास्पर्शास्तु कौन्तेय शीतोष्णसुखदुःखदाः।\nआगमापायिनोऽनित्यास्तांस्तितिक्षस्व भारत॥", "सुख-दुःख और अनुकूल-प्रतिकूल अनुभव आते-जाते रहते हैं; वे स्थायी नहीं हैं।", "कठिन समय में धैर्य रखो। हर परिस्थिति बदलती है।"),
        GitaQuote("अध्याय 4 • श्लोक 7", "यदा यदा हि धर्मस्य ग्लानिर्भवति भारत।\nअभ्युत्थानमधर्मस्य तदात्मानं सृजाम्यहम्॥", "जब धर्म की हानि और अधर्म की वृद्धि होती है, तब ईश्वर प्रकट होते हैं।", "अपने भीतर सत्य, करुणा और धर्म को जीवित रखो।"),
        GitaQuote("अध्याय 6 • श्लोक 5", "उद्धरेदात्मनात्मानं नात्मानमवसादयेत्।\nआत्मैव ह्यात्मनो बन्धुरात्मैव रिपुरात्मनः॥", "मनुष्य स्वयं अपना उत्थान करे; स्वयं को नीचे न गिराए।", "अपने मन को अपना मित्र बनाओ। अच्छे विचार और नियमित साधना चुनो।"),
        GitaQuote("अध्याय 6 • श्लोक 26", "यतो यतो निश्चरति मनश्चञ्चलमस्थिरम्।\nततस्ततो नियम्यैतदात्मन्येव वशं नयेत्॥", "चंचल मन जहाँ-जहाँ जाए, उसे बार-बार वापस आत्मा में स्थिर करो।", "ध्यान में मन भटके तो निराश न हों; प्रेम से उसे फिर भीतर लाएँ।"),
        GitaQuote("अध्याय 9 • श्लोक 22", "अनन्याश्चिन्तयन्तो मां ये जनाः पर्युपासते।\nतेषां नित्याभियुक्तानां योगक्षेमं वहाम्यहम्॥", "जो अनन्य भाव से ईश्वर का स्मरण करते हैं, उनके योगक्षेम का भार ईश्वर लेते हैं।", "श्रद्धा बनाए रखो और अपना कर्तव्य करते रहो।"),
        GitaQuote("अध्याय 12 • श्लोक 13", "अद्वेष्टा सर्वभूतानां मैत्रः करुण एव च।\nनिर्ममो निरहङ्कारः समदुःखसुखः क्षमी॥", "जो किसी से द्वेष नहीं करता, सबके प्रति मैत्री और करुणा रखता है, वह प्रिय है।", "आज किसी एक व्यक्ति के प्रति करुणा और क्षमा का अभ्यास करें।")
    )

    fun refreshFromInternet(context: Context) {
        Thread {
            try {
                val connection = (URL(SOURCE_URL).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 12000
                    readTimeout = 20000
                    requestMethod = "GET"
                }
                val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                connection.disconnect()
                val root = JSONObject(body)
                val keys = root.keys().asSequence().toList().sortedWith(compareBy<String>({ it.substringBefore('-').toIntOrNull() ?: 0 }, { it.substringAfter('-', "0").toIntOrNull() ?: 0 }))
                val output = org.json.JSONArray()
                keys.take(700).forEach { key ->
                    val item = root.optJSONObject(key) ?: return@forEach
                    val chapter = item.optInt("chapter")
                    val verseNo = item.optInt("verse")
                    val sanskrit = item.optString("sanskrit").trim()
                    if (chapter > 0 && verseNo > 0 && sanskrit.isNotEmpty()) {
                        output.put(JSONObject().put("chapter", chapter).put("verse", verseNo).put("sanskrit", sanskrit))
                    }
                }
                if (output.length() >= 365) {
                    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(CACHE_KEY, output.toString()).apply()
                }
            } catch (_: Exception) {
                // Keep the bundled fallback available if the device is offline.
            }
        }.start()
    }

    fun today(context: Context): GitaQuote {
        val cached = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(CACHE_KEY, null)
        if (!cached.isNullOrBlank()) {
            try {
                val verses = org.json.JSONArray(cached)
                if (verses.length() >= 365) {
                    val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
                    val item = verses.getJSONObject((day - 1) % 365)
                    val chapter = item.getInt("chapter")
                    val verseNo = item.getInt("verse")
                    return GitaQuote(
                        "अध्याय $chapter • श्लोक $verseNo",
                        item.getString("sanskrit"),
                        "इस श्लोक के मूल भाव को समझने के लिए इसे शांत मन से पढ़ें और मनन करें।",
                        "आज के दिन इस श्लोक की शिक्षा को अपने विचारों और कर्मों में उतारने का प्रयास करें।"
                    )
                }
            } catch (_: Exception) { }
        }
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return fallback[(day - 1) % fallback.size]
    }
}
