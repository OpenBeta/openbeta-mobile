package io.openbeta.features.common.icons.filled

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.Filled.CalendarMonth: ImageVector by lazy {
  ImageVector.Builder(
    name = "Filled.CalendarMonth",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(19f, 4f)
    horizontalLineToRelative(-1f)
    verticalLineTo(2f)
    horizontalLineToRelative(-2f)
    verticalLineToRelative(2f)
    horizontalLineTo(8f)
    verticalLineTo(2f)
    horizontalLineTo(6f)
    verticalLineToRelative(2f)
    horizontalLineTo(5f)
    curveTo(3.89f, 4f, 3.01f, 4.9f, 3.01f, 6f)
    lineTo(3f, 20f)
    curveToRelative(0f, 1.1f, 0.89f, 2f, 2f, 2f)
    horizontalLineToRelative(14f)
    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
    verticalLineTo(6f)
    curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
    close()
    moveTo(19f, 20f)
    horizontalLineTo(5f)
    verticalLineTo(10f)
    horizontalLineToRelative(14f)
    verticalLineToRelative(10f)
    close()
    moveTo(19f, 8f)
    horizontalLineTo(5f)
    verticalLineTo(6f)
    horizontalLineToRelative(14f)
    verticalLineToRelative(2f)
    close()
    moveTo(9f, 14f)
    horizontalLineTo(7f)
    verticalLineToRelative(-2f)
    horizontalLineToRelative(2f)
    verticalLineToRelative(2f)
    close()
    moveTo(13f, 14f)
    horizontalLineToRelative(-2f)
    verticalLineToRelative(-2f)
    horizontalLineToRelative(2f)
    verticalLineToRelative(2f)
    close()
    moveTo(17f, 14f)
    horizontalLineToRelative(-2f)
    verticalLineToRelative(-2f)
    horizontalLineToRelative(2f)
    verticalLineToRelative(2f)
    close()
    moveTo(9f, 18f)
    horizontalLineTo(7f)
    verticalLineToRelative(-2f)
    horizontalLineToRelative(2f)
    verticalLineToRelative(2f)
    close()
    moveTo(13f, 18f)
    horizontalLineToRelative(-2f)
    verticalLineToRelative(-2f)
    horizontalLineToRelative(2f)
    verticalLineToRelative(2f)
    close()
    moveTo(17f, 18f)
    horizontalLineToRelative(-2f)
    verticalLineToRelative(-2f)
    horizontalLineToRelative(2f)
    verticalLineToRelative(2f)
    close()
  }.build()
}
