@file:OptIn(ExperimentalTextApi::class, ExperimentalTextApi::class, ExperimentalTextApi::class)

package com.junkfood.seal.ui.theme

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

private fun TextStyle.dot(): TextStyle = copy(fontFamily = DotFontFamily).applyTextDirection()

val Typography =
    Typography().run {
        copy(
            bodyLarge = bodyLarge.applyLinebreak().applyTextDirection(),
            bodyMedium = bodyMedium.applyLinebreak().applyTextDirection(),
            bodySmall = bodySmall.applyLinebreak().applyTextDirection(),
            titleLarge = titleLarge.dot(),
            titleMedium = titleMedium.dot(),
            titleSmall = titleSmall.applyTextDirection(),
            headlineSmall = headlineSmall.dot(),
            headlineMedium = headlineMedium.dot(),
            headlineLarge = headlineLarge.dot(),
            displaySmall = displaySmall.dot(),
            displayMedium = displayMedium.dot(),
            displayLarge = displayLarge.dot(),
            labelLarge = labelLarge.applyTextDirection(),
            labelMedium = labelMedium.applyTextDirection(),
            labelSmall = labelSmall.applyTextDirection(),
        )
    }

private fun TextStyle.applyLinebreak(): TextStyle = this.copy(lineBreak = LineBreak.Paragraph)

private fun TextStyle.applyTextDirection(): TextStyle =
    this.copy(textDirection = TextDirection.Content)
