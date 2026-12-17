package io.openbeta.features.common.icons.filled

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.Filled.DownloadDone: ImageVector by lazy {
  ImageVector.Builder(
    name = "Filled.DownloadDone",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(5f, 18f)
    horizontalLineToRelative(14f)
    verticalLineToRelative(2f)
    horizontalLineTo(5f)
    close()
    moveTo(9.6f, 15.3f)
    lineTo(5f, 10.7f)
    lineToRelative(2f, -1.9f)
    lineToRelative(2.6f, 2.6f)
    lineTo(17f, 4f)
    lineToRelative(2f, 2f)
    lineToRelative(-9.4f, 9.3f)
    close()
  }.build()
}
