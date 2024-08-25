package io.openbeta.ui.common.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
actual fun OpenBetaTheme(content: @Composable () -> Unit) = MaterialTheme(
  colorScheme = if (isSystemInDarkTheme()) DarkColorScheme else LightColorScheme,
  content = content,
)
