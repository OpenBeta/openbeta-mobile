package io.openbeta.features.common.icons.filled

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.Filled.Home: ImageVector by lazy {
  ImageVector.Builder(
    name = "Filled.Home",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(10f, 20f)
    verticalLineToRelative(-6f)
    horizontalLineToRelative(4f)
    verticalLineToRelative(6f)
    horizontalLineToRelative(5f)
    verticalLineToRelative(-8f)
    horizontalLineToRelative(3f)
    lineTo(12f, 3f)
    lineTo(2f, 12f)
    horizontalLineToRelative(3f)
    verticalLineToRelative(8f)
    close()
  }.build()
}
