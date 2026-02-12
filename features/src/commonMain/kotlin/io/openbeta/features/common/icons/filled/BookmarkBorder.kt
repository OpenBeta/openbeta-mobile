package io.openbeta.features.common.icons.filled

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.Filled.BookmarkBorder: ImageVector by lazy {
  ImageVector.Builder(
    name = "Filled.BookmarkBorder",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(17f, 3f)
    horizontalLineTo(7f)
    curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
    verticalLineToRelative(16f)
    lineToRelative(7f, -3f)
    lineToRelative(7f, 3f)
    verticalLineTo(5f)
    curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
    close()
    moveTo(17f, 18f)
    lineToRelative(-5f, -2.18f)
    lineTo(7f, 18f)
    verticalLineTo(5f)
    horizontalLineToRelative(10f)
    verticalLineToRelative(13f)
    close()
  }.build()
}
