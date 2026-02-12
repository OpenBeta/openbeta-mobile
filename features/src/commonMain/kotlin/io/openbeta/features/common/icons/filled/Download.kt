package io.openbeta.features.common.icons.filled

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.Filled.Download: ImageVector by lazy {
  ImageVector.Builder(
    name = "Filled.Download",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(19f, 9f)
    horizontalLineToRelative(-4f)
    verticalLineTo(3f)
    horizontalLineTo(9f)
    verticalLineToRelative(6f)
    horizontalLineTo(5f)
    lineToRelative(7f, 7f)
    lineToRelative(7f, -7f)
    close()
    moveTo(5f, 18f)
    verticalLineToRelative(2f)
    horizontalLineToRelative(14f)
    verticalLineToRelative(-2f)
    horizontalLineTo(5f)
    close()
  }.build()
}
