package com.darsequran.academy.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.darsequran.academy.data.remote.Inspiration
import com.darsequran.academy.ui.common.ArabicText
import com.darsequran.academy.ui.common.Overline
import com.darsequran.academy.ui.common.heroButtonColors
import com.darsequran.academy.ui.theme.Brand
import com.darsequran.academy.ui.theme.FixedColors

/* The top of the website's homepage: HomeHero.tsx (for visitors) and HomeDailyInspiration.tsx. */

private val assurances = listOf("Live online classes", "Female teachers available", "Children and adults")

/** What a visitor reads first: what the academy teaches, and where to start. */
@Composable
internal fun VisitorHero(onCourses: () -> Unit, onContact: () -> Unit) {
    Column(Modifier.padding(end = 12.dp)) {
        Spacer(Modifier.height(24.dp))
        Overline("Authentic Islamic education", color = Brand.goldLight)
        Spacer(Modifier.height(10.dp))
        Text(
            buildAnnotatedString {
                append("Online Quran classes with ")
                withStyle(SpanStyle(color = Brand.goldLight)) { append("qualified teachers") }
            },
            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 34.sp, lineHeight = 38.sp),
            color = Brand.onHero,
        )
        Spacer(Modifier.height(14.dp))
        Text(
            "Quran reading, Tajweed, Hifz, Arabic and Islamic studies in live online classes on Google Meet, for " +
                "children and adults, step by step.",
            style = MaterialTheme.typography.bodyLarge,
            color = Brand.onHero.copy(alpha = 0.8f),
        )
        Spacer(Modifier.height(20.dp))
        Button(onCourses, Modifier.fillMaxWidth().height(48.dp), colors = heroButtonColors()) {
            Text("Explore courses")
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.size(18.dp))
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onContact, Modifier.fillMaxWidth().height(48.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Brand.onHero),
        ) { Text("Speak to an advisor") }
        Spacer(Modifier.height(18.dp))
        assurances.forEach { Assurance(it) }
        Spacer(Modifier.height(18.dp))
        SeekKnowledgeCard()
    }
}

@Composable
private fun Assurance(text: String) {
    Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.Check, null, tint = Brand.goldLight, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = Brand.onHeroMuted)
    }
}

// Emerald in both colour schemes, as on the website.
@Composable
private fun SeekKnowledgeCard() {
    val emerald = Brush.linearGradient(listOf(FixedColors.quoteCardEdge, Brand.heroMid, Brand.heroDeep))
    BandedCard(emerald, Brand.goldSoft.copy(alpha = 0.45f), Modifier.cornerMarks(Brand.goldLight.copy(alpha = 0.25f))) {
        val gold = Brand.goldLight
        Box(
            Modifier.size(48.dp).clip(CircleShape).background(gold.copy(alpha = 0.1f))
                .border(1.dp, gold.copy(alpha = 0.3f), CircleShape),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.AutoMirrored.Rounded.MenuBook, null, tint = gold, modifier = Modifier.size(22.dp)) }
        Spacer(Modifier.height(12.dp))
        Overline("Seek knowledge", color = gold)
        Spacer(Modifier.height(18.dp))
        ArabicText("خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ", color = FixedColors.quoteCardArabic, size = 26)
        GoldDivider(gold)
        Text(
            "“The best among you are those who learn the Quran and teach it.”",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Normal, lineHeight = 29.sp),
            color = Brand.onHero.copy(alpha = 0.9f),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        Overline("Sahih al-Bukhari · 5027", color = gold.copy(alpha = 0.7f))
    }
}

private fun Modifier.cornerMarks(color: Color) = drawBehind {
    val inset = 14.dp.toPx()
    val arm = 26.dp.toPx()
    val stroke = 1.dp.toPx()
    val end = Offset(size.width - inset, size.height - inset)
    drawLine(color, Offset(inset, inset), Offset(inset + arm, inset), stroke)
    drawLine(color, Offset(inset, inset), Offset(inset, inset + arm), stroke)
    drawLine(color, end, Offset(end.x - arm, end.y), stroke)
    drawLine(color, end, Offset(end.x, end.y - arm), stroke)
}

/** The website's "Daily wisdom": the verse or hadith of the day on a raised card with a gold band. */
@Composable
fun InspirationCard(inspiration: Inspiration, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Overline("Daily wisdom")
        Spacer(Modifier.height(6.dp))
        Text("A moment of reflection", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))
        BandedCard(SolidColor(MaterialTheme.colorScheme.surfaceContainerLowest), Brand.gold.copy(alpha = 0.25f)) {
            Overline(
                if (inspiration.kind == "HADITH") "Hadith of the day" else "Verse of the day",
                modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
            )
            // Nastaleeq's marks rise well above the cap height; leave them room.
            Spacer(Modifier.height(20.dp))
            ArabicText(inspiration.arabicText, color = MaterialTheme.colorScheme.primary, size = 25)
            GoldDivider(Brand.gold)
            Text(
                "“${inspiration.englishTranslation}”",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal, lineHeight = 26.sp),
                textAlign = TextAlign.Center,
            )
            inspiration.reference?.let {
                Spacer(Modifier.height(14.dp))
                Overline(it, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** A large rounded card with the website's gold band along its top edge. */
@Composable
private fun BandedCard(
    fill: Brush,
    outline: Color,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    val gold = Brand.goldSoft
    val band = Brush.horizontalGradient(listOf(gold.copy(alpha = 0.3f), gold, gold.copy(alpha = 0.3f)))
    Column(Modifier.fillMaxWidth().clip(shape).background(fill).border(1.dp, outline, shape).then(modifier)) {
        Box(Modifier.fillMaxWidth().height(5.dp).background(band))
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content,
        )
    }
}

private const val DIAMOND = 45f

/** The line, diamond, line between the Arabic and its translation. */
@Composable
private fun GoldDivider(gold: Color) {
    Row(
        Modifier.padding(vertical = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(width = 48.dp, height = 1.dp).background(gold.copy(alpha = 0.35f)))
        Box(Modifier.size(7.dp).rotate(DIAMOND).background(gold))
        Box(Modifier.size(width = 48.dp, height = 1.dp).background(gold.copy(alpha = 0.35f)))
    }
}
