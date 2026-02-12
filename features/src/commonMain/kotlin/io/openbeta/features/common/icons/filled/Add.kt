package io.openbeta.features.common.icons.filled

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.Filled.Add: ImageVector by lazy {
  ImageVector.Builder(
    name = "Filled.Add",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(19f, 13f)
    horizontalLineToRelative(-6f)
    verticalLineToRelative(6f)
    horizontalLineToRelative(-2f)
    verticalLineToRelative(-6f)
    horizontalLineTo(5f)
    verticalLineToRelative(-2f)
    horizontalLineToRelative(6f)
    verticalLineTo(5f)
    horizontalLineToRelative(2f)
    verticalLineToRelative(6f)
    horizontalLineToRelative(6f)
    verticalLineToRelative(2f)
    close()
  }.build()
}
