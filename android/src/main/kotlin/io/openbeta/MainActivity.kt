package io.openbeta

import android.os.Bundle
import android.view.Window
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowCompat
import dev.icerock.moko.permissions.PermissionsController
import io.openbeta.shared.App
import io.openbeta.util.configuration
import io.openbeta.util.isInDarkMode
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

  private val permissionsController: PermissionsController by inject()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    window.configureSystemBars()
    actionBar?.hide()

    permissionsController.bind(this)

    setContent {
      App()
    }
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
