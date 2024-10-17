package io.openbeta.features.common

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import io.openbeta.features.util.awaitMap
import io.openbeta.features.util.rememberMapViewWithLifecycle
import kotlinx.coroutines.launch
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.PropertyFactory.textColor
import org.maplibre.android.style.layers.PropertyFactory.textField
import org.maplibre.android.style.layers.PropertyFactory.textHaloBlur
import org.maplibre.android.style.layers.PropertyFactory.textHaloColor
import org.maplibre.android.style.layers.PropertyFactory.textHaloWidth
import org.maplibre.android.style.layers.PropertyFactory.textSize
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.TileSet
import org.maplibre.android.style.sources.VectorSource

@Composable
actual fun CragMap(modifier: Modifier) {
  val attributionStartPadding = with(LocalDensity.current) { 8.dp.roundToPx() }
  val attributionBottomPadding = WindowInsets.systemBars.getBottom(LocalDensity.current)

  val textColor = MaterialTheme.colorScheme.onBackground.toArgb()
  val textHaloColor = Color.White.toArgb()

  val coroutineScope = rememberCoroutineScope()
  val cragTileSet = remember {
    VectorSource(
      id = CRAGS_SOURCE_ID,
      tileSet = TileSet(TILESET_SPEC, CRAG_TILESET_URL),
    )
  }
  val symbolLayerProperties = remember {
    arrayOf(
      textField(Expression.get("name")),
      textSize(AREA_LABEL_TEXT_SIZE),
      textColor(textColor),
      textHaloColor(textHaloColor),
      textHaloWidth(AREA_LABEL_HALO_WIDTH),
      textHaloBlur(AREA_LABEL_HALO_BLUR),
    )
  }

  @Suppress("detekt:SpreadOperator")
  val cragSymbolLayer = remember {
    SymbolLayer(CRAG_LAYER_ID, CRAGS_SOURCE_ID)
      .withSourceLayer(CRAG_LAYER_ID)
      .withProperties(*symbolLayerProperties)
  }
  val mapView = rememberMapViewWithLifecycle()

  AndroidView(
    modifier = modifier,
    factory = { mapView },
    update = {
      coroutineScope.launch {
        val map = it.awaitMap()
        map.setMinZoomPreference(MIN_ZOOM)
        map.uiSettings.apply {
          isCompassEnabled = false
          setLogoMargins(
            map.uiSettings.logoMarginLeft + attributionStartPadding,
            0,
            0,
            map.uiSettings.logoMarginBottom + attributionBottomPadding,
          )
          setAttributionMargins(
            map.uiSettings.attributionMarginLeft + attributionStartPadding,
            0,
            0,
            map.uiSettings.attributionMarginBottom + attributionBottomPadding,
          )
        }
        map.setStyle(STYLE_URL) { style ->
          style.addSource(cragTileSet)
          style.addLayer(cragSymbolLayer)
        }
      }
    },
  )
}
