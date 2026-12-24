package io.openbeta.features.about

import androidx.compose.runtime.Composable
import com.github.michaelbull.result.onErr
import io.openbeta.features.about.AboutUiAction.BackClick
import io.openbeta.features.about.AboutUiAction.DiscordClick
import io.openbeta.features.about.AboutUiAction.DonateClick
import io.openbeta.features.about.AboutUiAction.GithubClick
import io.openbeta.features.about.AboutUiAction.InstagramClick
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.ui.common.web.WebLauncher
import io.openbeta.util.common.log.log
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message

private const val INSTAGRAM_URL = "https://instagram.com/openbetaproject"
private const val DISCORD_URL = "https://discord.com/invite/a6vuuTQxS8"
private const val GITHUB_URL = "https://github.com/OpenBeta"
private const val DONATE_URL = "https://opencollective.com/openbeta"

internal class AboutUiModel(
  private val navigator: AboutNavigator,
  private val webLauncher: WebLauncher,
  private val snackbarManager: SnackbarManager,
) : UiModel<AboutUiState> {

  @Composable
  override fun produceState(): AboutUiState {
    val scope = retainCoroutineScope()

    return AboutUiState(
      onAction = { action ->
        log.i { "Ui Action: $action" }
        when (action) {
          BackClick -> navigator.goBack()
          InstagramClick -> scope.launch { openUrl(INSTAGRAM_URL) }
          DiscordClick -> scope.launch { openUrl(DISCORD_URL) }
          GithubClick -> scope.launch { openUrl(GITHUB_URL) }
          DonateClick -> scope.launch { openUrl(DONATE_URL) }
        }
      },
    )
  }

  private suspend fun openUrl(url: String) {
    webLauncher.openUrl(url)
      .onErr { showErrorSnackbar() }
  }

  private suspend fun showErrorSnackbar() {
    snackbarManager.showSnackbar(Res.string.common_generic_error_message)
  }
}
