package io.openbeta.features.common.icons.automirrored.filled

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.AutoMirrored.Filled.ListAlt: ImageVector by lazy {
  ImageVector.Builder(
    name = "AutoMirrored.Filled.ListAlt",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
    autoMirror = true,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(19f, 5f)
    verticalLineToRelative(14f)
    horizontalLineTo(5f)
    verticalLineTo(5f)
    horizontalLineToRelative(14f)
    moveToRelative(1.1f, -2f)
    horizontalLineTo(3.9f)
    curveToRelative(-0.5f, 0f, -0.9f, 0.4f, -0.9f, 0.9f)
    verticalLineToRelative(16.2f)
    curveToRelative(0f, 0.4f, 0.4f, 0.9f, 0.9f, 0.9f)
    horizontalLineToRelative(16.2f)
    curveToRelative(0.4f, 0f, 0.9f, -0.5f, 0.9f, -0.9f)
    verticalLineTo(3.9f)
    curveToRelative(0f, -0.5f, -0.5f, -0.9f, -0.9f, -0.9f)
    close()
    moveTo(11f, 7f)
    horizontalLineToRelative(6f)
    verticalLineToRelative(2f)
    horizontalLineToRelative(-6f)
    verticalLineTo(7f)
    close()
    moveTo(11f, 11f)
    horizontalLineToRelative(6f)
    verticalLineToRelative(2f)
    horizontalLineToRelative(-6f)
    verticalLineToRelative(-2f)
    close()
    moveTo(11f, 15f)
    horizontalLineToRelative(6f)
    verticalLineToRelative(2f)
    horizontalLineToRelative(-6f)
    close()
    moveTo(7f, 7f)
    horizontalLineToRelative(2f)
    verticalLineToRelative(2f)
    horizontalLineTo(7f)
    close()
    moveTo(7f, 11f)
    horizontalLineToRelative(2f)
    verticalLineToRelative(2f)
    horizontalLineTo(7f)
    close()
    moveTo(7f, 15f)
    horizontalLineToRelative(2f)
    verticalLineToRelative(2f)
    horizontalLineTo(7f)
    close()
  }.build()
}
