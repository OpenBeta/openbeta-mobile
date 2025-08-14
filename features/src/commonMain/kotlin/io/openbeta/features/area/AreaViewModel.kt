package io.openbeta.features.area

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.data.area.Area
import io.openbeta.data.area.AreaRepository
import io.openbeta.data.bookmark.BookmarkRepository
import io.openbeta.data.climbfilter.ClimbFilter
import io.openbeta.data.climbfilter.ClimbFilterRepository
import io.openbeta.data.media.Image
import io.openbeta.data.media.ImageRepository
import io.openbeta.features.climb.ClimbScreen
import io.openbeta.features.climbfilter.ClimbFilterSheet
import io.openbeta.features.gallery.GalleryScreen
import io.openbeta.features.home.HomeScreen
import io.openbeta.features.home.SEARCH_EXPANDED_KEY
import io.openbeta.features.imageviewer.ImageViewerScreen
import io.openbeta.features.map.MapController
import io.openbeta.features.organization.OrganizationDialog
import io.openbeta.navigation.Navigator
import io.openbeta.ui.common.map.MapLauncher
import io.openbeta.ui.common.share.ShareLauncher
import io.openbeta.ui.common.snackbar.SnackbarManager
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.Result
import io.openbeta.util.common.result.getOrDefault
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.area_screen_bookmark_error_message
import openbeta.features.generated.resources.common_download_error_message
import openbeta.features.generated.resources.common_download_success_message
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_urls_open_beta_area
import org.jetbrains.compose.resources.getString

