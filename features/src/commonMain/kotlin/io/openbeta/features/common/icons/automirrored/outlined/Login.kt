package io.openbeta.features.common.icons.automirrored.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.AutoMirrored.Outlined.Login: ImageVector by lazy {
  ImageVector.Builder(
    name = "AutoMirrored.Outlined.Login",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
    autoMirror = true,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(11f, 7f)
    lineTo(9.6f, 8.4f)
    lineToRelative(2.6f, 2.6f)
    horizontalLineTo(2f)
    verticalLineToRelative(2f)
    horizontalLineToRelative(10.2f)
    lineToRelative(-2.6f, 2.6f)
    lineTo(11f, 17f)
    lineToRelative(5f, -5f)
    lineTo(11f, 7f)
    close()
    moveTo(20f, 19f)
    horizontalLineTo(12f)
    verticalLineToRelative(2f)
    horizontalLineToRelative(8f)
    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
    verticalLineTo(5f)
    curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
    horizontalLineToRelative(-8f)
    verticalLineToRelative(2f)
    horizontalLineToRelative(8f)
    verticalLineTo(19f)
    close()
  }.build()
}
