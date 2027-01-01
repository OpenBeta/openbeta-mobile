package io.openbeta.features.common.icons.filled

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.Filled.Star: ImageVector by lazy {
  ImageVector.Builder(
    name = "Filled.Star",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(12f, 17.27f)
    lineTo(18.18f, 21f)
    lineToRelative(-1.64f, -7.03f)
    lineTo(22f, 9.24f)
    lineToRelative(-7.19f, -0.61f)
    lineTo(12f, 2f)
    lineTo(9.19f, 8.63f)
    lineTo(2f, 9.24f)
    lineToRelative(5.46f, 4.73f)
    lineTo(5.82f, 21f)
    close()
  }.build()
}
