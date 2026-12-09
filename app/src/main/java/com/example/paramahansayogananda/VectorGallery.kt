package com.example.paramahansayogananda

import kotlin.math.cos
import kotlin.math.sin

object VectorGallery {
    val categories = listOf(
        "सभी (65)",
        "हिमालय व सूर्योदय",
        "कमल व मंडल",
        "चक्र व ऊर्जा",
        "ब्रह्मांड व ज्योति",
        "भक्ति व प्रकृति"
    )

    private val titles = listOf(
        "हिमालयी स्वर्ण प्रभात", "सहस्रार दिव्य कमल", "रानीखेत की तपोभूमि", "कूटस्थ नील ज्योति", "ब्रह्मांडीय ओंकार नाद",
        "गंगा तट पर संध्या", "अमर गुरु का आशीष", "अनाहत हृदय प्रकाश", "स्वर्ण मंडल किरण", "नीलगिरि ध्यान शिखर",
        "पद्मासन शांति आभा", "काशी का प्रातः सूर्य", "आज्ञा चक्र जागरण", "अनंत तारामंडल", "पुष्प-अर्पण भक्ति",
        "बद्रीनाथ हिम-ज्योति", "सप्त-चक्र ऊर्जा सरिता", "रक्त कमल वैभव", "सूर्योदय प्राण-संचार", "गहन मौन सरोवर",
        "सेरामपुर ज्ञान-दीप", "पुरी सागर की लहरें", "सुषुम्ना स्वर्ण पथ", "दिव्य नक्षत्र चक्र", "वटवृक्ष की छाया",
        "द्रोणागिरि की गुफा", "विशुद्ध कंठ नीलिमा", "श्वेत कमल निर्मलता", "अरुणोदय संकल्प", "चैतन्य सरिता",
        "योगदा सरोवर", "मणिपुर तेजस अग्नि", "स्वर्ण-गुलाबी मंडल", "नीलाकाश की अनंतता", "तुलसी व दीप भक्ति",
        "कैलाश शिखर ध्यान", "स्वाधिष्ठान जल-तरंग", "सहस्रदल स्वर्ण पुष्प", "ब्रह्ममुहूर्त की आभा", "शांति वनस्पति",
        "महावतार तेज-पुंज", "मूलाधार धरती शक्ति", "बैंगनी समाधि चक्र", "रजत चंद्रमा ध्यान", "मयूरपंख दिव्यता",
        "गोरखपुर की स्मृति", "हिरण्यलोक प्रकाश", "अष्टदल शुभ कमल", "उषाकाल की लालिमा", "निर्मल जल-कमल",
        "लाहिड़ी आश्रम दीप", "प्राण-अपान संतुलन", "इंद्रधनुषी योग मंडल", "ध्रुवतारा एकाग्रता", "वन-प्रांतर मौन",
        "युक्तेश्वर ज्ञान-सूर्य", "हंस श्वास लय", "हरित ध्यान कुंज", "आकाशगंगा ओंकार", "मधुर कीर्तन तरंग",
        "योगानंद प्रेम-ज्योति", "कुंडलिनी ऊर्ध्व-गति", "स्वर्ण त्रिकोण यंत्र", "दिव्य प्रभात किरण", "अनंत आनंद महासागर"
    )

    private val palettes = listOf(
        Triple("#1A237E", "#E65100", "#FFD54F"),
        Triple("#4A148C", "#C2185B", "#F8BBD0"),
        Triple("#004D40", "#00897B", "#B2DFDB"),
        Triple("#0D47A1", "#1976D2", "#90CAF9"),
        Triple("#311B92", "#512DA8", "#D1C4E9"),
        Triple("#BF360C", "#FF8F00", "#FFE082"),
        Triple("#880E4F", "#AD1457", "#F48FB1"),
        Triple("#1B5E20", "#388E3C", "#C8E6C9"),
        Triple("#263238", "#00ACC1", "#80DEEA"),
        Triple("#3E2723", "#D84315", "#FFCC80")
    )

