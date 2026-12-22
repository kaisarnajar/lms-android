package com.darsequran.academy.ui.courses

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.darsequran.academy.R
import com.darsequran.academy.ui.theme.FixedColors

/**
 * The website's course pictures (components/courses/CourseThumbnail.tsx, utils/flaticon-course-icons.ts): an icon and
 * a glow for each kind of course. The first word found in the category decides, so the order here is the website's.
 * Icons from flaticon.com by Freepik, Magnific and HussainDev-Icon.
 */
internal enum class CourseKind(vararg val words: String, @param:DrawableRes val icon: Int, val glow: Color) {
    Tajweed("tajweed", icon = R.drawable.course_quran_tajweed, glow = FixedColors.glowQuran),
    Seerah("seerah", icon = R.drawable.course_prophets_mosque, glow = FixedColors.glowIslamic),
    Arabic("arabic", icon = R.drawable.course_arabic_language, glow = FixedColors.glowArabic),
    Hifz("hifz", icon = R.drawable.course_tasbih, glow = FixedColors.glowQuran),
    Quran("quran", icon = R.drawable.course_quran, glow = FixedColors.glowQuran),
    Fiqh("fiqh", icon = R.drawable.course_scales, glow = FixedColors.glowFiqh),
    Tafsir("tafsir", icon = R.drawable.course_tafsir_book, glow = FixedColors.glowHadith),
    Aqeedah("aqeedah", icon = R.drawable.course_crescent, glow = FixedColors.glowAqeedah),
    Hadith("hadith", icon = R.drawable.course_hadist, glow = FixedColors.glowHadith),
    Duas("duas", "adhkar", icon = R.drawable.course_praying_hands, glow = FixedColors.glowDuas),
    Islamic("islamic", icon = R.drawable.course_kaaba, glow = FixedColors.glowIslamic),
    Other(icon = R.drawable.course_mosque, glow = FixedColors.glowOther),
    ;

    companion object {
        fun of(category: String): CourseKind =
            entries.firstOrNull { kind -> kind.words.any { category.contains(it, ignoreCase = true) } } ?: Other
    }
}
