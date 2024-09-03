package io.openbeta.shared

import androidx.compose.runtime.Composable
import io.openbeta.shared.di.appModule
import io.openbeta.ui.common.theme.OpenBetaTheme
import org.koin.compose.KoinApplication

@Composable
fun App() = KoinApplication(
  moduleList = { listOf(appModule) },
) {
  OpenBetaTheme {
    MainNavGraph()
  }
}
