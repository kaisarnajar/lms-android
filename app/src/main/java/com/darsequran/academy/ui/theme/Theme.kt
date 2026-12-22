package com.darsequran.academy.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import android.app.Activity
import androidx.core.graphics.drawable.toDrawable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Brand colours outside the Material roles: emerald surfaces, gold accents, status tones (app/globals.css). */
@Immutable
data class BrandColors(
    /** Gold for text and icons on light surfaces (`--gold`). */
    val gold: Color,
    /** Decorative gold and gold buttons on emerald (`--gold-bright`). */
    val goldSoft: Color = Color(0xFFD8AE45),
    /** Gold text on emerald (`--gold-light`). */
    val goldLight: Color = Color(0xFFE7C76A),
    /** Text on a gold surface: the deep emerald. */
    val onGold: Color = Color(0xFF073D2D),
    /** The hero gradient, corner to corner: [hero], [heroMid], [heroDeep]. The same in both colour schemes. */
    val hero: Color = Color(0xFF073D2D),
    val heroMid: Color = Color(0xFF0A4936),
    val heroDeep: Color = Color(0xFF042A1F),
    val onHero: Color = Color.White,
    /** Secondary text on the hero (`text-white/75`). */
    val onHeroMuted: Color = Color.White.copy(alpha = 0.75f),
    /** The solid gold button (`btn-gold-solid`), and the text on it. */
    val goldSolid: Color,
    val onGoldSolid: Color,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val outlineSoft: Color,
    /** Call-to-action buttons: solid emerald with white text (`--primary-solid`), the same in both schemes. */
    val cta: Color = Color(0xFF0A4936),
    val onCta: Color = Color.White,
)

private val LightBrand = BrandColors(
    gold = Color(0xFF96700F),
    goldSolid = Color(0xFF96700F),
    onGoldSolid = Color.White,
    success = Color(0xFF064E3B),
    successContainer = Color(0xFFD1FAE5),
    warning = Color(0xFF78350F),
    warningContainer = Color(0xFFFEF3C7), // the website's #fffbeb is lost on the app's ivory cards
    // The website's info tone is violet.
    info = Color(0xFF4C1D95),
    infoContainer = Color(0xFFEDE9FE),
    danger = Color(0xFF7F1D1D),
    dangerContainer = Color(0xFFFEE2E2),
    outlineSoft = Color(0xFFE2DAC6),
)

private val DarkBrand = BrandColors(
    gold = Color(0xFFE2BD58),
    goldSolid = Color(0xFFE2BD58),
    onGoldSolid = Color(0xFF073D2D),
    success = Color(0xFFD1FAE5),
    successContainer = Color(0xFF064E3B),
    warning = Color(0xFFFEF3C7),
    warningContainer = Color(0xFF451A03),
    info = Color(0xFFEDE9FE),
    infoContainer = Color(0xFF2E1065),
    danger = Color(0xFFFEE2E2),
    dangerContainer = Color(0xFF450A0A),
    outlineSoft = Color(0xFF30463A),
)

