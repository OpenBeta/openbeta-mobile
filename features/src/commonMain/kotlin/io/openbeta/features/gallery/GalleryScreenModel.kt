package io.openbeta.features.gallery

import cafe.adriel.voyager.core.model.ScreenModel
import io.openbeta.features.imageviewer.ImageViewerScreen
import io.openbeta.navigation.Navigator
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class GalleryScreenModel(
  args: GalleryScreenArgs,
  private val navigator: Navigator,
) : ScreenModel {

  private val _viewState = MutableStateFlow(GalleryViewState(args.urls.toImmutableList()))
  val viewState = _viewState.asStateFlow()

  fun onBackClick() = navigator.popBackStack()

  fun onImageClick(index: Int) = navigator.navigate(
    ImageViewerScreen(
      urls = ArrayList(_viewState.value.urls),
      index = index,
    ),
  )
}
