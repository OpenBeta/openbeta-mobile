package io.openbeta.features.organization

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.navigation.Navigator
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.web.WebLauncher
import io.openbeta.util.common.result.onFailure
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import org.jetbrains.compose.resources.getString

internal class OrganizationViewModel(
  args: OrganizationScreenArgs,
  private val navigator: Navigator,
  private val webLauncher: WebLauncher,
  private val snackbarManager: SnackbarManager,
) : ViewModel() {

  private val _viewState = MutableStateFlow(
    OrganizationViewState(
      name = args.name,
      websiteUrl = args.websiteUrl,
      description = args.description,
      facebookUrl = args.facebookUrl,
      instagramUrl = args.instagramUrl,
    ),
  )
  val viewState = _viewState.asStateFlow()

  fun onFacebookClick() {
    val url = requireNotNull(viewState.value.facebookUrl)
    viewModelScope.launch {
      webLauncher.openUrl(url)
        .onFailure { showErrorSnackbar() }
    }
  }

  fun onInstagramClick() {
    val url = requireNotNull(viewState.value.instagramUrl)
    viewModelScope.launch {
      webLauncher.openUrl(url)
        .onFailure { showErrorSnackbar() }
    }
  }

  fun onDismissRequest() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  private fun showErrorSnackbar() = viewModelScope.launch {
    snackbarManager.showSnackbar(getString(Res.string.common_generic_error_message))
  }
}