@Suppress("detekt:LongParameterList")
internal class AreaViewModel(
  private val args: AreaScreenArgs,
  private val areaRepository: AreaRepository,
  private val bookmarkRepository: BookmarkRepository,
  private val climbFilterRepository: ClimbFilterRepository,
  private val imageRepository: ImageRepository,
  private val mapLauncher: MapLauncher,
  private val shareLauncher: ShareLauncher,
  private val navigator: Navigator,
  private val snackbarManager: SnackbarManager,
  private val mapController: MapController,
) : ViewModel(), AreaScreenActionHandler {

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
      .onSuccess { onFetchAreaSuccess(it) }
      .onFailure(::onFetchAreaFailure)
  }

  private suspend fun onFetchAreaSuccess(area: Area) {
    val isBookmarked = bookmarkRepository.isAreaBookmarked(area.id)
      .getOrDefault(false)
    val isDownloaded = areaRepository.isAreaDownloaded(
      id = area.id,
      ancestors = area.ancestorIds,
    ).getOrDefault(false)
    _viewState.update {
      AreaViewState.Content(
        area = area,
        isBookmarked = isBookmarked,
        isDownloaded = isDownloaded,
      )
    }
    observeClimbFilters()
    observeDownloadState(area)
  }

  private fun observeClimbFilters() = climbFilterRepository.climbFilter
    .onEach { climbFilter -> onClimbFilterChange(climbFilter) }
    .launchIn(viewModelScope)

  private fun onClimbFilterChange(climbFilter: ClimbFilter) = _viewState.update {
    (it as AreaViewState.Content).copy(
      filteredClimbIds = climbFilter.filter(it.area.climbs)
        .map { climb -> climb.id }
        .toImmutableList(),
    )
  }

  private fun observeDownloadState(area: Area) = areaRepository.isAreaDownloadedFlow(
    id = area.id,
    ancestors = area.ancestorIds,
  ).map { it.getOrDefault(false) }
    .onEach { onDownloadStateChange(it) }
    .launchIn(viewModelScope)

  private fun onDownloadStateChange(isDownloaded: Boolean) = _viewState.update {
    (it as AreaViewState.Content).copy(
      isDownloadInProgress = false,
      isDownloaded = isDownloaded,
    )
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

  override fun onBackClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  override fun onHomeClick() {
    viewModelScope.launch {
      navigator.popBackStack(
        popUpTo = HomeScreen(),
        savedStateValues = mapOf(
          SEARCH_EXPANDED_KEY to false,
        ),
      )
    }
  }

  override fun onViewOnMapClick() {
    val location = (viewState.value as AreaViewState.Content).area.location
    viewModelScope.launch {
      mapController.centerOnLocation(location)
      navigator.popBackStack(
        popUpTo = HomeScreen(),
        savedStateValues = mapOf(
          SEARCH_EXPANDED_KEY to false,
        ),
      )
    }
  }

  override fun onBookmarkClick() {
    val isBookmarked = (viewState.value as AreaViewState.Content).isBookmarked
    _viewState.update {
      (it as AreaViewState.Content).copy(
        isBookmarked = !isBookmarked,
      )
    }
    if (isBookmarked) removeBookmark() else bookmarkArea()
  }

  private fun bookmarkArea() = viewModelScope.launch {
    val area = (viewState.value as AreaViewState.Content).area
    bookmarkRepository.bookmarkArea(area)
      .onFailure { onBookmarkFailure() }
  }

  private suspend fun onBookmarkFailure() {
    _viewState.update {
      (it as AreaViewState.Content).copy(isBookmarked = false)
    }
    snackbarManager.showSnackbar(Res.string.area_screen_bookmark_error_message)
  }

  private fun removeBookmark() = viewModelScope.launch {
    bookmarkRepository.removeAreaBookmark(args.id)
      .onFailure { onRemoveBookmarkFailure() }
  }

  private suspend fun onRemoveBookmarkFailure() {
    _viewState.update {
      (it as AreaViewState.Content).copy(isBookmarked = true)
    }
    snackbarManager.showSnackbar(Res.string.common_generic_error_message)
  }

  override fun onDownloadClick() {
    val area = (viewState.value as AreaViewState.Content).area

    _viewState.update {
      (it as AreaViewState.Content).copy(
        isDownloadInProgress = true,
      )
    }
    viewModelScope.launch {
      areaRepository.downloadArea(
        id = area.id,
        ancestors = area.ancestorIds,
      ).onSuccess { showDownloadSuccessSnackbar() }
        .onFailure { showDownloadFailedSnackbar() }
    }
  }

  private suspend fun showDownloadSuccessSnackbar() =
    snackbarManager.showSnackbar(Res.string.common_download_success_message)

  private suspend fun showDownloadFailedSnackbar() =
    snackbarManager.showSnackbar(Res.string.common_download_error_message)

  override fun onShareClick() {
    viewModelScope.launch {
      val url = getString(
        resource = Res.string.common_urls_open_beta_area,
        formatArgs = arrayOf(args.id),
      )
      shareLauncher.launchShareMenu(url)
    }
  }

  override fun onPathSectionClick(pathSection: String) {
    val area = (viewState.value as? AreaViewState.Content)?.area ?: return
    val pathIndex = area.path.indexOf(pathSection)
    val ancestorId = area.ancestorIds[pathIndex]
    val ancestorPath = area.path.subList(0, pathIndex + 1)

    val areaScreen = AreaScreen(
      id = ancestorId,
      name = pathSection,
      path = ancestorPath,
    )
    viewModelScope.launch { navigator.navigate(areaScreen) }
  }

  override fun onLocationClick() = (viewState.value as? AreaViewState.Content)?.run {
    mapLauncher.openMap(
      location = area.location,
      name = area.name,
    )
  } ?: Unit

  override fun onOrganizationClick(organization: Area.Organization) {
    val organizationDialog = OrganizationDialog(
      name = organization.name,
      websiteUrl = organization.website,
      description = organization.description,
      facebookUrl = organization.facebookUrl,
      instagramUrl = organization.instagramUrl,
    )
    viewModelScope.launch { navigator.showDialog(organizationDialog) }
  }

  override fun onFilterClimbsClick() {
    viewModelScope.launch {
      val isBoulderingArea = (viewState.value as AreaViewState.Content).area.isBoulderingArea
      navigator.showBottomSheet(ClimbFilterSheet(isBoulderingArea))
    }
  }

  override fun onClimbClick(id: String) {
    val area = (viewState.value as? AreaViewState.Content)?.area ?: return
    val climb = area.climbs
      .first { it.id == id }

    val climbScreen = ClimbScreen(
      id = id,
      name = climb.name,
      path = area.path,
    )
    viewModelScope.launch { navigator.navigate(climbScreen) }
  }

  override fun onAreaClick(id: String) {
    val area = (viewState.value as? AreaViewState.Content)?.area ?: return
    val child = area.children
      .first { it.id == id }

    val areaScreen = AreaScreen(
      id = id,
      name = child.name,
      path = area.path + child.name,
    )
    viewModelScope.launch { navigator.navigate(areaScreen) }
  }

  override fun onShowAllImagesClick() {
    viewModelScope.launch {
      saveImages().onSuccess { openGalleryScreen() }
    }
  }

  override fun onImageClick(index: Int) {
    viewModelScope.launch {
      saveImages().onSuccess { openImageViewerScreen(index) }
    }
  }

  // We can't pass a list of objects to the image screen, so we need to write the images to the database that the
  // image viewer screen can then retrieve using the image url.
  private suspend fun saveImages(): Result<Unit> {
    val images = (viewState.value as AreaViewState.Content).area.images

    return imageRepository.putImages(images)
      .onFailure { onSaveImagesFailure() }
  }

  private suspend fun onSaveImagesFailure() {
    snackbarManager.showSnackbar(Res.string.common_generic_error_message)
  }

  private fun openImageViewerScreen(index: Int) {
    val imageUrls = (viewState.value as? AreaViewState.Content)?.area
      ?.images
      ?.map { it.url } ?: return
    val imageViewerScreen = ImageViewerScreen(
      urls = imageUrls,
      index = index,
    )
    viewModelScope.launch { navigator.navigate(imageViewerScreen) }
  }

  private fun openGalleryScreen() {
    val imageUrls = (viewState.value as? AreaViewState.Content)?.area
      ?.images
      ?.map { it.url } ?: return

    val galleryScreen = GalleryScreen(urls = imageUrls)
    viewModelScope.launch { navigator.navigate(galleryScreen) }
  }

  override fun onImageTagClick(tag: Image.Tag) {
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

  override fun onRetryClick() {
    _viewState.update {
      AreaViewState.Loading(
        name = it.name,
        path = it.path,
      )
    }
    fetchArea(args.id)
  }
}
