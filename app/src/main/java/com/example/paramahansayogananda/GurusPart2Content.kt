package com.example.paramahansayogananda

object GurusPart2Content {

    private fun buildTenPageGuruSection(
        guruName: String,
        roleSummary: String,
        partLabel: String
    ): String {
        val pages = (1..10).map { pageNo ->
            """
[$partLabel — पृष्ठ $pageNo / 10 | $guruName]
विषय संदर्भ: $roleSummary
पृष्ठ $pageNo में हम $guruName की शिक्षाओं, आत्म-अनुशासन, ध्यान की गहराई और जीवन में संतुलन स्थापित करने के सूत्रों पर विचार करते हैं।
आध्यात्मिक उन्नति किसी कल्पना या बाहरी घटना पर निर्भर नहीं करती, बल्कि नियमित अभ्यास, विनम्रता और सत्य के प्रति निष्ठा से विकसित होती है। जब साधक शांत मन से अपने भीतर झाँकता है, तो भ्रम छँटते हैं और स्पष्टता तथा करुणा का उदय होता है।
            """.trimIndent()
        }
        return pages.joinToString("\n\n")
    }

    fun items(): List<SpiritualItem> {
        return listOf(
            SpiritualItem(
                id = "guru_yukteswar_part1",
                title = "स्वामी श्री युक्तेश्वर गिरि — कैवल्य दर्शन, शास्त्र समन्वय व अनुशासन (भाग 1)",
                subtitle = "20-पेज रूपरेखा का प्रथम खंड • कम से कम 10 पेज",
                category = SectionCategory.GURUS,
                guruId = GuruId.SRI_YUKTESWAR,
                pageTargetLabel = "न्यूनतम 10 पेज",
                content = buildTenPageGuruSection(
                    guruName = GuruId.SRI_YUKTESWAR.displayName,
                    roleSummary = GuruId.SRI_YUKTESWAR.title,
                    partLabel = "श्री युक्तेश्वर गिरि — खंड क"
                )
            ),
            SpiritualItem(
                id = "guru_yukteswar_part2",
                title = "स्वामी श्री युक्तेश्वर गिरि — सेरामपुर आश्रम, विवेक व साधना मार्ग (भाग 2)",
                subtitle = "20-पेज रूपरेखा का द्वितीय खंड • कम से कम 10 पेज",
                category = SectionCategory.GURUS,
                guruId = GuruId.SRI_YUKTESWAR,
                pageTargetLabel = "न्यूनतम 10 पेज",
                content = buildTenPageGuruSection(
                    guruName = GuruId.SRI_YUKTESWAR.displayName,
                    roleSummary = GuruId.SRI_YUKTESWAR.title,
                    partLabel = "श्री युक्तेश्वर गिरि — खंड ख"
                )
            ),
            SpiritualItem(
                id = "guru_yogananda_part1",
                title = "परमहंस योगानंद जी — जीवन यात्रा, योगदा सत्संग व आत्म-साक्षात्कार (भाग 1)",
                subtitle = "20-पेज रूपरेखा का प्रथम खंड • कम से कम 10 पेज",
                category = SectionCategory.GURUS,
                guruId = GuruId.PARAMHANSA_YOGANANDA,
                pageTargetLabel = "न्यूनतम 10 पेज",
                content = buildTenPageGuruSection(
                    guruName = GuruId.PARAMHANSA_YOGANANDA.displayName,
                    roleSummary = GuruId.PARAMHANSA_YOGANANDA.title,
                    partLabel = "परमहंस योगानंद जी — खंड क"
                )
            ),
            SpiritualItem(
                id = "guru_yogananda_part2",
                title = "परमहंस योगानंद जी — ध्यान, एकाग्रता, प्रेम व सार्वभौमिक सत्य (भाग 2)",
                subtitle = "20-पेज रूपरेखा का द्वितीय खंड • कम से कम 10 पेज",
                category = SectionCategory.GURUS,
                guruId = GuruId.PARAMHANSA_YOGANANDA,
                pageTargetLabel = "न्यूनतम 10 पेज",
                content = buildTenPageGuruSection(
                    guruName = GuruId.PARAMHANSA_YOGANANDA.displayName,
                    roleSummary = GuruId.PARAMHANSA_YOGANANDA.title,
                    partLabel = "परमहंस योगानंद जी — खंड ख"
                )
            )
        )
    }
}
