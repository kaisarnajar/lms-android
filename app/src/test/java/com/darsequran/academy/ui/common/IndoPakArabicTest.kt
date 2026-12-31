package com.darsequran.academy.ui.common

import android.content.Context
import android.text.Spanned
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class IndoPakArabicTest {
    private fun render(html: String) =
        withIndoPakArabic(renderHtml(html) {}, ApplicationProvider.getApplicationContext<Context>())

    private fun marked(html: String): List<Pair<String, Float>> {
        val text = render(html)
        if (text !is Spanned) return emptyList()
        return text.getSpans(0, text.length, IndoPakSpan::class.java)
            .sortedBy { text.getSpanStart(it) }
            .map { text.substring(text.getSpanStart(it), text.getSpanEnd(it)) to it.size }
    }

    @Test
    fun aWholeArabicParagraphIsMarkedLarge() {
        val arabic = "إِنَّ لِرَبِّكَ عَلَيْكَ حَقًّا، وَلِنَفْسِكَ"
        val html = "<p>Before</p><blockquote><p>$arabic</p></blockquote><p>After</p>"
        assertEquals(listOf(arabic to 1.625f), marked(html))
    }

    @Test
    fun onlyTheArabicInsideAnEnglishSentenceIsMarked() {
        assertEquals(
            listOf("رضي الله عنه" to 1.25f, "تجويد" to 1.25f),
            marked("<p>Umar رضي الله عنه said: learn <strong>تجويد</strong> well.</p>"),
        )
    }

    @Test
    fun headingsAndListItemsKeepTheirOwnSize() {
        assertEquals(listOf("الصبر" to 1.25f), marked("<h2>الصبر</h2>"))
        assertEquals(listOf("الصبر" to 1.25f), marked("<ul><li>الصبر</li></ul>"))
    }

    @Test
    fun urduParagraphsAndEnglishAreLeftAlone() {
        assertTrue(marked("<p>ماہنامہ دارالعلوم</p>").isEmpty())
        assertTrue(marked("<p>The Prophet ﷺ said</p>").isEmpty())
        assertEquals(listOf("الحمد لله" to 1.625f), marked("<p>ماہنامہ دارالعلوم</p><p>الحمد لله</p>"))
    }

    @Test
    fun everySentenceWithArabicKeepsItsLineHeight() {
        val html = "<p>Umar رضي الله عنه said</p><p>and الصبر too</p><p>الحمد لله</p>"
        val text = render(html) as Spanned
        assertEquals(2, text.getSpans(0, text.length, SentenceLineHeight::class.java).size)
    }
}
