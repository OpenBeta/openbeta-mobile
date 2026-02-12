package io.openbeta.features.common.icons.filled

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.Filled.Menu: ImageVector by lazy {
  ImageVector.Builder(
    name = "Filled.Menu",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(3f, 18f)
    horizontalLineToRelative(18f)
    verticalLineToRelative(-2f)
    horizontalLineTo(3f)
    verticalLineToRelative(2f)
    close()
    moveTo(3f, 13f)
    horizontalLineToRelative(18f)
    verticalLineToRelative(-2f)
    horizontalLineTo(3f)
    verticalLineToRelative(2f)
    close()
    moveTo(3f, 6f)
    verticalLineToRelative(2f)
    horizontalLineToRelative(18f)
    verticalLineTo(6f)
    horizontalLineTo(3f)
    close()
  }.build()
}
