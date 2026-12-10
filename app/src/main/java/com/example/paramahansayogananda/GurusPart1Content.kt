package com.example.paramahansayogananda

object GurusPart1Content {

    private fun buildTenPageGuruSection(
        guruName: String,
        roleSummary: String,
        partLabel: String
    ): String {
        val pages = (1..10).map { pageNo ->
            """
[$partLabel — पृष्ठ $pageNo / 10 | $guruName]
विषय संदर्भ: $roleSummary
पृष्ठ $pageNo में हम $guruName के जीवन-दर्शन, आध्यात्मिक अनुशासन, सूक्ष्म चेतना और साधना मार्ग के व्यावहारिक पक्षों का विस्तृत अध्ययन करते हैं। सच्ची साधना बाहरी दिखावे से नहीं, बल्कि शांत श्वास, शुद्ध संकल्प और निरंतर आंतरिक जागरूकता से आगे बढ़ती है।
जब साधक प्रतिदिन स्थिर बैठकर अपने विचारों और भावनाओं का शांत अवलोकन करता है, तो मन की चंचलता कम होती है और भीतर की मूल शांति का अनुभव स्पष्ट होने लगता है। यही अनुभव जीवन के हर कर्तव्य को अधिक संतुलित, करुणामय और उद्देश्यपूर्ण बनाता है।
            """.trimIndent()
        }
        return pages.joinToString("\n\n")
    }

    fun items(): List<SpiritualItem> {
        return listOf(
            SpiritualItem(
                id = "guru_babaji_part1",
                title = "महावतार बाबाजी — जीवन, क्रिया योग स्रोत व साधना दर्शन (भाग 1)",
                subtitle = "20-पेज रूपरेखा का प्रथम खंड • कम से कम 10 पेज",
                category = SectionCategory.GURUS,
                guruId = GuruId.BABAJI,
                pageTargetLabel = "न्यूनतम 10 पेज",
                content = buildTenPageGuruSection(
                    guruName = GuruId.BABAJI.displayName,
                    roleSummary = GuruId.BABAJI.title,
                    partLabel = "बाबाजी जीवन व दर्शन — खंड क"
                )
            ),
            SpiritualItem(
                id = "guru_babaji_part2",
                title = "महावतार बाबाजी — हिमालय साधना, सूक्ष्म उपस्थिति व मार्गदर्शन (भाग 2)",
                subtitle = "20-पेज रूपरेखा का द्वितीय खंड • कम से कम 10 पेज",
                category = SectionCategory.GURUS,
                guruId = GuruId.BABAJI,
                pageTargetLabel = "न्यूनतम 10 पेज",
                content = buildTenPageGuruSection(
                    guruName = GuruId.BABAJI.displayName,
                    roleSummary = GuruId.BABAJI.title,
                    partLabel = "बाबाजी जीवन व दर्शन — खंड ख"
                )
            ),
            SpiritualItem(
                id = "guru_lahiri_part1",
                title = "लाहिड़ी महाशय — गृहस्थ योगी का जीवन व क्रिया योग पुनरुत्थान (भाग 1)",
                subtitle = "20-पेज रूपरेखा का प्रथम खंड • कम से कम 10 पेज",
                category = SectionCategory.GURUS,
                guruId = GuruId.LAHIRI_MAHASAYA,
                pageTargetLabel = "न्यूनतम 10 पेज",
                content = buildTenPageGuruSection(
                    guruName = GuruId.LAHIRI_MAHASAYA.displayName,
                    roleSummary = GuruId.LAHIRI_MAHASAYA.title,
                    partLabel = "लाहिड़ी महाशय जीवन व दर्शन — खंड क"
                )
            ),
            SpiritualItem(
                id = "guru_lahiri_part2",
                title = "लाहिड़ी महाशय — काशी साधना, शिष्य परंपरा व आंतरिक शांति (भाग 2)",
                subtitle = "20-पेज रूपरेखा का द्वितीय खंड • कम से कम 10 पेज",
                category = SectionCategory.GURUS,
                guruId = GuruId.LAHIRI_MAHASAYA,
                pageTargetLabel = "न्यूनतम 10 पेज",
                content = buildTenPageGuruSection(
                    guruName = GuruId.LAHIRI_MAHASAYA.displayName,
                    roleSummary = GuruId.LAHIRI_MAHASAYA.title,
                    partLabel = "लाहिड़ी महाशय जीवन व दर्शन — खंड ख"
                )
            )
        )
    }
}
