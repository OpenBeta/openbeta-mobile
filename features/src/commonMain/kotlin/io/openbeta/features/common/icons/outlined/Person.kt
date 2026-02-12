package io.openbeta.features.common.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.Outlined.Person: ImageVector by lazy {
  ImageVector.Builder(
    name = "Outlined.Person",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(12f, 6f)
    curveToRelative(1.1f, 0f, 2f, 0.9f, 2f, 2f)
    reflectiveCurveToRelative(-0.9f, 2f, -2f, 2f)
    reflectiveCurveToRelative(-2f, -0.9f, -2f, -2f)
    reflectiveCurveToRelative(0.9f, -2f, 2f, -2f)
    moveToRelative(0f, 9f)
    curveToRelative(2.97f, 0f, 6.1f, 1.46f, 6.1f, 2f)
    verticalLineToRelative(1f)
    horizontalLineTo(5.9f)
    verticalLineToRelative(-1f)
    curveToRelative(0f, -0.54f, 3.13f, -2f, 6.1f, -2f)
    moveTo(12f, 4f)
    curveTo(9.79f, 4f, 8f, 5.79f, 8f, 8f)
    reflectiveCurveToRelative(1.79f, 4f, 4f, 4f)
    reflectiveCurveToRelative(4f, -1.79f, 4f, -4f)
    reflectiveCurveToRelative(-1.79f, -4f, -4f, -4f)
    close()
    moveTo(12f, 13f)
    curveToRelative(-2.67f, 0f, -8f, 1.34f, -8f, 4f)
    verticalLineToRelative(3f)
    horizontalLineToRelative(16f)
    verticalLineToRelative(-3f)
    curveToRelative(0f, -2.66f, -5.33f, -4f, -8f, -4f)
    close()
  }.build()
}
