package io.openbeta.features.climb

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.data.climb.Climb
import io.openbeta.data.climb.ClimbRepository
import io.openbeta.features.area.AreaScreen
import io.openbeta.features.gallery.GalleryScreen
import io.openbeta.features.imageviewer.ImageViewerScreen
import io.openbeta.navigation.Navigator
import io.openbeta.ui.common.map.MapLauncher
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class ClimbViewModel(
  val args: ClimbScreenArgs,
  private val climbRepository: ClimbRepository,
  private val navigator: Navigator,
  private val mapLauncher: MapLauncher,
) : ViewModel() {

  private val _viewState = MutableStateFlow<ClimbViewState>(
    ClimbViewState.Loading(
      name = args.name,
      path = args.path.toImmutableList(),
    ),
  )
  val viewState = _viewState.asStateFlow()

  init {
    fetchClimb(args.id)
  }

  private fun fetchClimb(climbId: String) = viewModelScope.launch {
    climbRepository.getClimb(climbId)
      .onSuccess(::onFetchClimbSuccess)
      .onFailure(::onFetchClimbFailure)
  }

  private fun onFetchClimbSuccess(climb: Climb) = _viewState.update {
    ClimbViewState.Content(climb)
  }

  private fun onFetchClimbFailure(error: Error) = _viewState.update {
    if (error is Error.Network) {
      ClimbViewState.NetworkError(
        name = it.name,
        path = it.path,
      )
    } else {
      ClimbViewState.UnknownError(
        name = it.name,
        path = it.path,
      )
    }
  }

  fun onBackClick() = navigator.popBackStack()

  fun onBookmarkClick() {
    TODO("Not implemented")
  }

  fun onShareClick() {
    TODO("Not implemented")
  }

  fun onPathSectionClick(pathSection: String) = (viewState.value as? ClimbViewState.Content)?.run {
    val pathIndex = climb.pathTokens.indexOf(pathSection)
    val ancestorId = climb.ancestorIds[pathIndex]
    val ancestorPath = climb.pathTokens.subList(0, pathIndex + 1)

    navigator.navigate(
      AreaScreen(
        id = ancestorId,
        name = pathSection,
        path = ArrayList(ancestorPath),
      ),
    )
  }

  fun onLocationClick() = (viewState.value as? ClimbViewState.Content)?.run {
    val location = climb.location ?: return@run

    mapLauncher.openMap(
      location = location,
      name = climb.name,
    )
  }

  fun onShowAllImagesClick() = (viewState.value as? ClimbViewState.Content)?.run {
    navigator.navigate(
      GalleryScreen(urls = ArrayList(climb.media)),
    )
  }

  fun onImageClick(index: Int) = (viewState.value as? ClimbViewState.Content)?.run {
    navigator.navigate(
      ImageViewerScreen(
        urls = ArrayList(climb.media),
        index = index,
      ),
    )
  }

  fun onRetryClick() {
    _viewState.update {
      ClimbViewState.Loading(
        name = it.name,
        path = it.path,
      )
    }
    fetchClimb(args.id)
  }
}
