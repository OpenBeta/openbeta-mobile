package io.openbeta.ui.common.theme

import android.os.Build.VERSION
import android.os.Build.VERSION_CODES
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun OpenBetaTheme(content: @Composable () -> Unit) {
  val darkTheme = isSystemInDarkTheme()
  val colorScheme = getColorScheme(darkTheme)

  MaterialTheme(
    colorScheme = colorScheme,
    content = content,
  )
}

private val useDynamicColor = VERSION.SDK_INT >= VERSION_CODES.S

@Composable
private fun getColorScheme(darkTheme: Boolean) = when {
  useDynamicColor && darkTheme -> dynamicDarkColorScheme(LocalContext.current)
  useDynamicColor && !darkTheme -> dynamicLightColorScheme(LocalContext.current)
  darkTheme -> DarkColorScheme
  else -> LightColorScheme
}
