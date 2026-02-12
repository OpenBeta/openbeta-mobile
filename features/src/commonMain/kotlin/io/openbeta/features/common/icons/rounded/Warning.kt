package io.openbeta.features.common.icons.rounded

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.Rounded.Warning: ImageVector by lazy {
  ImageVector.Builder(
    name = "Rounded.Warning",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(4.47f, 21f)
    horizontalLineToRelative(15.06f)
    curveToRelative(1.54f, 0f, 2.5f, -1.67f, 1.73f, -3f)
    lineTo(13.73f, 4.99f)
    curveToRelative(-0.77f, -1.33f, -2.69f, -1.33f, -3.46f, 0f)
    lineTo(2.74f, 18f)
    curveToRelative(-0.77f, 1.33f, 0.19f, 3f, 1.73f, 3f)
    close()
    moveTo(13f, 18f)
    horizontalLineToRelative(-2f)
    verticalLineToRelative(-2f)
    horizontalLineToRelative(2f)
    verticalLineToRelative(2f)
    close()
    moveTo(13f, 14f)
    horizontalLineToRelative(-2f)
    verticalLineToRelative(-4f)
    horizontalLineToRelative(2f)
    verticalLineToRelative(4f)
    close()
  }.build()
}
