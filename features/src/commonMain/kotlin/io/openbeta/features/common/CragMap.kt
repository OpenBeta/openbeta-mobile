package io.openbeta.features.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.openbeta.features.BuildKonfig

internal val STYLE_URL = "https://api.maptiler.com/maps/landscape/style.json?key=${BuildKonfig.MAP_TILER_KEY}"
internal const val TILESET_SPEC = "2.1.0"
internal const val CRAG_TILESET_URL = "https://maptiles.openbeta.io/crags/{z}/{x}/{y}.pbf"
internal const val CRAG_LAYER_ID = "crags"
internal const val CRAGS_SOURCE_ID = "crags-source"
internal const val AREA_LABEL_TEXT_SIZE = 14.0f
internal const val AREA_LABEL_HALO_WIDTH = 1.0f
internal const val AREA_LABEL_HALO_BLUR = .25f
internal const val MIN_ZOOM = 3.0

@Composable
expect fun CragMap(modifier: Modifier)