    private fun buildMandalaPetals(cx: Int, cy: Int, r: Int, count: Int, color: String, opacity: String): String {
        val sb = StringBuilder()
        for (i in 0 until count) {
            val angle = i * (360.0 / count)
            sb.append("<ellipse cx=\"$cx\" cy=\"${cy - r / 2}\" rx=\"${r / 4}\" ry=\"${r / 2}\" fill=\"$color\" fill-opacity=\"$opacity\" transform=\"rotate($angle $cx $cy)\"/>")
        }
        return sb.toString()
    }

    private fun buildStars(seed: Int, accent: String): String {
        val sb = StringBuilder()
        for (i in 0 until 14) {
            val x = ((seed * 37 + i * 73) % 320) + 20
            val y = ((seed * 53 + i * 41) % 240) + 20
            val r = (i % 3) + 1.2
            sb.append("<circle cx=\"$x\" cy=\"$y\" r=\"$r\" fill=\"$accent\" fill-opacity=\"0.75\"/>")
        }
        return sb.toString()
    }

    private fun generateSvg(index: Int, c1: String, c2: String, accent: String): String {
        val motif = index % 5
        val title = titles[index]
        val petals = 8 + (index % 5) * 2
        val stars = buildStars(index + 1, accent)
        val innerContent = when (motif) {
            0 -> { // हिमालय व सूर्योदय
                val sunY = 170 + (index % 4) * 12
                """
                $stars
                <circle cx="180" cy="$sunY" r="68" fill="url(#glow)" />
                <circle cx="180" cy="$sunY" r="40" fill="$accent" fill-opacity="0.92" />
                <polygon points="0,380 85,225 165,330 245,195 360,360 360,480 0,480" fill="$c1" fill-opacity="0.88" />
                <polygon points="0,420 120,275 210,365 295,250 360,390 360,480 0,480" fill="$c2" fill-opacity="0.72" />
                <path d="M0,415 Q90,395 180,415 T360,415 L360,480 L0,480 Z" fill="$accent" fill-opacity="0.22" />
                """.trimIndent()
            }
            1 -> { // कमल व मंडल
                val p1 = buildMandalaPetals(180, 220, 115, petals, accent, "0.35")
                val p2 = buildMandalaPetals(180, 220, 82, petals, "#FFFFFF", "0.45")
                """
                $stars
                <circle cx="180" cy="220" r="138" stroke="$accent" stroke-width="2" stroke-dasharray="6 4" fill="none" />
                $p1
                $p2
                <circle cx="180" cy="220" r="34" fill="$c2" stroke="$accent" stroke-width="3" />
                """.trimIndent()
            }
            2 -> { // चक्र व ऊर्जा
                val chColors = listOf("#E53935", "#FB8C00", "#FDD835", "#43A047", "#1E88E5", "#5E35B1", "#EC407A")
                val circles = chColors.mapIndexed { idx, col ->
                    val cy = 365 - idx * 42
                    "<circle cx=\"180\" cy=\"$cy\" r=\"16\" fill=\"$col\" stroke=\"#FFFFFF\" stroke-width=\"2\" fill-opacity=\"0.92\"/>"
                }.joinToString("\n")
                """
                $stars
                <line x1="180" y1="80" x2="180" y2="395" stroke="$accent" stroke-width="5" stroke-opacity="0.85" />
                <path d="M180,385 C135,340 225,300 180,255 C135,210 225,170 180,115" stroke="#FFFFFF" stroke-width="2.5" fill="none" stroke-opacity="0.65"/>
                <path d="M180,385 C225,340 135,300 180,255 C225,210 135,170 180,115" stroke="$accent" stroke-width="2.5" fill="none" stroke-opacity="0.65"/>
                $circles
                """.trimIndent()
            }
            3 -> { // ब्रह्मांड व ज्योति
                val rays = (0 until 16).joinToString("\n") { i ->
                    val rad = Math.toRadians(i * 22.5 + index * 5)
                    val x2 = (180 + 155 * cos(rad)).toInt()
                    val y2 = (220 + 155 * sin(rad)).toInt()
                    "<line x1=\"180\" y1=\"220\" x2=\"$x2\" y2=\"$y2\" stroke=\"$accent\" stroke-width=\"2\" stroke-opacity=\"0.45\"/>"
                }
                """
                $stars
                $rays
                <circle cx="180" cy="220" r="105" fill="url(#glow)" />
                <circle cx="180" cy="220" r="56" fill="$c2" fill-opacity="0.7" stroke="$accent" stroke-width="3" />
                <circle cx="180" cy="220" r="30" fill="$accent" fill-opacity="0.9" />
                """.trimIndent()
            }
            else -> { // भक्ति व प्रकृति
                val p1 = buildMandalaPetals(180, 250, 95, 10, "#FFFFFF", "0.35")
                """
                $stars
                <circle cx="180" cy="145" r="55" fill="url(#glow)" />
                <circle cx="180" cy="145" r="28" fill="$accent" />
                $p1
                <path d="M0,335 Q90,295 180,335 T360,335 L360,480 L0,480 Z" fill="$c1" fill-opacity="0.78" />
                <path d="M0,375 Q90,340 180,375 T360,375 L360,480 L0,480 Z" fill="$c2" fill-opacity="0.82" />
                """.trimIndent()
            }
        }

        return """
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 360 480" width="100%" height="100%">
              <defs>
                <linearGradient id="bg" x1="0%" y1="0%" x2="100%" y2="100%">
                  <stop offset="0%" stop-color="$c1"/>
                  <stop offset="55%" stop-color="$c2"/>
                  <stop offset="100%" stop-color="$c1"/>
                </linearGradient>
                <radialGradient id="glow" cx="50%" cy="50%" r="50%">
                  <stop offset="0%" stop-color="$accent" stop-opacity="0.9"/>
                  <stop offset="100%" stop-color="$accent" stop-opacity="0"/>
                </radialGradient>
              </defs>
              <rect width="360" height="480" rx="22" fill="url(#bg)"/>
              <rect x="12" y="12" width="336" height="456" rx="16" fill="none" stroke="$accent" stroke-width="1.8" stroke-opacity="0.55"/>
              $innerContent
              <circle cx="180" cy="64" r="24" fill="$c1" fill-opacity="0.7" stroke="$accent" stroke-width="1.5"/>
              <text x="180" y="73" text-anchor="middle" font-size="24" font-weight="bold" fill="$accent">ॐ</text>
              <rect x="28" y="422" width="304" height="34" rx="17" fill="#000000" fill-opacity="0.42"/>
              <text x="180" y="444" text-anchor="middle" font-size="14" font-weight="bold" fill="#FFFFFF">$title</text>
            </svg>
        """.trimIndent()
    }

