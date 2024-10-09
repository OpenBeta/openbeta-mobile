package io.openbeta.ui.common.theme

import android.os.Build.VERSION
import android.os.Build.VERSION_CODES
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val useDynamicColor = VERSION.SDK_INT >= VERSION_CODES.S

@Composable
actual fun openBetaColorScheme() = when {
  useDynamicColor && isSystemInDarkTheme() -> dynamicDarkColorScheme(LocalContext.current)
  useDynamicColor && !isSystemInDarkTheme() -> dynamicLightColorScheme(LocalContext.current)
  isSystemInDarkTheme() -> darkColorScheme
  else -> lightColorScheme
}
