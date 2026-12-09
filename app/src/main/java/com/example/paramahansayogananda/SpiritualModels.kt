package com.example.paramahansayogananda

enum class SpiritualSection(
    val id: String,
    val titleHi: String,
    val subtitleHi: String,
    val colorHex: String,
    val accentHex: String,
    val badgeText: String
) {
    BABAJI(
        id = "babaji",
        titleHi = "महावतार बाबाजी",
        subtitleHi = "हिमालय के अमर सिद्ध गुरु (20 अध्याय)",
        colorHex = "#D84315",
        accentHex = "#FFD54F",
        badgeText = "ॐ बाबाजी"
    ),
    LAHIRI(
        id = "lahiri",
        titleHi = "लाहिड़ी महाशय",
        subtitleHi = "गृहस्थ योगियों के आदर्श (20 अध्याय)",
        colorHex = "#6A1B9A",
        accentHex = "#F48FB1",
        badgeText = "ॐ लाहिड़ी"
    ),
    YUKTESWAR(
        id = "yukteswar",
        titleHi = "स्वामी युक्तेश्वर गिरि",
        subtitleHi = "कैवल्य दर्शन के ज्ञान-अवतार (20 अध्याय)",
        colorHex = "#00695C",
        accentHex = "#80CBC4",
        badgeText = "ॐ युक्तेश्वर"
    ),
    YOGANANDA(
        id = "yogananda",
        titleHi = "परमहंस योगानंद",
        subtitleHi = "प्रेम और योग के विश्व-दूत (20 अध्याय)",
        colorHex = "#1A237E",
        accentHex = "#90CAF9",
        badgeText = "ॐ योगानंद"
    ),
    KRIYA(
        id = "kriya",
        titleHi = "क्रिया योग",
        subtitleHi = "प्राण और चेतना का विज्ञान (20 विषय)",
        colorHex = "#AD1457",
        accentHex = "#FFCC80",
        badgeText = "क्रिया विज्ञान"
    ),
    MEDITATION(
        id = "meditation",
        titleHi = "ध्यान साधना",
        subtitleHi = "एकाग्रता और समाधि (25 विषय)",
        colorHex = "#2E7D32",
        accentHex = "#A5D6A7",
        badgeText = "ध्यान पथ"
    )
}

data class ChapterItem(
    val id: String,
    val section: SpiritualSection,
    val number: Int,
    val title: String,
    val subtitle: String,
    val readMinutes: Int,
    val content: String,
    val sadhanaTip: String,
    val vectorId: Int
)

data class VectorArtwork(
    val id: Int,
    val title: String,
    val category: String,
    val description: String,
    val primaryColor: String,
    val svgXml: String
)

data class DailyReflection(
    val dayNumber: Int,
    val title: String,
    val quote: String,
    val reflection: String,
    val practice: String
)
