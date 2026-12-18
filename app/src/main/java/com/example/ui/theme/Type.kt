package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage

// Bundled futuristic HUD fonts (used for English / ASCII HUD text)
private val BrandHudFontFamilyEn = FontFamily(
    Font(R.font.exo_2, FontWeight.Normal),
    Font(R.font.exo_2, FontWeight.Medium),
    Font(R.font.exo_2, FontWeight.SemiBold),
    Font(R.font.exo_2, FontWeight.Bold),
    Font(R.font.exo_2, FontWeight.ExtraBold)
)

private val DisplayFontFamilyEn = FontFamily(
    Font(R.font.saira, FontWeight.Normal),
    Font(R.font.saira, FontWeight.Medium),
    Font(R.font.saira, FontWeight.SemiBold),
    Font(R.font.saira, FontWeight.Bold),
    Font(R.font.saira, FontWeight.ExtraBold)
)

private val BodyFontFamilyEn = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

private val MonoFontFamilyEn = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

/**
 * Language-aware HUD FontFamilies:
 * In Polish (AppLanguage.PL), selects Android's native full-Unicode SansSerif/Monospace
 * so diacritics (ą, ć, ę, ł, ń, ó, ś, ź, ż) render with 100% uniform weight, width, and kerning
 * without fallback glyph mismatch.
 */
val BrandHudFontFamily: FontFamily
    @Composable get() = if (LocalAppLanguage.current == AppLanguage.PL) FontFamily.SansSerif else BrandHudFontFamilyEn

val DisplayFontFamily: FontFamily
    @Composable get() = if (LocalAppLanguage.current == AppLanguage.PL) FontFamily.SansSerif else DisplayFontFamilyEn

val BodyFontFamily: FontFamily
    @Composable get() = if (LocalAppLanguage.current == AppLanguage.PL) FontFamily.SansSerif else BodyFontFamilyEn

val MonoFontFamily: FontFamily
    @Composable get() = if (LocalAppLanguage.current == AppLanguage.PL) FontFamily.Monospace else MonoFontFamilyEn

fun cyberTypography(isPolish: Boolean): Typography {
    val brandFont = if (isPolish) FontFamily.SansSerif else BrandHudFontFamilyEn
    val displayFont = if (isPolish) FontFamily.SansSerif else DisplayFontFamilyEn
    val bodyFont = if (isPolish) FontFamily.SansSerif else BodyFontFamilyEn
    val monoFont = if (isPolish) FontFamily.Monospace else MonoFontFamilyEn

    return Typography(
        displaySmall = TextStyle(
            fontFamily = brandFont,
            fontWeight = FontWeight.Bold,
            fontSize = 27.sp,
            lineHeight = 33.sp,
            letterSpacing = if (isPolish) 0.8.sp else 1.3.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.Bold,
            fontSize = 23.sp,
            lineHeight = 29.sp,
            letterSpacing = if (isPolish) 0.2.sp else 0.5.sp
        ),
        headlineSmall = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            letterSpacing = if (isPolish) 0.15.sp else 0.45.sp
        ),
        titleLarge = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            letterSpacing = if (isPolish) 0.15.sp else 0.35.sp
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            letterSpacing = 0.1.sp
        ),
        titleSmall = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            lineHeight = 19.sp,
            letterSpacing = if (isPolish) 0.2.sp else 0.45.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            letterSpacing = 0.1.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = 13.5.sp,
            lineHeight = 19.sp,
            letterSpacing = 0.1.sp
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            letterSpacing = 0.12.sp
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            letterSpacing = 0.2.sp
        ),
        labelMedium = TextStyle(
            fontFamily = monoFont,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            letterSpacing = 0.35.sp
        ),
        labelSmall = TextStyle(
            fontFamily = monoFont,
            fontWeight = FontWeight.Normal,
            fontSize = 10.5.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.25.sp
        )
    )
}

val CyberTypography = cyberTypography(isPolish = false)
