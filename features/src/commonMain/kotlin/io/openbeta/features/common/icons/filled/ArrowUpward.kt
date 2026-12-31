package io.openbeta.features.common.icons.filled

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.Filled.ArrowUpward: ImageVector by lazy {
  ImageVector.Builder(
    name = "Filled.ArrowUpward",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(4f, 12f)
    lineToRelative(1.41f, 1.41f)
    lineTo(11f, 7.83f)
    verticalLineTo(20f)
    horizontalLineToRelative(2f)
    verticalLineTo(7.83f)
    lineToRelative(5.58f, 5.59f)
    lineTo(20f, 12f)
    lineToRelative(-8f, -8f)
    lineToRelative(-8f, 8f)
    close()
  }.build()
}
