package io.openbeta.features.common.icons.filled

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.Filled.Landscape: ImageVector by lazy {
  ImageVector.Builder(
    name = "Filled.Landscape",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(14f, 6f)
    lineToRelative(-3.75f, 5f)
    lineToRelative(2.85f, 3.8f)
    lineToRelative(-1.6f, 1.2f)
    curveTo(9.81f, 13.75f, 7f, 10f, 7f, 10f)
    lineToRelative(-6f, 8f)
    horizontalLineToRelative(22f)
    lineTo(14f, 6f)
    close()
  }.build()
}
