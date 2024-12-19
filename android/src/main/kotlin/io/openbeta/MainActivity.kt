package io.openbeta

import android.content.Intent
import android.content.Intent.ACTION_MAIN
import android.os.Bundle
import android.view.Window
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import dev.icerock.moko.permissions.PermissionsController
import io.openbeta.deeplink.DeeplinkHandler
import io.openbeta.deeplink.toDeeplink
import io.openbeta.shared.App
import io.openbeta.util.common.log.log
import io.openbeta.util.configuration
import io.openbeta.util.isInDarkMode
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

  private val permissionsController: PermissionsController by inject()
  private val deeplinkHandler: DeeplinkHandler by inject()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    log.i { "onCreate" }

    window.configureSystemBars()
    actionBar?.hide()

    permissionsController.bind(this)

    setContent {
      App()
    }

    handleDeeplink(intent)
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    log.i { "onNewIntent: $intent" }

    handleDeeplink(intent)
  }

  private fun handleDeeplink(intent: Intent) {
    val deeplink = intent.toDeeplink() ?: return
    lifecycleScope.launch { deeplinkHandler.handleDeeplink(deeplink) }

    // Reset intent so we don't restore to a previously handled deeplink
    intent.data = null
    intent.action = ACTION_MAIN
  }

  override fun onStart() {
    super.onStart()
    log.i { "onStop" }
  }

  override fun onResume() {
    super.onResume()
    log.i { "onResume" }
  }

  override fun onPause() {
    super.onPause()
    log.i { "onPause" }
  }

  override fun onStop() {
    super.onStop()
    log.i { "onStop" }
  }

  override fun onDestroy() {
    super.onDestroy()
    log.i { "onDestroy" }
  }

  override fun onRestart() {
    super.onRestart()
    log.i { "onRestart" }
  }

  override fun onLowMemory() {
    super.onLowMemory()
    log.i { "onLowMemory" }
  }

  private fun Window.configureSystemBars() {
    if (decorView.isInEditMode) return

    statusBarColor = Transparent.toArgb()
    navigationBarColor = Transparent.toArgb()

    WindowCompat.setDecorFitsSystemWindows(this, false)
    WindowCompat.getInsetsController(this, decorView).apply {
      isAppearanceLightStatusBars = !configuration.isInDarkMode
      isAppearanceLightNavigationBars = !configuration.isInDarkMode
    }
  }
}

@Preview
@Composable
fun AppAndroidPreview() {
  App()
}
