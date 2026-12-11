package io.openbeta.ui.common.theme

import android.os.Build.VERSION_CODES
import androidx.annotation.RequiresApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext
import io.openbeta.data.settings.Theme
import io.openbeta.util.common.platform.Platform

@Composable
@Suppress("NewApi")
actual fun openBetaColorScheme(
  theme: Theme,
  dynamicColorSchemeEnabled: Boolean,
) = if (Platform.dynamicColorSchemeSupported && dynamicColorSchemeEnabled) {
  dynamicColorScheme(theme)
} else {
  nonDynamicColorScheme(theme)
}

@RequiresApi(VERSION_CODES.S)
@Composable
@ReadOnlyComposable
private fun dynamicColorScheme(theme: Theme): ColorScheme {
  val context = LocalContext.current
  return when (theme) {
    Theme.Light -> dynamicLightColorScheme(context)
    Theme.Dark -> dynamicDarkColorScheme(context)
    Theme.System -> if (isSystemInDarkTheme()) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
  }
}

@Composable
@ReadOnlyComposable
private fun nonDynamicColorScheme(theme: Theme) = when (theme) {
  Theme.Light -> lightColorScheme
  Theme.Dark -> darkColorScheme
  Theme.System -> if (isSystemInDarkTheme()) darkColorScheme else lightColorScheme
}
