package io.openbeta.features.common.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.Outlined.Sell: ImageVector by lazy {
  ImageVector.Builder(
    name = "Outlined.Sell",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(21.41f, 11.58f)
    lineToRelative(-9f, -9f)
    curveTo(12.05f, 2.22f, 11.55f, 2f, 11f, 2f)
    horizontalLineTo(4f)
    curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
    verticalLineToRelative(7f)
    curveToRelative(0f, 0.55f, 0.22f, 1.05f, 0.59f, 1.42f)
    lineToRelative(9f, 9f)
    curveToRelative(0.36f, 0.36f, 0.86f, 0.58f, 1.41f, 0.58f)
    curveToRelative(0.55f, 0f, 1.05f, -0.22f, 1.41f, -0.59f)
    lineToRelative(7f, -7f)
    curveToRelative(0.37f, -0.36f, 0.59f, -0.86f, 0.59f, -1.41f)
    curveToRelative(0f, -0.55f, -0.23f, -1.06f, -0.59f, -1.42f)
    close()
    moveTo(13f, 20.01f)
    lineTo(4f, 11f)
    verticalLineTo(4f)
    horizontalLineToRelative(7f)
    lineToRelative(9f, 9f)
    lineToRelative(-7f, 7.01f)
    close()
    moveTo(6.5f, 8f)
    curveTo(7.33f, 8f, 8f, 7.33f, 8f, 6.5f)
    reflectiveCurveTo(7.33f, 5f, 6.5f, 5f)
    reflectiveCurveTo(5f, 5.67f, 5f, 6.5f)
    reflectiveCurveTo(5.67f, 8f, 6.5f, 8f)
    close()
  }.build()
}
