package com.darsequran.academy.ui.common

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.text.style.BulletSpan
import android.text.style.LineHeightSpan
import android.text.style.MetricAffectingSpan
import android.text.style.RelativeSizeSpan
import androidx.core.content.res.ResourcesCompat
import com.darsequran.academy.R

// The website's rehype-indo-pak-arabic.ts: the same letters, sizes and rules.

private val ARABIC_RUN = Regex("[\\u0600-\\u06FF]+(?:[\\s\\u00A0]+[\\u0600-\\u06FF]+)*")
private val URDU_LETTER = Regex("[ٹڈڑںےۓہھگچپ]")
private const val PARAGRAPH_SIZE = 1.625f
private const val INLINE_SIZE = 1.25f

internal class IndoPakSpan(private val face: Typeface?, val size: Float) : MetricAffectingSpan() {
    override fun updateMeasureState(paint: TextPaint) = set(paint)
    override fun updateDrawState(paint: TextPaint) = set(paint)

    // The face has one weight and no italic, so bold and italic from the text around it are dropped.
    private fun set(paint: TextPaint) {
        paint.typeface = face
        paint.isFakeBoldText = false
        paint.textSkewX = 0f
        paint.textSize *= size
    }
}

// The face is taller than the text around it; a sentence keeps its own line height, as on the website.
internal class SentenceLineHeight : LineHeightSpan.WithDensity {
    override fun chooseHeight(
        text: CharSequence?, start: Int, end: Int, spanstartv: Int, lineHeight: Int, fm: Paint.FontMetricsInt,
    ) = Unit

    override fun chooseHeight(
        text: CharSequence?, start: Int, end: Int, spanstartv: Int, lineHeight: Int, fm: Paint.FontMetricsInt,
        paint: TextPaint,
    ) {
        paint.getFontMetricsInt(fm)
    }
}

// Whole Arabic paragraphs, or the Arabic inside a sentence; Urdu is left alone.
internal fun withIndoPakArabic(text: CharSequence, context: Context): CharSequence {
    if (!ARABIC_RUN.containsMatchIn(text)) return text
    val face = ResourcesCompat.getFont(context, R.font.indopak_nastaleeq)
    val styled = SpannableStringBuilder(text)
    var start = 0
    text.split('\n').forEach { line ->
        markArabic(styled, line, start, face)
        start += line.length + 1
    }
    return styled
}

private fun markArabic(text: SpannableStringBuilder, line: String, start: Int, face: Typeface?) {
    val runs = ARABIC_RUN.findAll(line).map { it.range }.toList()
    if (runs.isEmpty() || URDU_LETTER.containsMatchIn(line)) return
    val end = start + line.length
    val heading = text.getSpans(start, end, RelativeSizeSpan::class.java).isNotEmpty()
    val listItem = text.getSpans(start, end, BulletSpan::class.java).isNotEmpty()
    fun mark(range: IntRange, size: Float) =
        text.setSpan(IndoPakSpan(face, size), start + range.first, start + range.last + 1, EXCLUSIVE)

    if (!heading && !listItem && line.none(::isLatin)) {
        mark(line.indices, PARAGRAPH_SIZE)
        return
    }
    runs.forEach { mark(it, INLINE_SIZE) }
    if (!heading) text.setSpan(SentenceLineHeight(), start, end, EXCLUSIVE)
}

private const val EXCLUSIVE = Spanned.SPAN_EXCLUSIVE_EXCLUSIVE

private fun isLatin(char: Char) = Character.UnicodeScript.of(char.code) == Character.UnicodeScript.LATIN
