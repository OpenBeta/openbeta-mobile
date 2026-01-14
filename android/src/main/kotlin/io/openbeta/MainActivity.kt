package io.openbeta

import android.content.Intent
import android.content.Intent.ACTION_MAIN
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import dev.icerock.moko.permissions.PermissionsController
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.init
import io.openbeta.data.settings.SettingsRepository
import io.openbeta.data.settings.Theme
import io.openbeta.data.settings.Theme.Dark
import io.openbeta.data.settings.Theme.Light
import io.openbeta.data.settings.Theme.System
import io.openbeta.deeplink.AuthCallbackHandler
import io.openbeta.deeplink.DeeplinkHandler
import io.openbeta.deeplink.toAuthCode
import io.openbeta.deeplink.toDeeplink
import io.openbeta.shared.App
import io.openbeta.ui.common.systembar.SystemBarEvent
import io.openbeta.ui.common.systembar.SystemBarEvent.SetDarkIcons
import io.openbeta.ui.common.systembar.SystemBarEvent.SetIconColorForTheme
import io.openbeta.ui.common.systembar.SystemBarEvent.SetLightIcons
import io.openbeta.ui.common.systembar.SystemBarsController
import io.openbeta.util.common.log.log
import io.openbeta.util.configuration
import io.openbeta.util.insetsController
import io.openbeta.util.isInDarkMode
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

  private val permissionsController: PermissionsController by inject()
  private val deeplinkHandler: DeeplinkHandler by inject()
  private val authCallbackHandler: AuthCallbackHandler by inject()
  private val systemBarsController: SystemBarsController by inject()
  private val settingsRepository: SettingsRepository by inject()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    log.i { "onCreate" }

    configureSystemUi()
    observeSystemBarEvents()

    setUpPermissionsController()
    setUpFileKit()

    setContent {
      App()
    }

    handleDeeplink(intent)
  }

  private fun configureSystemUi() {
    actionBar?.hide()
    enableEdgeToEdge()
    setSystemBarIconsColor(settingsRepository.theme.value)
  }

  private fun observeSystemBarEvents() = systemBarsController.events
    .onEach(::onSystemBarEventReceived)
    .launchIn(lifecycleScope)

  private fun onSystemBarEventReceived(event: SystemBarEvent) = when (event) {
    SetDarkIcons -> setDarkSystemBarIcons()
    SetLightIcons -> setLightSystemBarIcons()
    is SetIconColorForTheme -> setSystemBarIconsColor(event.theme)
  }

  private fun setUpPermissionsController() = permissionsController.bind(this)

  private fun setUpFileKit() = FileKit.init(this)

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    log.i { "onNewIntent: $intent" }

    handleDeeplink(intent)
  }

  private fun handleDeeplink(intent: Intent) {
    // Check for OAuth auth callback first
    val authCode = intent.toAuthCode()
    if (authCode != null) {
      lifecycleScope.launch {
        val success = authCallbackHandler.handleAuthCode(authCode)
        if (success) {
          // Navigate back after successful authentication
          deeplinkHandler.navigateBack()
        }
      }
      // Reset intent so we don't restore to a previously handled callback
      intent.data = null
      intent.action = ACTION_MAIN
      return
    }

    // Handle regular deeplinks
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

  private fun setSystemBarIconsColor(theme: Theme) = when (theme) {
    Light -> setDarkSystemBarIcons()
    Dark -> setLightSystemBarIcons()
    System -> if (configuration.isInDarkMode) setLightSystemBarIcons() else setDarkSystemBarIcons()
  }

  private fun setLightSystemBarIcons() = with(insetsController) {
    if (!isAppearanceLightNavigationBars && !isAppearanceLightStatusBars) return

    isAppearanceLightStatusBars = false
    isAppearanceLightNavigationBars = false
  }

  private fun setDarkSystemBarIcons() = with(insetsController) {
    if (isAppearanceLightNavigationBars && isAppearanceLightStatusBars) return

    isAppearanceLightStatusBars = true
    isAppearanceLightNavigationBars = true
  }
}
