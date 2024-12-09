package io.openbeta.features.about

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.navigation.Navigator
import kotlinx.coroutines.launch

internal class AboutViewModel(
  private val navigator: Navigator,
) : ViewModel(), AboutActionHandler {

  override fun onBackClicked() {
    viewModelScope.launch { navigator.popBackStack() }
  }
}
