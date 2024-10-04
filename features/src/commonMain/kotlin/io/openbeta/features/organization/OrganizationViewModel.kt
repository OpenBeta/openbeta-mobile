package io.openbeta.features.organization

import androidx.lifecycle.ViewModel
import io.openbeta.navigation.Navigator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class OrganizationViewModel(
  args: OrganizationScreenArgs,
  private val navigator: Navigator,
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
    TODO("Launch webpage")
  }

  fun onInstagramClick() {
    val url = requireNotNull(viewState.value.instagramUrl)
    TODO("Launch webpage")
  }

  fun onDismissRequest() = navigator.popBackStack()
}
