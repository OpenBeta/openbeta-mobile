package io.openbeta.features.common

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

internal val ScrimFadeHeight = 32.dp

/**
 * Darkens the background so that white content is readable over an image. The top [ScrimFadeHeight] fades in.
 */
internal fun Modifier.scrim() = drawBehind {
  drawRect(
    Brush.verticalGradient(
      colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f)),
      endY = ScrimFadeHeight.toPx(),
    ),
  )
}
