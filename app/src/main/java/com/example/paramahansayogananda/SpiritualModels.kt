package com.example.paramahansayogananda

enum class GuruId(
    val displayName: String,
    val title: String
) {
    BABAJI("महावतार बाबाजी", "क्रिया योग के शाश्वत स्रोत"),
    LAHIRI_MAHASAYA("लाहिड़ी महाशय", "गृहस्थ योगी एवं क्रिया योग पुनरुत्थानकर्ता"),
    SRI_YUKTESWAR("स्वामी श्री युक्तेश्वर गिरि", "ज्ञानयोग व शास्त्र समन्वय के आचार्य"),
    PARAMHANSA_YOGANANDA("परमहंस योगानंद जी", "पश्चिम में क्रिया योग व आत्म-साक्षात्कार के संदेशवाहक")
}

enum class SectionCategory(
    val title: String,
    val subtitle: String,
    val targetPagesPerItem: String
) {
    GURUS("चारों गुरुओं की डिटेल्स व चित्र", "20-पेज रूपरेखा • प्रत्येक खंड कम से कम 10 पेज", "न्यूनतम 10 पेज / खंड"),
    KRIYA_YOGA("क्रिया योग", "25 पेज परिचय व 20 विषय • प्रत्येक विषय कम से कम 10 पेज", "न्यूनतम 10 पेज / विषय"),
    MEDITATION("ध्यान साधना", "25 विषय • प्रत्येक विषय कम से कम 10 पेज", "न्यूनतम 10 पेज / विषय"),
    GITA_CHAPTERS("भगवद्गीता के 18 अध्याय", "मूल गीता के 18 अध्याय • प्रत्येक अध्याय 9 से 10 पेज", "9 से 10 पेज / अध्याय")
}

data class SpiritualItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: SectionCategory,
    val guruId: GuruId? = null,
    val pageTargetLabel: String,
    val content: String
)
