package io.openbeta.features.map

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import io.openbeta.ui.common.theme.LocalDarkMode

internal val selectedAreaColor = Color(0xFFB71C1C)
internal val locationPuckColor = Color(0xFF1E88E5)
private val satelliteLoadColor = Color(0xFF3A4236)

@Composable
@ReadOnlyComposable
internal fun getMapLoadColor(satelliteEnabled: Boolean) = if (satelliteEnabled) {
  satelliteLoadColor
} else {
  MaterialTheme.colorScheme.background
}

/*
 * We need to force dark theme colors if the map is in satellite mode for better visibility. There's no easy way to grab
 * dark colors directly, so we just check for dark mode grab the inverse the color if necessary.
 */
@Composable
@ReadOnlyComposable
internal fun getTextColor(satelliteEnabled: Boolean) = if (!satelliteEnabled || LocalDarkMode.current) {
  MaterialTheme.colorScheme.onBackground
} else {
  MaterialTheme.colorScheme.background
}

/*
 * We need to force dark theme colors if the map is in satellite mode for better visibility. There's no easy way to grab
 * dark colors directly, so we just check for dark mode grab the inverse the color if necessary.
 */
@Composable
@ReadOnlyComposable
internal fun getTextHaloColor(satelliteEnabled: Boolean) = if (!satelliteEnabled || LocalDarkMode.current) {
  MaterialTheme.colorScheme.background
} else {
  MaterialTheme.colorScheme.onBackground
}
