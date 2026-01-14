package io.openbeta.features.area

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import io.openbeta.data.area.Area
import io.openbeta.data.area.AreaImagePagingSourceFactory
import io.openbeta.data.area.AreaRepository
import io.openbeta.data.bookmark.BookmarkRepository
import io.openbeta.data.climbfilter.ClimbFilter
import io.openbeta.data.climbfilter.ClimbFilterRepository
import io.openbeta.data.media.Image
import io.openbeta.data.media.ImageUploadService
import io.openbeta.data.media.MediaEntityType
import io.openbeta.data.user.UserRepository
import io.openbeta.features.area.edit.EditAreaContentDialog
import io.openbeta.features.climb.ClimbScreen
import io.openbeta.features.climbfilter.ClimbFilterSheet
import io.openbeta.features.gallery.GalleryScreen
import io.openbeta.features.home.HomeScreen
import io.openbeta.features.home.SEARCH_EXPANDED_KEY
import io.openbeta.features.imageviewer.ImageViewerScreen
import io.openbeta.features.map.MapController
import io.openbeta.features.organization.OrganizationDialog
import io.openbeta.file.FilePickerController
import io.openbeta.navigation.Navigator
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.map.MapLauncher
import io.openbeta.ui.common.share.ShareLauncher
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.Result
import io.openbeta.util.common.result.getOrDefault
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.io.RawSource
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.area_screen_bookmark_error_message
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_urls_open_beta_area
import org.jetbrains.compose.resources.getString
import io.openbeta.features.gallery.Source as GallerySource
import io.openbeta.features.imageviewer.Source as ImageViewerSource

private const val IMAGE_PAGE_SIZE = 5
private const val IMAGE_INITIAL_LOAD_SIZE = IMAGE_PAGE_SIZE * 2

@Suppress("detekt:LongParameterList")
internal class AreaViewModel(
  private val args: AreaScreenArgs,
  private val areaRepository: AreaRepository,
  private val bookmarkRepository: BookmarkRepository,
  private val climbFilterRepository: ClimbFilterRepository,
  private val userRepository: UserRepository,
  private val mapLauncher: MapLauncher,
  private val shareLauncher: ShareLauncher,
  private val navigator: Navigator,
  private val snackbarManager: SnackbarManager,
  private val mapController: MapController,
  private val imageUploadService: ImageUploadService,
  private val filePickerController: FilePickerController,
  areaImagePagingSourceFactory: AreaImagePagingSourceFactory,
) : ViewModel(), AreaScreenActionHandler {

  private val _viewState = MutableStateFlow<AreaViewState>(
    AreaViewState.Loading(
      name = args.name,
      path = args.path.toImmutableList(),
    ),
  )
  val viewState = _viewState.asStateFlow()

  private val imagePagingConfig = PagingConfig(
    pageSize = IMAGE_PAGE_SIZE,
    initialLoadSize = IMAGE_INITIAL_LOAD_SIZE,
  )
  val images = Pager(imagePagingConfig) {
    areaImagePagingSourceFactory.createPagingSource(areaId = args.id)
  }.flow.cachedIn(viewModelScope)

  private var areaJob: Job? = null

  init {
    fetchArea(args.id)
    observeLoginStatus()
  }

  private fun observeLoginStatus() = userRepository.currentlyLoggedInUser
    .onEach { user -> onUserLoginStatusChange(user != null) }
    .launchIn(viewModelScope)

  private fun fetchArea(areaId: String) {
    areaJob?.cancel()
    areaJob = combine(
      areaRepository.getArea(areaId),
      climbFilterRepository.climbFilter,
    ) { areaResult, filter -> Pair(areaResult, filter) }
      .onEach { (areaResult, filter) ->
        onFetchAreaResult(
          result = areaResult,
          filter = filter,
        )
      }.launchIn(viewModelScope)
  }

  private suspend fun onFetchAreaResult(
    result: Result<Area>,
    filter: ClimbFilter,
  ) = result.onSuccess {
    onFetchAreaSuccess(
      area = it,
      filter = filter,
    )
  }.onFailure(::onFetchAreaFailure)

  private suspend fun onFetchAreaSuccess(
    area: Area,
    filter: ClimbFilter,
  ) {
    val isBookmarked = bookmarkRepository.isAreaBookmarked(area.id)
      .getOrDefault(false)
    val isUserLoggedIn = userRepository.currentlyLoggedInUser.value != null
    val filteredClimbIds = filter.filter(area.climbs)
      .map { climb -> climb.id }
      .toImmutableList()

    _viewState.value = AreaViewState.Content(
      area = area,
      isBookmarked = isBookmarked,
      canEdit = isUserLoggedIn,
      canAddImage = isUserLoggedIn,
      filteredClimbIds = filteredClimbIds,
    )
  }

  private fun onUserLoginStatusChange(userLoggedIn: Boolean) = _viewState.update { state ->
    (state as? AreaViewState.Content)?.copy(
      canEdit = userLoggedIn,
      canAddImage = userLoggedIn,
    ) ?: state
  }

  private fun onFetchAreaFailure(error: Error) {
    // If we already have successfully fetched an area once, just keep showing that instead of an error
    if (viewState.value is AreaViewState.Content) return

    _viewState.update {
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
    snackbarManager.showSnackbar(getString(Res.string.area_screen_bookmark_error_message))
  }

  private fun removeBookmark() = viewModelScope.launch {
    bookmarkRepository.removeAreaBookmark(args.id)
      .onFailure { onRemoveBookmarkFailure() }
  }

  private suspend fun onRemoveBookmarkFailure() {
    _viewState.update {
      (it as AreaViewState.Content).copy(isBookmarked = true)
    }
    snackbarManager.showSnackbar(getString(Res.string.common_generic_error_message))
  }

  override fun onDownloadClick() {
    val area = (viewState.value as AreaViewState.Content).area
    viewModelScope.launch {
      areaRepository.downloadArea(area.ancestorIds)
        .onFailure {
          // TODO: Show snackbar
        }
    }
  }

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
    openGalleryScreen()
  }

  override fun onImageClick(index: Int) {
    openImageViewerScreen(index)
  }

  private fun openImageViewerScreen(index: Int) = viewModelScope.launch {
    val imageViewerScreen = ImageViewerScreen(
      id = args.id,
      source = ImageViewerSource.Area,
      index = index,
    )
    viewModelScope.launch { navigator.navigate(imageViewerScreen) }
  }

  private fun openGalleryScreen() {
    val galleryScreen = GalleryScreen(
      id = args.id,
      source = GallerySource.Area,
    )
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

  override fun onAddImageClick() {
    viewModelScope.launch {
      filePickerController.pickImage()?.let { source ->
        uploadImage(source)
      }
    }
  }

  private suspend fun uploadImage(source: RawSource) = imageUploadService.uploadImage(
    source = source,
    entityId = args.id,
    entityType = MediaEntityType.Area,
  )

  override fun onEditDescriptionClick() {
    val editAreaContentDialog = EditAreaContentDialog(
      id = args.id,
      content = (viewState.value as AreaViewState.Content).area.description,
      type = io.openbeta.features.area.edit.EditAreaContentType.Description,
    )
    viewModelScope.launch { navigator.navigate(editAreaContentDialog) }
  }

  override fun onEditLocationClick() {
    val editAreaContentDialog = EditAreaContentDialog(
      id = args.id,
      content = (viewState.value as AreaViewState.Content).area.areaLocation,
      type = io.openbeta.features.area.edit.EditAreaContentType.Location,
    )
    viewModelScope.launch { navigator.navigate(editAreaContentDialog) }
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
