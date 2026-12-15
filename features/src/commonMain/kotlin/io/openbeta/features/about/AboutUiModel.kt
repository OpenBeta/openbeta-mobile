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
import openbeta.features.generated.resources.common_urls_open_beta_discord
import openbeta.features.generated.resources.common_urls_open_beta_donate
import openbeta.features.generated.resources.common_urls_open_beta_github
import openbeta.features.generated.resources.common_urls_open_beta_instagram
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString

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
          InstagramClick -> scope.launch { openUrl(Res.string.common_urls_open_beta_instagram) }
          DiscordClick -> scope.launch { openUrl(Res.string.common_urls_open_beta_discord) }
          GithubClick -> scope.launch { openUrl(Res.string.common_urls_open_beta_github) }
          DonateClick -> scope.launch { openUrl(Res.string.common_urls_open_beta_donate) }
        }
      },
    )
  }

  private suspend fun openUrl(url: StringResource) {
    webLauncher.openUrl(getString(url))
      .onErr { showErrorSnackbar() }
  }

  private suspend fun showErrorSnackbar() {
    snackbarManager.showSnackbar(getString(Res.string.common_generic_error_message))
  }
}
