@file:OptIn(ExperimentalTextApi::class, ExperimentalTextApi::class, ExperimentalTextApi::class)

package com.junkfood.seal.ui.theme

import androidx.compose.ui.text.font.FontWeight
import com.junkfood.seal.R
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Font
import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextDirection

/** Dot-matrix face: headings and short labels only, it is illegible as body text. */
val DotFontFamily = FontFamily(Font(R.font.nothing_dot))

val UiFontFamily =
    FontFamily(
        Font(R.font.geist_regular, FontWeight.Normal),
        Font(R.font.geist_medium, FontWeight.Medium),
        Font(R.font.geist_semibold, FontWeight.SemiBold),
        Font(R.font.geist_bold, FontWeight.Bold),
    )
val MonoFontFamily = FontFamily(Font(R.font.space_mono))

private fun TextStyle.ui(): TextStyle = copy(fontFamily = UiFontFamily).applyTextDirection()

private fun TextStyle.mono(): TextStyle = copy(fontFamily = MonoFontFamily).applyTextDirection()

private fun TextStyle.dot(): TextStyle = copy(fontFamily = DotFontFamily).applyTextDirection()

val Typography =
    Typography().run {
        copy(
            bodyLarge = bodyLarge.applyLinebreak().ui(),
            bodyMedium = bodyMedium.applyLinebreak().ui(),
            bodySmall = bodySmall.applyLinebreak().ui(),
            titleLarge = titleLarge.ui(),
            titleMedium = titleMedium.ui(),
            titleSmall = titleSmall.ui(),
            headlineSmall = headlineSmall.ui(),
            headlineMedium = headlineMedium.ui(),
            headlineLarge = headlineLarge.ui(),
            displaySmall = displaySmall.dot(),
            displayMedium = displayMedium.dot(),
            displayLarge = displayLarge.dot(),
            labelLarge = labelLarge.ui(),
            labelMedium = labelMedium.mono(),
            labelSmall = labelSmall.mono(),
        )
    }

private fun TextStyle.applyLinebreak(): TextStyle = this.copy(lineBreak = LineBreak.Paragraph)

private fun TextStyle.applyTextDirection(): TextStyle =
    this.copy(textDirection = TextDirection.Content)
