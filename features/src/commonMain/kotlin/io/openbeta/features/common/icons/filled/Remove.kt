package io.openbeta.features.common.icons.filled

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.Filled.Remove: ImageVector by lazy {
  ImageVector.Builder(
    name = "Filled.Remove",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(19f, 13f)
    horizontalLineTo(5f)
    verticalLineToRelative(-2f)
    horizontalLineToRelative(14f)
    verticalLineToRelative(2f)
    close()
  }.build()
}
