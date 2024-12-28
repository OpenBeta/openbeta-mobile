package io.openbeta.features.about

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.navigation.Navigator
import io.openbeta.ui.common.web.WebLauncher
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_urls_open_beta_discord
import openbeta.features.generated.resources.common_urls_open_beta_donate
import openbeta.features.generated.resources.common_urls_open_beta_github
import openbeta.features.generated.resources.common_urls_open_beta_instagram
import org.jetbrains.compose.resources.getString

internal class AboutViewModel(
  private val webLauncher: WebLauncher,
  private val navigator: Navigator,
) : ViewModel(), AboutActionHandler {

  override fun onBackClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  override fun onInstagramClick() {
    viewModelScope.launch {
      val url = getString(Res.string.common_urls_open_beta_instagram)
      webLauncher.openUrl(url)
    }
  }

  override fun onDiscordClick() {
    viewModelScope.launch {
      val url = getString(Res.string.common_urls_open_beta_discord)
      webLauncher.openUrl(url)
    }
  }

  override fun onGithubClick() {
    viewModelScope.launch {
      val url = getString(Res.string.common_urls_open_beta_github)
      webLauncher.openUrl(url)
    }
  }

  override fun onDonateClick() {
    viewModelScope.launch {
      val url = getString(Res.string.common_urls_open_beta_donate)
      webLauncher.openUrl(url)
    }
  }
}
