package io.openbeta.features.common.icons.filled

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.Filled.Person: ImageVector by lazy {
  ImageVector.Builder(
    name = "Filled.Person",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(12f, 12f)
    curveToRelative(2.21f, 0f, 4f, -1.79f, 4f, -4f)
    reflectiveCurveToRelative(-1.79f, -4f, -4f, -4f)
    reflectiveCurveToRelative(-4f, 1.79f, -4f, 4f)
    reflectiveCurveToRelative(1.79f, 4f, 4f, 4f)
    close()
    moveTo(12f, 14f)
    curveToRelative(-2.67f, 0f, -8f, 1.34f, -8f, 4f)
    verticalLineToRelative(2f)
    horizontalLineToRelative(16f)
    verticalLineToRelative(-2f)
    curveToRelative(0f, -2.66f, -5.33f, -4f, -8f, -4f)
    close()
  }.build()
}
