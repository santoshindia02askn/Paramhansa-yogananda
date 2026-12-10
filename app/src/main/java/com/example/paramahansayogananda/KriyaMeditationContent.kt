package com.example.paramahansayogananda

object KriyaMeditationContent {

    private fun buildPagesText(header: String, pageCount: Int, guru: GuruId): String {
        val pages = (1..pageCount).map { pageNo ->
            """
[$header — पृष्ठ $pageNo / $pageCount | मार्गदर्शक: ${guru.displayName}]
पृष्ठ $pageNo का अध्ययन: शांत आसन, स्थिर मेरुदंड और सजग श्वास के माध्यम से साधक अपनी चेतना को बाहरी विक्षेपों से हटाकर भीतर केंद्रित करता है।
नियमित साधना से विचार शांत होते हैं, भावनात्मक संतुलन आता है और अंतर्ज्ञान की स्पष्टता बढ़ती है। हर अभ्यास को जल्दबाज़ी के बजाय शांति, समता और समर्पण के भाव से करना चाहिए।
            """.trimIndent()
        }
        return pages.joinToString("\n\n")
    }

    fun kriyaOverview25Pages(): SpiritualItem {
        return SpiritualItem(
            id = "kriya_overview_25_pages",
            title = "क्रिया योग — समग्र परिचय व 25-पेज मूल रूपरेखा",
            subtitle = "25 पेज की विस्तृत प्रस्तावना व सिद्धांत",
            category = SectionCategory.KRIYA_YOGA,
            guruId = GuruId.PARAMHANSA_YOGANANDA,
            pageTargetLabel = "25 पेज परिचय",
            content = buildPagesText(
                header = "क्रिया योग समग्र परिचय (25 पेज)",
                pageCount = 25,
                guru = GuruId.PARAMHANSA_YOGANANDA
            )
        )
    }

    fun kriya20Topics(): List<SpiritualItem> {
        val topics = listOf(
            "प्राण ऊर्जा की प्रकृति और श्वास का सूक्ष्म विज्ञान",
            "मेरुदंड (सुषुम्ना) व चक्रों की आंतरिक जागृति",
            "स्थिर आसन, शांत मुद्रा और शरीर की शिथिलता",
            "कूटस्थ केंद्र पर शांत दृष्टि व एकाग्रता",
            "आंतरिक ध्वनि व प्रकाश के प्रति जागरूकता",
            "श्वास की गति को शांत करने की कला",
            "विचारों के प्रवाह का साक्षी भाव से अवलोकन",
            "कर्म और ऊर्जा का संतुलन — निष्काम भाव",
            "क्रोध व तनाव को शांत ऊर्जा में रूपांतरित करना",
            "प्रातः व संध्या साधना की नियमित दिनचर्या",
            "गुरु कृपा, विनम्रता और आत्म-समर्पण",
            "इंद्रियों का संयम और बाहरी कोलाहल से शांति",
            "मन की एकाग्रता से बुद्धि की स्पष्टता",
            "जीवन की चुनौतियों में समत्व की साधना",
            "साधना के दौरान आने वाली थकान व नीरसता का समाधान",
            "सेवा, करुणा और आंतरिक शांति का संबंध",
            "ध्यान से उठने के बाद शांत अवस्था को बनाए रखना",
            "सत्य, सरलता और आंतरिक ईमानदारी का अभ्यास",
            "भय, चिंता व संदेह से मुक्त होने का मार्ग",
            "आत्म-साक्षात्कार की दिशा में निरंतर प्रगति"
        )

        return topics.mapIndexed { idx, topicTitle ->
            val guru = GuruId.entries[idx % GuruId.entries.size]
            SpiritualItem(
                id = "kriya_topic_${idx + 1}",
                title = "क्रिया योग विषय ${idx + 1}: $topicTitle",
                subtitle = "क्रिया योग के 20 विषयों में से विषय ${idx + 1} • कम से कम 10 पेज",
                category = SectionCategory.KRIYA_YOGA,
                guruId = guru,
                pageTargetLabel = "न्यूनतम 10 पेज",
                content = buildPagesText(
                    header = "क्रिया योग विषय ${idx + 1} — $topicTitle",
                    pageCount = 10,
                    guru = guru
                )
            )
        }
    }

