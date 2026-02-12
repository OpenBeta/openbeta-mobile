package io.openbeta.features.common.icons.automirrored.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.AutoMirrored.Outlined.Logout: ImageVector by lazy {
  ImageVector.Builder(
    name = "AutoMirrored.Outlined.Logout",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
    autoMirror = true,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(17f, 8f)
    lineToRelative(-1.41f, 1.41f)
    lineTo(18.17f, 12f)
    horizontalLineTo(8f)
    verticalLineToRelative(2f)
    horizontalLineToRelative(10.17f)
    lineToRelative(-2.58f, 2.58f)
    lineTo(17f, 18f)
    lineToRelative(5f, -5f)
    lineTo(17f, 8f)
    close()
    moveTo(5f, 5f)
    horizontalLineToRelative(7f)
    verticalLineTo(3f)
    horizontalLineTo(5f)
    curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
    verticalLineToRelative(14f)
    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
    horizontalLineToRelative(7f)
    verticalLineToRelative(-2f)
    horizontalLineTo(5f)
    verticalLineTo(5f)
    close()
  }.build()
}
