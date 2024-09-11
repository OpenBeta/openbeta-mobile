package io.openbeta.shared

import androidx.compose.runtime.Composable
import io.openbeta.ui.common.theme.OpenBetaTheme
import org.koin.compose.KoinContext

@Composable
fun App() = KoinContext {
  OpenBetaTheme {
    MainNavGraph()
  }
}
