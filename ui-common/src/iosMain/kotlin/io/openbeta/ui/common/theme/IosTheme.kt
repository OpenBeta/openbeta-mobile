package io.openbeta.ui.common.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import io.openbeta.data.settings.Theme

@Composable
actual fun openBetaColorScheme(
  theme: Theme,
  dynamicColorSchemeEnabled: Boolean,
) = when (theme) {
  Theme.Light -> lightColorScheme
  Theme.Dark -> darkColorScheme
  Theme.System -> if (isSystemInDarkTheme()) darkColorScheme else lightColorScheme
}
