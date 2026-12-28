package io.openbeta.features.common.icons.filled

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.Filled.BoltHanger: ImageVector by lazy {
  ImageVector.Builder(
    name = "Filled.BoltHanger",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.EvenOdd,
  ) {
    moveTo(15.5f, 2f)
    curveTo(17.8f, 2f, 19.4f, 3.7f, 19.4f, 5.9f)
    curveTo(19.4f, 7.1f, 19.4f, 8.1f, 18.8f, 9.2f)
    lineTo(13.3f, 19.2f)
    curveTo(12.3f, 21f, 11f, 22f, 9.2f, 22f)
    curveTo(7.9f, 22f, 7f, 21.3f, 6.3f, 19.8f)
    curveTo(5.2f, 17.3f, 4.6f, 14f, 4.6f, 11.1f)
    curveTo(4.6f, 8f, 5.6f, 5.4f, 7.8f, 4.4f)
    curveTo(9.5f, 3.65f, 13.2f, 2f, 15.5f, 2f)
    close()
    moveTo(15f, 4.3f)
    lineTo(17.165f, 5.55f)
    verticalLineTo(8.05f)
    lineTo(15f, 9.3f)
    lineTo(12.835f, 8.05f)
    verticalLineTo(5.55f)
    close()
    moveTo(8.7f, 7.4f)
    curveTo(10.2f, 7.4f, 11.3f, 10f, 11.3f, 12.6f)
    curveTo(11.3f, 15.5f, 10.3f, 17.7f, 9.1f, 17.7f)
    curveTo(7.6f, 17.7f, 6.8f, 14f, 6.8f, 11.1f)
    curveTo(6.8f, 9f, 7.4f, 7.4f, 8.7f, 7.4f)
    close()
  }.build()
}
