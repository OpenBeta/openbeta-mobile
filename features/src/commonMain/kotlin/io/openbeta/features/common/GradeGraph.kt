package io.openbeta.features.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import io.github.koalaplot.core.ChartLayout
import io.github.koalaplot.core.bar.BarScope
import io.github.koalaplot.core.bar.DefaultBar
import io.github.koalaplot.core.bar.DefaultBarPosition
import io.github.koalaplot.core.bar.DefaultVerticalBarPlotEntry
import io.github.koalaplot.core.bar.VerticalBarPlot
import io.github.koalaplot.core.gestures.GestureConfig
import io.github.koalaplot.core.util.ExperimentalKoalaPlotApi
import io.github.koalaplot.core.xygraph.AxisContent
import io.github.koalaplot.core.xygraph.CategoryAxisModel
import io.github.koalaplot.core.xygraph.IntLinearAxisModel
import io.github.koalaplot.core.xygraph.TickPosition
import io.github.koalaplot.core.xygraph.XYGraph
import io.github.koalaplot.core.xygraph.rememberAxisStyle
import io.github.koalaplot.core.xygraph.rememberGridStyle
import kotlinx.collections.immutable.ImmutableMap

@OptIn(ExperimentalKoalaPlotApi::class)
@Composable
internal fun GradeGraph(
  modifier: Modifier = Modifier,
  gradeToCountMap: ImmutableMap<String, Int>,
) = ChartLayout(
  modifier = modifier,
) {
  val xAxisLabels = remember(gradeToCountMap) { gradeToCountMap.keys.toList() }
  val xAxisModel = remember(gradeToCountMap) {
    CategoryAxisModel(
      categories = gradeToCountMap.keys.toList(),
    )
  }
  val yAxisModel = remember(gradeToCountMap) {
    IntLinearAxisModel(
      range = 0..(gradeToCountMap.values.maxOrNull() ?: 0),
    )
  }
  val xAxisStyle = rememberAxisStyle(
    color = MaterialTheme.colorScheme.onSurface,
    majorTickSize = 0.dp,
    minorTickSize = 0.dp,
    lineWidth = 1.dp,
  )
  val yAxisStyle = rememberAxisStyle(
    color = Color.Transparent,
    tickPosition = TickPosition.None,
    majorTickSize = 0.dp,
    minorTickSize = 0.dp,
    lineWidth = 0.dp,
  )
  val gestureConfig = remember {
    GestureConfig(
      panXEnabled = false,
      panYEnabled = false,
      panXConsumptionEnabled = false,
      panYConsumptionEnabled = false,
      zoomXEnabled = false,
      zoomYEnabled = false,
    )
  }

  val graphEntries = remember(gradeToCountMap) {
    gradeToCountMap.toGraphEntries()
  }

  XYGraph(
    xAxisModel = xAxisModel,
    yAxisModel = yAxisModel,
    xAxisContent = AxisContent(
      style = xAxisStyle,
      labels = { labels ->
        labels.takeIf {
          xAxisLabels.indexOf(labels) % 2 == 0
        }?.let { label ->
          Text(
            text = label,
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
          )
        }
      },
      title = { },
    ),
    yAxisContent = AxisContent(
      style = yAxisStyle,
      labels = { },
      title = { },
    ),
    gridStyle = rememberGridStyle(
      horizontalMajorStyle = null,
      horizontalMinorStyle = null,
      verticalMajorStyle = null,
      verticalMinorStyle = null,
    ),
    gestureConfig = gestureConfig,
  ) {
    VerticalBarPlot(
      data = graphEntries,
      bar = { _, _, _ -> VerticalBar() },
    )
  }
}

@Composable
private fun BarScope.VerticalBar() = DefaultBar(
  modifier = Modifier.fillMaxWidth(),
  brush = SolidColor(MaterialTheme.colorScheme.inversePrimary),
  shape = RoundedCornerShape(
    topStart = 4.dp,
    topEnd = 4.dp,
  ),
)

private fun Map<String, Int>.toGraphEntries() = map { (x, y) ->
  DefaultVerticalBarPlotEntry(
    x = x,
    y = DefaultBarPosition(
      start = 0,
      end = y,
    ),
  )
}
