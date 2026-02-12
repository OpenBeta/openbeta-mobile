package io.openbeta.features.common.icons.filled

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons

val Icons.Filled.Edit: ImageVector by lazy {
  ImageVector.Builder(
    name = "Filled.Edit",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
  ).path(
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.NonZero,
  ) {
    moveTo(3f, 17.25f)
    verticalLineTo(21f)
    horizontalLineToRelative(3.75f)
    lineTo(17.81f, 9.94f)
    lineToRelative(-3.75f, -3.75f)
    lineTo(3f, 17.25f)
    close()
    moveTo(20.71f, 7.04f)
    curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.41f)
    lineToRelative(-2.34f, -2.34f)
    curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0f)
    lineToRelative(-1.83f, 1.83f)
    lineToRelative(3.75f, 3.75f)
    lineToRelative(1.83f, -1.83f)
    close()
  }.build()
}
