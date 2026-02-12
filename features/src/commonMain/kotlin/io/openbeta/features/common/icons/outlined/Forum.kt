package io.openbeta.features.common.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.Outlined.Forum: ImageVector by lazy {
  ImageVector.Builder(
    name = "Outlined.Forum",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(15f, 4f)
    verticalLineToRelative(7f)
    horizontalLineTo(5.17f)
    lineTo(4f, 12.17f)
    verticalLineTo(4f)
    horizontalLineToRelative(11f)
    moveToRelative(1f, -2f)
    horizontalLineTo(3f)
    curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
    verticalLineToRelative(14f)
    lineToRelative(4f, -4f)
    horizontalLineToRelative(10f)
    curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
    verticalLineTo(3f)
    curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
    close()
    moveTo(21f, 6f)
    horizontalLineToRelative(-2f)
    verticalLineToRelative(9f)
    horizontalLineTo(6f)
    verticalLineToRelative(2f)
    curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
    horizontalLineToRelative(11f)
    lineToRelative(4f, 4f)
    verticalLineTo(7f)
    curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
    close()
  }.build()
}
