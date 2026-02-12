package io.openbeta.features.common.icons.automirrored.filled

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.AutoMirrored.Filled.PlaylistAddCheck: ImageVector by lazy {
  ImageVector.Builder(
    name = "AutoMirrored.Filled.PlaylistAddCheck",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
    autoMirror = true,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(14f, 10f)
    horizontalLineTo(2f)
    verticalLineToRelative(2f)
    horizontalLineToRelative(12f)
    verticalLineToRelative(-2f)
    close()
    moveTo(14f, 6f)
    horizontalLineTo(2f)
    verticalLineToRelative(2f)
    horizontalLineToRelative(12f)
    verticalLineTo(6f)
    close()
    moveTo(2f, 16f)
    horizontalLineToRelative(8f)
    verticalLineToRelative(-2f)
    horizontalLineTo(2f)
    verticalLineToRelative(2f)
    close()
    moveTo(21.5f, 11.5f)
    lineTo(23f, 13f)
    lineToRelative(-6.99f, 7f)
    lineToRelative(-4.51f, -4.5f)
    lineTo(13f, 14f)
    lineToRelative(3.01f, 3f)
    lineToRelative(5.49f, -5.5f)
    close()
  }.build()
}
