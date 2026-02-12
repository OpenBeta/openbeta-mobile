package io.openbeta.features.common.icons.filled

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.Filled.Height: ImageVector by lazy {
  ImageVector.Builder(
    name = "Filled.Height",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(13f, 6.99f)
    horizontalLineToRelative(3f)
    lineTo(12f, 3f)
    lineTo(8f, 6.99f)
    horizontalLineToRelative(3f)
    verticalLineToRelative(10.02f)
    horizontalLineTo(8f)
    lineTo(12f, 21f)
    lineToRelative(4f, -3.99f)
    horizontalLineToRelative(-3f)
    close()
  }.build()
}
