package io.openbeta.features.organization

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.navigation.Navigator
import io.openbeta.ui.common.web.WebLauncher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal class OrganizationViewModel(
  args: OrganizationScreenArgs,
  private val navigator: Navigator,
  private val webLauncher: WebLauncher,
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
    webLauncher.openUrl(url)
  }

  fun onInstagramClick() {
    val url = requireNotNull(viewState.value.instagramUrl)
    webLauncher.openUrl(url)
  }

  fun onDismissRequest() {
    viewModelScope.launch { navigator.popBackStack() }
  }
}