/** The website's light tokens: ivory paper, warm cards, emerald and gold. */
private val LightScheme = lightColorScheme(
    primary = Color(0xFF0A4936),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF1EAD8), // --accent-muted, with emerald text
    onPrimaryContainer = Color(0xFF0A4936),
    secondary = Color(0xFF96700F),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF1EAD8),
    onSecondaryContainer = Color(0xFF765508),
    tertiary = Color(0xFF11634B),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = Color(0xFF064E3B),
    background = Color(0xFFF7F4EC),
    onBackground = Color(0xFF18251F),
    surface = Color(0xFFF7F4EC),
    onSurface = Color(0xFF18251F),
    surfaceVariant = Color(0xFFEBE5D6),
    onSurfaceVariant = Color(0xFF59665F),
    surfaceContainerLowest = Color(0xFFFFFDF8), // --surface: cards and fields
    surfaceContainerLow = Color(0xFFFBF8F0),
    surfaceContainer = Color(0xFFF4F0E5), // --surface-muted
    surfaceContainerHigh = Color(0xFFF1EAD8),
    surfaceContainerHighest = Color(0xFFEBE5D6),
    outline = Color(0xFFB5AA8E), // the website's --input-border, darker so fields keep a visible edge
    outlineVariant = Color(0xFFE2DAC6),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
    inverseSurface = Color(0xFF14221B),
    inverseOnSurface = Color(0xFFEDF3EE),
    inversePrimary = Color(0xFFB7D9C8),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFB7D9C8),
    onPrimary = Color(0xFF073D2D),
    primaryContainer = Color(0xFF292515),
    onPrimaryContainer = Color(0xFFB7D9C8),
    secondary = Color(0xFFE2BD58),
    onSecondary = Color(0xFF073D2D),
    secondaryContainer = Color(0xFF292515),
    onSecondaryContainer = Color(0xFFF0D587),
    tertiary = Color(0xFFD3E9DD),
    onTertiary = Color(0xFF073D2D),
    tertiaryContainer = Color(0xFF064E3B),
    onTertiaryContainer = Color(0xFFD1FAE5),
    background = Color(0xFF0D1713),
    onBackground = Color(0xFFEDF3EE),
    surface = Color(0xFF0D1713),
    onSurface = Color(0xFFEDF3EE),
    surfaceVariant = Color(0xFF24382E),
    onSurfaceVariant = Color(0xFFAAB8B0),
    surfaceContainerLowest = Color(0xFF14221B),
    surfaceContainerLow = Color(0xFF14221B),
    surfaceContainer = Color(0xFF1A2A22),
    surfaceContainerHigh = Color(0xFF1F3228),
    surfaceContainerHighest = Color(0xFF24382E),
    outline = Color(0xFF5A7265),
    outlineVariant = Color(0xFF30463A),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF450A0A),
    onErrorContainer = Color(0xFFFEE2E2),
    inverseSurface = Color(0xFFEDF3EE),
    inverseOnSurface = Color(0xFF14221B),
    inversePrimary = Color(0xFF0A4936),
)

/** The website's corners: fields 10dp, buttons 8dp (rounded-lg), cards 14dp (--radius-card), dialogs 16dp. */
val AcademyShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(16.dp),
)

val LocalBrand = staticCompositionLocalOf { LightBrand }

/** Shortcut: `Brand.gold` inside composables. */
val Brand: BrandColors
    @Composable get() = LocalBrand.current

@Composable
fun AcademyTheme(themeSetting: String = "system", content: @Composable () -> Unit) {
    val dark = when (themeSetting) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }
    val heroes = remember { HeroTracker() }
    val lightIcons = !dark && heroes.count == 0
    val view = LocalView.current
    val scheme = if (dark) DarkScheme else LightScheme
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            // The window behind the content follows the in-app choice too (its XML colour follows the phone's
            // setting), so screen transitions don't flash the other theme.
            window.setBackgroundDrawable(scheme.background.toArgb().toDrawable())
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = lightIcons
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
    CompositionLocalProvider(LocalBrand provides if (dark) DarkBrand else LightBrand, LocalHeroes provides heroes) {
        MaterialTheme(
            colorScheme = scheme,
            typography = AcademyTypography,
            shapes = AcademyShapes,
            content = content,
        )
    }
}

/** Counts the dark heroes drawn under the status bar, so its icons turn light only while one is showing. */
class HeroTracker {
    var count by mutableIntStateOf(0)
}

val LocalHeroes = staticCompositionLocalOf { HeroTracker() }

/** Call from a screen whose dark hero sits under the status bar. */
@Composable
fun HeroUnderStatusBar() {
    val heroes = LocalHeroes.current
    DisposableEffect(heroes) {
        heroes.count++
        onDispose { heroes.count-- }
    }
}

/** Colours that are the same in both schemes: the hero's ivory card, the experience band and WhatsApp's green. */
object FixedColors {
    val ivory = Color(0xFFFFFDF8)
    val ivoryTile = Color(0xFFF1EAD8)
    val onIvory = Color(0xFF18251F)
    val onIvoryMuted = Color(0xFF59665F)
    val ivoryGold = Color(0xFF96700F)
    val bandEdge = Color(0xFFB78A2A)
    val whatsApp = Color(0xFF25D366)

    /** Course pictures: the dark edge, and the glow behind the icon by kind of course. */
    val thumbnail = Color(0xFF0A1214)
    val glowQuran = Color(0xFF0D9488)
    val glowHadith = Color(0xFFD97706)
    val glowIslamic = Color(0xFF6366F1)
    val glowArabic = Color(0xFF0284C7)
    val glowFiqh = Color(0xFF4F46E5)
    val glowAqeedah = Color(0xFFF43F5E)
    val glowDuas = Color(0xFF10B981)
    val glowOther = Color(0xFF64748B)
}