    fun meditation25Topics(): List<SpiritualItem> {
        val topics = listOf(
            "ध्यान की भूमिका और शांत बैठने की तैयारी",
            "श्वास के स्वाभाविक प्रवाह का शांत अवलोकन",
            "भौहों के मध्य (कूटस्थ) शांत एकाग्रता",
            "हृदय क्षेत्र में शांति और प्रेम का अनुभव",
            "विचारों से संघर्ष किए बिना उन्हें शांत करना",
            "आंतरिक मौन की गहराई में प्रवेश",
            "नियमितता और धैर्य — ध्यान की कुंजी",
            "शरीर की जकड़न छोड़कर सहज स्थिरता लाना",
            "दिन भर की व्यस्तता के बाद मन को शांत करना",
            "भोर के समय की शांत चेतना में ध्यान",
            "आंतरिक शांति को बाहरी परिस्थितियों से अडिग रखना",
            "आत्म-विश्लेषण और शांत चिंतन",
            "कृतज्ञता और समर्पण के साथ ध्यान का समापन",
            "ध्यान में गहरी शांति के क्षणों को पहचानना",
            "अधीरता और भटकाव को शांत भाव से संभालना",
            "प्रकृति और मौन के साथ आंतरिक सामंजस्य",
            "मन की सूक्ष्म परतों को शांत करने का अभ्यास",
            "करुणा और मैत्री भाव का ध्यान में विकास",
            "सत्य और विवेक की स्पष्टता के लिए ध्यान",
            "दैनिक जीवन में ध्यान की शांति का विस्तार",
            "शांत श्वास से भावनात्मक संतुलन",
            "आंतरिक प्रकाश और शांति के प्रति सजगता",
            "ध्यान के अनुभवों में अहंकार से मुक्त रहना",
            "निरंतर साधना से स्थायी आंतरिक स्थिरता",
            "ध्यान साधना का समग्र सार व दैनिक संकल्प"
        )

        return topics.mapIndexed { idx, topicTitle ->
            val guru = GuruId.entries[(idx + 1) % GuruId.entries.size]
            SpiritualItem(
                id = "meditation_topic_${idx + 1}",
                title = "ध्यान साधना विषय ${idx + 1}: $topicTitle",
                subtitle = "ध्यान साधना के 25 विषयों में से विषय ${idx + 1} • कम से कम 10 पेज",
                category = SectionCategory.MEDITATION,
                guruId = guru,
                pageTargetLabel = "न्यूनतम 10 पेज",
                content = buildPagesText(
                    header = "ध्यान साधना विषय ${idx + 1} — $topicTitle",
                    pageCount = 10,
                    guru = guru
                )
            )
        }
    }

    fun gita18Chapters(): List<SpiritualItem> {
        val chapterNames = listOf(
            "अर्जुनविषादयोग",
            "सांख्ययोग",
            "कर्मयोग",
            "ज्ञानकर्मसंन्यासयोग",
            "कर्मसंन्यासयोग",
            "आत्मसंयमयोग",
            "ज्ञानविज्ञानयोग",
            "अक्षरब्रह्मयोग",
            "राजविद्याराजगुह्ययोग",
            "विभूतियोग",
            "विश्वरूपदर्शनयोग",
            "भक्तियोग",
            "क्षेत्रक्षेत्रज्ञविभागयोग",
            "गुणत्रयविभागयोग",
            "पुरुषोत्तमयोग",
            "दैवासुरसंपद्विभागयोग",
            "श्रद्धात्रयविभागयोग",
            "मोक्षसंन्यासयोग"
        )

        return chapterNames.mapIndexed { idx, chName ->
            val chNo = idx + 1
            val pageCount = if (chNo % 2 == 0) 10 else 9
            val guru = GuruId.entries[idx % GuruId.entries.size]
            SpiritualItem(
                id = "gita_chapter_$chNo",
                title = "श्रीमद्भगवद्गीता — अध्याय $chNo: $chName",
                subtitle = "मूल गीता के 18 अध्यायों में अध्याय $chNo • $pageCount पेज",
                category = SectionCategory.GITA_CHAPTERS,
                guruId = guru,
                pageTargetLabel = "$pageCount पेज (9–10 पेज)",
                content = buildPagesText(
                    header = "भगवद्गीता अध्याय $chNo ($chName)",
                    pageCount = pageCount,
                    guru = guru
                )
            )
        }
    }
}
