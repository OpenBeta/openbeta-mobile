package io.openbeta.features.imageviewer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.data.media.Image
import io.openbeta.data.media.ImageRepository
import io.openbeta.features.area.AreaScreen
import io.openbeta.features.climb.ClimbScreen
import io.openbeta.features.imageviewer.ImageViewerViewState.Content
import io.openbeta.features.imageviewer.ImageViewerViewState.Loading
import io.openbeta.features.profile.ProfileScreen
import io.openbeta.navigation.Navigator
import io.openbeta.ui.common.snackbar.SnackbarManager
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message

internal class ImageViewerViewModel(
  private val args: ImageViewerScreenArgs,
  private val imageRepository: ImageRepository,
  private val navigator: Navigator,
  private val snackbarManager: SnackbarManager,
) : ViewModel(), ImageViewerActionHandler {

  private val _viewState = MutableStateFlow<ImageViewerViewState>(Loading())
  val viewState = _viewState.asStateFlow()

  init {
    getImages()
  }

  private fun getImages() = viewModelScope.launch {
    imageRepository.getImagesForUrls(args.urls)
      .onSuccess(::onGetImagesSuccess)
      .onFailure { onGetImagesFailure() }
  }

  private fun onGetImagesSuccess(images: List<Image>) = _viewState.update {
    Content(
      index = args.index,
      images = images.toImmutableList(),
    )
  }

  private fun onGetImagesFailure() = viewModelScope.launch {
    snackbarManager.showSnackbar(Res.string.common_generic_error_message)
    navigator.popBackStack()
  }

  override fun onBackClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  override fun onTagClick(tag: Image.Tag) {
    val screen = if (tag.type == Image.Tag.Type.Area) {
      AreaScreen(
        id = tag.targetId,
        name = tag.name,
        // Tags do not have path data right now
        path = emptyList(),
      )
    } else {
      ClimbScreen(
        id = tag.targetId,
        name = tag.name,
        // Tags do not have path data right now
        path = emptyList(),
      )
    }
    viewModelScope.launch { navigator.navigate(screen) }
  }

  override fun onUsernameClick(username: String) {
    val screen = ProfileScreen(username = username)
    viewModelScope.launch { navigator.navigate(screen) }
  }

  override fun onScreenClick() = _viewState.update {
    (it as Content).copy(
      uiVisible = !it.uiVisible,
    )
  }
}
