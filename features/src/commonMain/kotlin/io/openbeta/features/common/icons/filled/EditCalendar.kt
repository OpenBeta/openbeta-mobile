package io.openbeta.features.common.icons.filled

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.Filled.EditCalendar: ImageVector by lazy {
  ImageVector.Builder(
    name = "Filled.EditCalendar",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(12f, 22f)
    horizontalLineTo(5f)
    curveToRelative(-1.11f, 0f, -2f, -0.89f, -2f, -2f)
    lineToRelative(0.01f, -14f)
    curveToRelative(0f, -1.11f, 0.88f, -2f, 1.99f, -2f)
    horizontalLineToRelative(1f)
    verticalLineTo(2f)
    horizontalLineToRelative(2f)
    verticalLineToRelative(2f)
    horizontalLineToRelative(8f)
    verticalLineTo(2f)
    horizontalLineToRelative(2f)
    verticalLineToRelative(2f)
    horizontalLineToRelative(1f)
    curveToRelative(1.1f, 0f, 2f, 0.9f, 2f, 2f)
    verticalLineToRelative(6f)
    horizontalLineToRelative(-2f)
    verticalLineToRelative(-2f)
    horizontalLineTo(5f)
    verticalLineToRelative(10f)
    horizontalLineToRelative(7f)
    verticalLineTo(22f)
    close()
    moveTo(22.84f, 16.28f)
    lineToRelative(-0.71f, 0.71f)
    lineToRelative(-2.12f, -2.12f)
    lineToRelative(0.71f, -0.71f)
    curveToRelative(0.39f, -0.39f, 1.02f, -0.39f, 1.41f, 0f)
    lineToRelative(0.71f, 0.71f)
    curveToRelative(0.39f, 0.39f, 0.39f, 1.02f, 0f, 1.41f)
    close()
    moveTo(19.3f, 15.58f)
    lineToRelative(2.12f, 2.12f)
    lineToRelative(-5.3f, 5.3f)
    horizontalLineTo(14f)
    verticalLineToRelative(-2.12f)
    lineToRelative(5.3f, -5.3f)
    close()
  }.build()
}
