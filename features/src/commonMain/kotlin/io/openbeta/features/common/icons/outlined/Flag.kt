package io.openbeta.features.common.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.Outlined.Flag: ImageVector by lazy {
  ImageVector.Builder(
    name = "Outlined.Flag",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(14f, 6f)
    lineToRelative(-1f, -2f)
    horizontalLineTo(5f)
    verticalLineToRelative(17f)
    horizontalLineToRelative(2f)
    verticalLineToRelative(-7f)
    horizontalLineToRelative(5f)
    lineToRelative(1f, 2f)
    horizontalLineToRelative(7f)
    verticalLineTo(6f)
    horizontalLineToRelative(-6f)
    close()
    moveTo(18f, 14f)
    horizontalLineToRelative(-4f)
    lineToRelative(-1f, -2f)
    horizontalLineTo(7f)
    verticalLineTo(6f)
    horizontalLineToRelative(5f)
    lineToRelative(1f, 2f)
    horizontalLineToRelative(5f)
    verticalLineToRelative(6f)
    close()
  }.build()
}
