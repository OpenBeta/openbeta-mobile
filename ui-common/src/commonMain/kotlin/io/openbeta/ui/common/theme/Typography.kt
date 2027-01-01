package io.openbeta.ui.common.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.LineHeightStyle

// Vertical metrics of VCTR Mono, relative to the font size
private const val ASCENT = 750f / 1100
private const val DESCENT = 187f / 1100
private const val CAP_HEIGHT = 710f / 1100

internal val openBetaTypography: Typography
  @Composable
  get() = Typography().run {
    val fontFamily = vctrMonoFontFamily
    copy(
      displayLarge = displayLarge.withCenteredFont(fontFamily),
      displayMedium = displayMedium.withCenteredFont(fontFamily),
      displaySmall = displaySmall.withCenteredFont(fontFamily),
      headlineLarge = headlineLarge.withCenteredFont(fontFamily),
      headlineMedium = headlineMedium.withCenteredFont(fontFamily),
      headlineSmall = headlineSmall.withCenteredFont(fontFamily),
      titleLarge = titleLarge.withCenteredFont(fontFamily),
      titleMedium = titleMedium.withCenteredFont(fontFamily),
      titleSmall = titleSmall.withCenteredFont(fontFamily),
      bodyLarge = bodyLarge.withCenteredFont(fontFamily),
      bodyMedium = bodyMedium.withCenteredFont(fontFamily),
      bodySmall = bodySmall.withCenteredFont(fontFamily),
      labelLarge = labelLarge.withCenteredFont(fontFamily),
      labelMedium = labelMedium.withCenteredFont(fontFamily),
      labelSmall = labelSmall.withCenteredFont(fontFamily),
    )
  }

private fun TextStyle.withCenteredFont(fontFamily: FontFamily): TextStyle {
  // The letters of VCTR Mono are above the middle of its line box, so this centers the capitals instead of the box
  val relativeLineHeight = lineHeight.value / fontSize.value
  val spaceAbove = (relativeLineHeight + CAP_HEIGHT) / 2 - ASCENT
  return copy(
    fontFamily = fontFamily,
    lineHeightStyle = LineHeightStyle(
      alignment = LineHeightStyle.Alignment(topRatio = spaceAbove / (relativeLineHeight - ASCENT - DESCENT)),
      trim = LineHeightStyle.Trim.None,
    ),
  )
}
