package io.openbeta.features.common.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.Outlined.Bookmarks: ImageVector by lazy {
  ImageVector.Builder(
    name = "Outlined.Bookmarks",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(15f, 7f)
    verticalLineToRelative(12.97f)
    lineToRelative(-4.21f, -1.81f)
    lineToRelative(-0.79f, -0.34f)
    lineToRelative(-0.79f, 0.34f)
    lineTo(5f, 19.97f)
    lineTo(5f, 7f)
    horizontalLineToRelative(10f)
    moveToRelative(4f, -6f)
    lineTo(8.99f, 1f)
    curveTo(7.89f, 1f, 7f, 1.9f, 7f, 3f)
    horizontalLineToRelative(10f)
    curveToRelative(1.1f, 0f, 2f, 0.9f, 2f, 2f)
    verticalLineToRelative(13f)
    lineToRelative(2f, 1f)
    lineTo(21f, 3f)
    curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
    close()
    moveTo(15f, 5f)
    lineTo(5f, 5f)
    curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
    verticalLineToRelative(16f)
    lineToRelative(7f, -3f)
    lineToRelative(7f, 3f)
    lineTo(17f, 7f)
    curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
    close()
  }.build()
}
