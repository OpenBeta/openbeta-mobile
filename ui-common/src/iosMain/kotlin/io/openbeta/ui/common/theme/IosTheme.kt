package io.openbeta.ui.common.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable

@Composable
actual fun openBetaColorScheme() = if (isSystemInDarkTheme()) darkColorScheme else lightColorScheme
