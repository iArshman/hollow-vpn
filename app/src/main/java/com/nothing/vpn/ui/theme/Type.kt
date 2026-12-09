package com.nothing.vpn.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.nothing.vpn.R

@OptIn(ExperimentalTextApi::class)
private fun dotoFont(weight: FontWeight, wght: Int) = Font(
    resId = R.font.doto,
    weight = weight,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(wght),
        FontVariation.Setting("ROND", 100f)
    )
)

val DotoDisplayFamily = FontFamily(
    dotoFont(FontWeight.Normal, 400),
    dotoFont(FontWeight.Medium, 500),
    dotoFont(FontWeight.SemiBold, 500),
    dotoFont(FontWeight.Bold, 500),
    dotoFont(FontWeight.ExtraBold, 500)
)

val GeistFamily = FontFamily(
    Font(R.font.geist_regular, FontWeight.Normal),
    Font(R.font.geist_regular, FontWeight.Medium),
    Font(R.font.geist_semibold, FontWeight.SemiBold),
    Font(R.font.geist_semibold, FontWeight.Bold)
)

val GeistMonoFamily = FontFamily(
    Font(R.font.geist_mono_regular, FontWeight.Normal),
    Font(R.font.geist_mono_medium, FontWeight.Medium),
    Font(R.font.geist_mono_medium, FontWeight.SemiBold),
    Font(R.font.geist_mono_medium, FontWeight.Bold)
)

val NothingSansFamily: FontFamily = GeistFamily
val NothingMonoFamily: FontFamily = GeistMonoFamily

private fun style(
    family: FontFamily,
    size: Int,
    weight: FontWeight,
    line: Int,
    spacingEm: Float = 0f
) = TextStyle(
    fontFamily = family,
    fontSize = size.sp,
    fontWeight = weight,
    lineHeight = line.sp,
    letterSpacing = spacingEm.em
)

object NothingText {
    val Display = style(DotoDisplayFamily, 40, FontWeight.Medium, 44)
    val NumeralLg = style(DotoDisplayFamily, 32, FontWeight.Medium, 36)
    val NumeralMd = style(DotoDisplayFamily, 24, FontWeight.Medium, 28)
    val NumeralSm = style(DotoDisplayFamily, 20, FontWeight.Medium, 24)

    val Headline = style(GeistFamily, 32, FontWeight.SemiBold, 38)
    val Heading = style(GeistFamily, 20, FontWeight.SemiBold, 24)
    val Subheadline = style(GeistFamily, 20, FontWeight.SemiBold, 24)

    val Body = style(GeistFamily, 16, FontWeight.Normal, 24)
    val BodyBold = style(GeistFamily, 16, FontWeight.SemiBold, 24)
    val BodyMedium = style(GeistFamily, 16, FontWeight.Normal, 24)
    val Small = style(GeistFamily, 14, FontWeight.Normal, 20)
    val SmallMedium = style(GeistFamily, 14, FontWeight.Normal, 20)

    val Section = style(GeistMonoFamily, 11, FontWeight.Medium, 16, 0.10f)
    val Label = style(GeistMonoFamily, 11, FontWeight.Medium, 16, 0.08f)
    val Caption = style(GeistMonoFamily, 11, FontWeight.Normal, 16, 0.02f)
    val Data = style(GeistMonoFamily, 14, FontWeight.Normal, 20)
    val Button = style(GeistMonoFamily, 14, FontWeight.Medium, 20, 0.05f)
    val ButtonSmall = style(GeistMonoFamily, 11, FontWeight.Medium, 16, 0.06f)
}

val Typography = Typography(
    displayLarge = NothingText.Display, displayMedium = NothingText.NumeralLg, displaySmall = NothingText.NumeralMd,
    headlineLarge = NothingText.Headline, headlineMedium = NothingText.Heading, headlineSmall = NothingText.Heading,
    titleLarge = NothingText.Heading, titleMedium = NothingText.BodyBold, titleSmall = NothingText.Small,
    bodyLarge = NothingText.Body, bodyMedium = NothingText.Body, bodySmall = NothingText.Small,
    labelLarge = NothingText.Button, labelMedium = NothingText.Label, labelSmall = NothingText.Label
)
