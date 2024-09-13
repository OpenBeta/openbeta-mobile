package io.openbeta.features.imageviewer

import cafe.adriel.voyager.core.model.ScreenModel
import io.openbeta.navigation.Navigator
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class ImageViewerScreenModel(
  args: ImageViewerScreenArgs,
  private val navigator: Navigator,
) : ScreenModel {

  private val _viewState = MutableStateFlow(
    ImageViewerViewState(
      urls = args.urls.toImmutableList(),
      index = args.index,
    ),
  )
  val viewState = _viewState.asStateFlow()

  fun onBackClick() = navigator.popBackStack()
}
