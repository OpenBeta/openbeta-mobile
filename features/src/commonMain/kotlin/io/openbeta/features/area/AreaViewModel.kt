package io.openbeta.features.area

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.data.area.Area
import io.openbeta.data.area.AreaRepository
import io.openbeta.features.climb.ClimbScreen
import io.openbeta.features.gallery.GalleryScreen
import io.openbeta.features.imageviewer.ImageViewerScreen
import io.openbeta.features.organization.OrganizationDialog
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

internal class AreaViewModel(
  private val args: AreaScreenArgs,
  private val areaRepository: AreaRepository,
  private val mapLauncher: MapLauncher,
  private val navigator: Navigator,
) : ViewModel() {

  private val _viewState = MutableStateFlow<AreaViewState>(
    AreaViewState.Loading(
      name = args.name,
      path = args.path.toImmutableList(),
    ),
  )
  val viewState = _viewState.asStateFlow()

  init {
    fetchArea(args.id)
  }

  private fun fetchArea(areaId: String) = viewModelScope.launch {
    areaRepository.getArea(areaId)
      .onSuccess(::onFetchAreaSuccess)
      .onFailure(::onFetchAreaFailure)
  }

  private fun onFetchAreaSuccess(area: Area) = _viewState.update {
    AreaViewState.Content(area)
  }

  private fun onFetchAreaFailure(error: Error) = _viewState.update {
    if (error is Error.Network) {
      AreaViewState.NetworkError(
        name = it.name,
        path = it.path,
      )
    } else {
      AreaViewState.UnknownError(
        name = it.name,
        path = it.path,
      )
    }
  }

  fun onBackClick() = navigator.popBackStack()

  fun onHomeClick() {
    TODO("Not implemented")
  }

  fun onBookmarkClick() {
    TODO("Not implemented")
  }

  fun onDownloadClick() = viewModelScope.launch {
    areaRepository.downloadArea(args.id)
      .onFailure {
        // TODO: Show snackbar
      }
  }

  fun onShareClick() {
    TODO("Not implemented")
  }

  fun onPathSectionClick(pathSection: String) = (viewState.value as? AreaViewState.Content)?.run {
    val pathIndex = area.path.indexOf(pathSection)
    val ancestorId = area.ancestorIds[pathIndex]
    val ancestorPath = area.path.subList(0, pathIndex + 1)

    navigator.navigate(
      AreaScreen(
        id = ancestorId,
        name = pathSection,
        path = ArrayList(ancestorPath),
      ),
    )
  }

  fun onLocationClick() = (viewState.value as? AreaViewState.Content)?.run {
    mapLauncher.openMap(
      location = area.location,
      name = area.name,
    )
  }

  fun onOrganizationClick(organization: Area.Organization) = navigator.navigate(
    OrganizationDialog(
      name = organization.name,
      websiteUrl = organization.website,
      description = organization.description,
      facebookUrl = organization.facebookUrl,
      instagramUrl = organization.instagramUrl,
    ),
  )

  fun onFilterClimbsClick() {
    TODO("Not implemented")
  }

  fun onClimbClick(id: String) = (viewState.value as? AreaViewState.Content)?.run {
    val climb = area.climbs
      .first { it.id == id }

    navigator.navigate(
      ClimbScreen(
        id = id,
        name = climb.name,
        path = ArrayList(area.path),
      ),
    )
  }

  fun onAreaClick(id: String) = (viewState.value as? AreaViewState.Content)?.run {
    val child = area.children
      .first { it.id == id }
    navigator.navigate(
      AreaScreen(
        id = id,
        name = child.name,
        path = ArrayList(area.path + child.name),
      ),
    )
  }

  fun onShowAllImagesClick() = (viewState.value as? AreaViewState.Content)?.run {
    navigator.navigate(
      GalleryScreen(urls = ArrayList(area.media)),
    )
  }

  fun onImageClick(index: Int) = (viewState.value as? AreaViewState.Content)?.run {
    navigator.navigate(
      ImageViewerScreen(
        urls = ArrayList(area.media),
        index = index,
      ),
    )
  }

  fun onRetryClick() {
    _viewState.update {
      AreaViewState.Loading(
        name = it.name,
        path = it.path,
      )
    }
    fetchArea(args.id)
  }
}