    val artworks: List<VectorArtwork> = (0 until 65).map { idx ->
        val p = palettes[idx % palettes.size]
        val cat = categories[(idx % 5) + 1]
        val desc = "साधना और ध्यान के लिए मौलिक रंगीन SVG वेक्टर वॉलपेपर (#${idx + 1}) — $cat श्रृंखला।"
        VectorArtwork(
            id = idx + 1,
            title = titles[idx],
            category = cat,
            description = desc,
            primaryColor = p.second,
            svgXml = generateSvg(idx, p.first, p.second, p.third)
        )
    }

    fun getHeaderBannerSvg(index: Int, badge: String): String {
        val safeIdx = ((index % 65) + 65) % 65
        val p = palettes[safeIdx % palettes.size]
        val petals = buildMandalaPetals(520, 75, 58, 12, p.third, "0.42")
        return """
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 600 150" width="100%" height="100%">
              <defs>
                <linearGradient id="hb" x1="0%" y1="0%" x2="100%" y2="100%">
                  <stop offset="0%" stop-color="${p.first}"/>
                  <stop offset="100%" stop-color="${p.second}"/>
                </linearGradient>
              </defs>
              <rect width="600" height="150" rx="18" fill="url(#hb)"/>
              <circle cx="80" cy="75" r="46" fill="${p.third}" fill-opacity="0.22"/>
              <circle cx="520" cy="75" r="64" fill="${p.third}" fill-opacity="0.18"/>
              $petals
              <text x="520" y="84" text-anchor="middle" font-size="28" font-weight="bold" fill="${p.third}">ॐ</text>
              <text x="34" y="68" font-size="22" font-weight="bold" fill="#FFFFFF">$badge</text>
              <text x="34" y="102" font-size="14" fill="${p.third}">${titles[safeIdx]}</text>
            </svg>
        """.trimIndent()
    }
}
