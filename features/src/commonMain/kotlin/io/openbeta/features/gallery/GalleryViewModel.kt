package io.openbeta.features.gallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.features.imageviewer.ImageViewerScreen
import io.openbeta.navigation.Navigator
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal class GalleryViewModel(
  args: GalleryScreenArgs,
  private val navigator: Navigator,
) : ViewModel() {

  private val _viewState = MutableStateFlow(GalleryViewState(args.urls.toImmutableList()))
  val viewState = _viewState.asStateFlow()

  fun onBackClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  fun onImageClick(index: Int) {
    val imageViewerScreen = ImageViewerScreen(
      urls = _viewState.value.urls,
      index = index,
    )
    viewModelScope.launch { navigator.navigate(imageViewerScreen) }
  }
}
