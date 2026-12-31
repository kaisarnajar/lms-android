package com.darsequran.academy.ui.about

import com.darsequran.academy.ui.courses.TEACHING_LANGUAGES

/* The words of the website's About page (app/about/page.tsx); keep the two in step. */

internal const val OUR_STORY =
    "Darse-Quran is a non-profit Sunni Islamic media and educational organization based in Jammu & Kashmir, " +
        "South Asia. Established with the objective of spreading the authentic teachings of Islam, Darse-Quran " +
        "strives to convey the message of the Holy Qur'an and Sunnah to people across the globe through education, " +
        "media, publications, and community engagement."

internal val AT_A_GLANCE = listOf(
    "Founded" to "2022",
    "Students enrolled" to "450+",
    "Based in" to "Tangmarg, Kashmir",
    "Classes" to "Live on Google Meet",
    "Languages" to TEACHING_LANGUAGES,
    "Class size" to "Small groups or one-to-one",
    "Female teachers" to "Available",
    "Certificate" to "On completion",
    "UDYAM registration" to "UDYAM-JK-03-0056071",
)

internal const val VISION = "To become a trusted global platform for authentic Islamic knowledge, nurturing " +
    "individuals and communities through education, media, and guidance rooted in the Qur'an and Sunnah according to " +
    "the understanding of Ahlus Sunnah wal Jama'ah."

internal const val MISSION = "We are engaged in propagating the religion of Islam, elucidating its principles and " +
    "tenets, addressing misconceptions, and providing well-researched responses to doubts and false allegations " +
    "directed against the religion. Through various educational and media initiatives, we seek to inspire faith, " +
    "understanding, peace, and positive character in society."

internal val OBJECTIVES = listOf(
    "To spread authentic Islamic teachings worldwide.",
    "To educate and empower Muslims through knowledge.",
    "To address misconceptions about Islam with wisdom and evidence.",
    "To promote peace, morality, and spiritual development.",
    "To provide accessible Islamic education through modern technology and traditional scholarship.",
)

internal data class Initiative(val title: String, val intro: String, val points: List<String>)

internal val INITIATIVES = listOf(
    Initiative(
        "Digital Media",
        "Through platforms such as Facebook, Instagram, X (Twitter), and YouTube, we regularly publish:",
        listOf(
            "Islamic lectures and reminders",
            "Educational articles and videos",
            "Qur'anic reflections and teachings",
            "Question & Answer sessions",
            "Awareness campaigns on contemporary issues",
        ),
    ),
    Initiative(
        "Print Publications",
        "We contribute to Islamic literature through articles, columns, and books published in local and " +
            "international media. Notable publications include:",
        listOf(
            "Islam: Questions, Myths & Reality (Urdu & English)",
            "Radd-e-Gohar Shahiyat",
            "Qadyaniyat",
            "Who Is Mehdi?",
            "Various booklets and research publications",
        ),
    ),
    Initiative(
        "Educational Academy",
        "Darse-Quran Academy is our dedicated institution for providing quality Islamic learning online and " +
            "offline. Courses include:",
        listOf(
            "Qur'an Reading & Tajweed",
            "Hifz-ul-Qur'an",
            "Seerah Studies & Islamic Beliefs",
            "Youth Development Programs",
            "Specialized Islamic Courses",
        ),
    ),
    Initiative(
        "Community Programs",
        "We regularly organize events to engage and educate the community, often in collaboration with scholars " +
            "from prestigious institutions like Darul Uloom Deoband:",
        listOf(
            "Islamic conferences and seminars",
            "Educational workshops",
            "Live discussion programs",
            "Question & Answer sessions",
            "Community awareness campaigns",
        ),
    ),
)

internal data class Leader(
    val name: String,
    val role: String,
    val current: String,
    val image: String,
    val links: List<Pair<String, String>> = emptyList(),
)

internal val LEADERSHIP = listOf(
    Leader(
        "Talib Ul Islam", "Founder & Executive Director",
        "Pursuing B.Sc. (Hons.) Geology at Cluster University Srinagar", "/team/talib-ul-islam.jpg",
    ),
    Leader(
        "Kaisar Ahmad Najar", "Chief Technology Officer", "Senior Software Engineer @ Lenskart",
        "/team/kaisar-ahmad-najar.jpg",
        links = listOf(
            "LinkedIn" to "https://www.linkedin.com/in/kaisarnajar/",
            "Email" to "mailto:kaisarnajar11114@gmail.com",
        ),
    ),
)

// `image` is the website's path of their picture; `initials` stand in without one.
internal data class Person(
    val name: String,
    val role: String? = null,
    val image: String? = null,
    val initials: String = "",
)

internal val SUPERVISORS = listOf(
    Person(
        "Mufti Muzaffar Hussain Qasmi", "Shaykh-ul-Hadith, Darul Uloom Sopore",
        "/scholars/mufti-muzaffar-hussain-qasmi.jpg",
    ),
    Person(
        "Mufti Sultan Ahmad Qasmi", "Shaykh-ul-Hadith & Head Mufti, Siraj-ul-Uloom Srinagar",
        "/scholars/mufti-sultan-ahmad-qasmi.jpg",
    ),
    Person(
        "Qazi Muhammad Imran", "Shaykh-ul-Hadith, Darul Uloom Bilalya", "/scholars/qazi-muhammad-imran.png",
    ),
    Person(
        "Mufti Abdur Rashid Qasmi", "Mohtamim Darul Uloom Shutloo Rafiabad",
        "/scholars/mufti-abdur-rashid-qasmi.png",
    ),
)

internal val COMMITTEE = listOf(
    Person("Rayees Ah Magray", image = "/team/rayees-ah-magray.jpg", initials = "RM"),
    Person("Huzaif-ul-Riyaz", initials = "HR"),
    Person("Moazim Riyaz", initials = "MR"),
    Person("Hafiz Abdul Basit", initials = "AB"),
    Person("Mufti Shakeel Ah Qasmi", image = "/team/mufti-shakeel-ah-qasmi.jpg", initials = "SQ"),
    Person("Mufti Adil Ahmad Jamie", initials = "AJ"),
    Person("Mufti Asif Ah Qasmi", initials = "AQ"),
)

internal val VALUES = listOf(
    "Authenticity" to
        "Teaching rooted in classical Sunni scholarship, with clarity and care for the sources of Islam.",
    "Accessibility" to
        "Online classes and resources so students worldwide can learn, with a schedule that respects daily life.",
    "Excellence" to
        "Structured programs, qualified teachers, and regular assessment for steady progress.",
)
