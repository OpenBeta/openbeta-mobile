package io.openbeta.features.common.icons.filled

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.Filled.AddAPhoto: ImageVector by lazy {
  ImageVector.Builder(
    name = "Filled.AddAPhoto",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(3f, 4f)
    verticalLineTo(1f)
    horizontalLineToRelative(2f)
    verticalLineToRelative(3f)
    horizontalLineToRelative(3f)
    verticalLineToRelative(2f)
    horizontalLineTo(5f)
    verticalLineToRelative(3f)
    horizontalLineTo(3f)
    verticalLineTo(6f)
    horizontalLineTo(0f)
    verticalLineTo(4f)
    horizontalLineToRelative(3f)
    close()
    moveTo(6f, 10f)
    verticalLineTo(7f)
    horizontalLineToRelative(3f)
    verticalLineTo(4f)
    horizontalLineToRelative(7f)
    lineToRelative(1.83f, 2f)
    horizontalLineTo(21f)
    curveToRelative(1.1f, 0f, 2f, 0.9f, 2f, 2f)
    verticalLineToRelative(12f)
    curveToRelative(0f, 1.1f, -0.9f, 2f, -2f, 2f)
    horizontalLineTo(7f)
    curveToRelative(-1.1f, 0f, -2f, -0.9f, -2f, -2f)
    verticalLineTo(10f)
    horizontalLineToRelative(1f)
    close()
    moveTo(14f, 19f)
    curveToRelative(2.76f, 0f, 5f, -2.24f, 5f, -5f)
    reflectiveCurveToRelative(-2.24f, -5f, -5f, -5f)
    reflectiveCurveToRelative(-5f, 2.24f, -5f, 5f)
    reflectiveCurveToRelative(2.24f, 5f, 5f, 5f)
    close()
    moveTo(14f, 11.2f)
    curveToRelative(1.53f, 0f, 2.8f, 1.27f, 2.8f, 2.8f)
    reflectiveCurveToRelative(-1.27f, 2.8f, -2.8f, 2.8f)
    reflectiveCurveToRelative(-2.8f, -1.27f, -2.8f, -2.8f)
    reflectiveCurveToRelative(1.27f, -2.8f, 2.8f, -2.8f)
    close()
  }.build()
}
