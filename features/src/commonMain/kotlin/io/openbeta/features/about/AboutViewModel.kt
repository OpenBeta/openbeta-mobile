package io.openbeta.features.about

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.features.about.AboutUiAction.BackClick
import io.openbeta.features.about.AboutUiAction.DiscordClick
import io.openbeta.features.about.AboutUiAction.DonateClick
import io.openbeta.features.about.AboutUiAction.GithubClick
import io.openbeta.features.about.AboutUiAction.InstagramClick
import io.openbeta.navigation.Navigator
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.web.WebLauncher
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.onFailure
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_urls_open_beta_discord
import openbeta.features.generated.resources.common_urls_open_beta_donate
import openbeta.features.generated.resources.common_urls_open_beta_github
import openbeta.features.generated.resources.common_urls_open_beta_instagram
import org.jetbrains.compose.resources.getString

internal class AboutViewModel(
  private val webLauncher: WebLauncher,
  private val navigator: Navigator,
  private val snackbarManager: SnackbarManager,
) : ViewModel() {

  fun onUiAction(action: AboutUiAction) {
    log.i { "Ui Action: $action" }
    when (action) {
      BackClick -> onBackClick()
      InstagramClick -> onInstagramClick()
      DiscordClick -> onDiscordClick()
      GithubClick -> onGithubClick()
      DonateClick -> onDonateClick()
    }
  }

  private fun onBackClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  private fun onInstagramClick() {
    viewModelScope.launch {
      val url = getString(Res.string.common_urls_open_beta_instagram)
      webLauncher.openUrl(url)
        .onFailure { showErrorSnackbar() }
    }
  }

  private fun onDiscordClick() {
    viewModelScope.launch {
      val url = getString(Res.string.common_urls_open_beta_discord)
      webLauncher.openUrl(url)
        .onFailure { showErrorSnackbar() }
    }
  }

  private fun onGithubClick() {
    viewModelScope.launch {
      val url = getString(Res.string.common_urls_open_beta_github)
      webLauncher.openUrl(url)
        .onFailure { showErrorSnackbar() }
    }
  }

  private fun onDonateClick() {
    viewModelScope.launch {
      val url = getString(Res.string.common_urls_open_beta_donate)
      webLauncher.openUrl(url)
        .onFailure { showErrorSnackbar() }
    }
  }

  private fun showErrorSnackbar() = viewModelScope.launch {
    snackbarManager.showSnackbar(getString(Res.string.common_generic_error_message))
  }
}
