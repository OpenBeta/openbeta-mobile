package io.openbeta.features.climb

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import io.openbeta.data.bookmark.BookmarkRepository
import io.openbeta.data.climb.Climb
import io.openbeta.data.climb.ClimbImagePagingSourceFactory
import io.openbeta.data.climb.ClimbRepository
import io.openbeta.data.media.ImageUploadService
import io.openbeta.data.media.MediaEntityType
import io.openbeta.data.user.UserRepository
import io.openbeta.features.area.AreaScreen
import io.openbeta.features.climb.ClimbUiAction.AddImageClick
import io.openbeta.features.climb.ClimbUiAction.BackClick
import io.openbeta.features.climb.ClimbUiAction.BookmarkClick
import io.openbeta.features.climb.ClimbUiAction.EditDescriptionClick
import io.openbeta.features.climb.ClimbUiAction.EditLocationClick
import io.openbeta.features.climb.ClimbUiAction.EditProtectionClick
import io.openbeta.features.climb.ClimbUiAction.ImageClick
import io.openbeta.features.climb.ClimbUiAction.LocationClick
import io.openbeta.features.climb.ClimbUiAction.PathSectionClick
import io.openbeta.features.climb.ClimbUiAction.RetryClick
import io.openbeta.features.climb.ClimbUiAction.ShareClick
import io.openbeta.features.climb.ClimbUiAction.ShowAllImagesClick
import io.openbeta.features.climb.ClimbUiAction.TickClick
import io.openbeta.features.climb.ClimbUiAction.ViewTicksClick
import io.openbeta.features.climb.edit.EditClimbContentDialog
import io.openbeta.features.climb.edit.EditClimbContentType
import io.openbeta.features.gallery.GalleryScreen
import io.openbeta.features.imageviewer.ImageViewerScreen
import io.openbeta.features.tick.TickDialog
import io.openbeta.features.ticklist.TickListScreen
import io.openbeta.file.FilePickerController
import io.openbeta.navigation.Navigator
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.map.MapLauncher
import io.openbeta.ui.common.share.ShareLauncher
import io.openbeta.util.common.date.toLong
import io.openbeta.util.common.date.today
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import io.openbeta.util.common.result.getOrDefault
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.climb_screen_bookmark_error_message
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_urls_open_beta_climb
import org.jetbrains.compose.resources.getString
import io.openbeta.features.gallery.Source as GallerySource
import io.openbeta.features.imageviewer.Source as ImageViewerSource

private const val IMAGE_PAGE_SIZE = 5
private const val IMAGE_INITIAL_LOAD_SIZE = IMAGE_PAGE_SIZE * 2

@Suppress("detekt:LongParameterList")
internal class ClimbViewModel(
  val args: ClimbScreenArgs,
  private val climbRepository: ClimbRepository,
  private val bookmarkRepository: BookmarkRepository,
  private val userRepository: UserRepository,
  private val navigator: Navigator,
  private val mapLauncher: MapLauncher,
  private val shareLauncher: ShareLauncher,
  private val snackbarManager: SnackbarManager,
  private val imageUploadService: ImageUploadService,
  private val filePickerController: FilePickerController,
  imagePagingSourceFactory: ClimbImagePagingSourceFactory,
) : ViewModel() {

  private val _viewState = MutableStateFlow<ClimbViewState>(
    ClimbViewState.Loading(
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
    imagePagingSourceFactory.createPagingSource(climbId = args.id)
  }.flow.cachedIn(viewModelScope)

  private var climbJob: Job? = null

  init {
    fetchClimb(args.id)
    observeLoginStatus()
  }

  private fun observeLoginStatus() = userRepository.currentlyLoggedInUser
    .onEach { user -> onUserLoginStatusChange(user != null) }
    .launchIn(viewModelScope)

  private fun fetchClimb(climbId: String) {
    climbJob?.cancel()
    climbJob = climbRepository.getClimb(climbId)
      .onEach(::onFetchClimbResult)
      .launchIn(viewModelScope)
  }

  private suspend fun onFetchClimbResult(result: Result<Climb>) {
    result.onSuccess { onFetchClimbSuccess(it) }
      .onFailure(::onFetchClimbFailure)
  }

  private suspend fun onFetchClimbSuccess(climb: Climb) {
    val isBookmarked = bookmarkRepository.isClimbBookmarked(climb.id)
      .getOrDefault(false)
    val isUserLoggedIn = userRepository.currentlyLoggedInUser.value != null
    _viewState.update {
      ClimbViewState.Content(
        climb = climb,
        isBookmarked = isBookmarked,
        isUserLoggedIn = isUserLoggedIn,
        canEdit = isUserLoggedIn,
        canAddImage = isUserLoggedIn,
      )
    }
  }

  private fun onUserLoginStatusChange(userLoggedIn: Boolean) = _viewState.update { state ->
    (state as? ClimbViewState.Content)?.copy(
      isUserLoggedIn = userLoggedIn,
      canEdit = userLoggedIn,
      canAddImage = userLoggedIn,
    ) ?: state
  }

  private fun onFetchClimbFailure(error: Error) = _viewState.update { state ->
    if (error is Error.Network) {
      ClimbViewState.NetworkError(
        name = state.name,
        path = state.path,
      )
    } else {
      ClimbViewState.UnknownError(
        name = state.name,
        path = state.path,
      )
    }
  }

  @Suppress("detekt:CyclomaticComplexMethod")
  fun onUiAction(action: ClimbUiAction) {
    log.i { "Ui Action: $action" }
    when (action) {
      AddImageClick -> onAddImageClick()
      BackClick -> onBackClick()
      BookmarkClick -> onBookmarkClick()
      EditDescriptionClick -> onEditDescriptionClick()
      EditLocationClick -> onEditLocationClick()
      EditProtectionClick -> onEditProtectionClick()
      is ImageClick -> onImageClick(action.index)
      LocationClick -> onLocationClick()
      is PathSectionClick -> onPathSectionClick(action.pathSection)
      RetryClick -> onRetryClick()
      ShareClick -> onShareClick()
      ShowAllImagesClick -> onShowAllImagesClick()
      TickClick -> onTickClick()
      ViewTicksClick -> onViewTicksClick()
    }
  }

  private fun onBackClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  private fun onTickClick() {
    val climb = (viewState.value as? ClimbViewState.Content)?.climb ?: return
    val dialog = TickDialog(
      isEditing = false,
      date = today().toLong(),
      climbId = climb.id,
      climbName = climb.name,
      climbGrade = climb.grade,
      isBoulder = climb.isBoulder,
    )
    viewModelScope.launch { navigator.navigate(dialog) }
  }

  private fun onViewTicksClick() {
    val screen = TickListScreen(climbId = args.id)
    viewModelScope.launch { navigator.navigate(screen) }
  }

  private fun onBookmarkClick() {
    val isBookmarked = (viewState.value as ClimbViewState.Content).isBookmarked
    _viewState.update { state ->
      (state as ClimbViewState.Content).copy(
        isBookmarked = !isBookmarked,
      )
    }
    if (isBookmarked) removeBookmark() else bookmarkClimb()
  }

  private fun bookmarkClimb() = viewModelScope.launch {
    val climb = (viewState.value as ClimbViewState.Content).climb
    bookmarkRepository.bookmarkClimb(climb)
      .onFailure { onBookmarkFailure() }
  }

  private suspend fun onBookmarkFailure() {
    _viewState.update {
      (it as ClimbViewState.Content).copy(isBookmarked = false)
    }
    snackbarManager.showSnackbar(getString(Res.string.climb_screen_bookmark_error_message))
  }

  private fun removeBookmark() = viewModelScope.launch {
    bookmarkRepository.removeClimbBookmark(args.id)
      .onFailure { onRemoveBookmarkFailure() }
  }

  private suspend fun onRemoveBookmarkFailure() {
    _viewState.update {
      (it as ClimbViewState.Content).copy(isBookmarked = true)
    }
    snackbarManager.showSnackbar(getString(Res.string.common_generic_error_message))
  }

  private fun showErrorSnackbar() = viewModelScope.launch {
    snackbarManager.showSnackbar(getString(Res.string.common_generic_error_message))
  }

  private fun onShareClick() {
    viewModelScope.launch {
      val url = getString(
        resource = Res.string.common_urls_open_beta_climb,
        formatArgs = arrayOf(args.id),
      )
      shareLauncher.launchShareMenu(url)
        .onFailure { showErrorSnackbar() }
    }
  }

  private fun onPathSectionClick(pathSection: String) {
    val climb = (viewState.value as? ClimbViewState.Content)?.climb ?: return
    val pathIndex = climb.pathTokens.indexOf(pathSection)
    val ancestorId = climb.ancestorIds[pathIndex]
    val ancestorPath = climb.pathTokens.subList(fromIndex = 0, toIndex = pathIndex + 1)

    val areaScreen = AreaScreen(
      id = ancestorId,
      name = pathSection,
      path = ancestorPath,
    )
    viewModelScope.launch { navigator.navigate(areaScreen) }
  }

  private fun onLocationClick() = (viewState.value as? ClimbViewState.Content)?.run {
    val location = climb.location ?: return@run

    mapLauncher.openMap(
      location = location,
      name = climb.name,
    ).onFailure { showErrorSnackbar() }
  } ?: Unit

  private fun onShowAllImagesClick() {
    openGalleryScreen()
  }

  private fun onImageClick(index: Int) {
    openImageViewerScreen(index)
  }

  private fun onAddImageClick() {
    viewModelScope.launch {
      filePickerController.pickImage()?.let { source ->
        imageUploadService.uploadImage(
          source = source,
          entityId = args.id,
          entityType = MediaEntityType.Climb,
        )
      }
    }
  }

  private fun openImageViewerScreen(index: Int) {
    val imageViewerScreen = ImageViewerScreen(
      id = args.id,
      source = ImageViewerSource.Climb.name,
      index = index,
    )
    viewModelScope.launch { navigator.navigate(imageViewerScreen) }
  }

  private fun openGalleryScreen() {
    val galleryScreen = GalleryScreen(
      id = args.id,
      source = GallerySource.Climb.name,
    )
    viewModelScope.launch { navigator.navigate(galleryScreen) }
  }

  private fun onEditDescriptionClick() {
    val editClimbContentDialog = EditClimbContentDialog(
      id = args.id,
      content = (viewState.value as ClimbViewState.Content).climb.description.general,
      type = EditClimbContentType.Description.name,
    )
    viewModelScope.launch { navigator.navigate(editClimbContentDialog) }
  }

  private fun onEditLocationClick() {
    val editClimbContentDialog = EditClimbContentDialog(
      id = args.id,
      content = (viewState.value as ClimbViewState.Content).climb.description.location,
      type = EditClimbContentType.Location.name,
    )
    viewModelScope.launch { navigator.navigate(editClimbContentDialog) }
  }

  private fun onEditProtectionClick() {
    val editClimbContentDialog = EditClimbContentDialog(
      id = args.id,
      content = (viewState.value as ClimbViewState.Content).climb.description.protection,
      type = EditClimbContentType.Protection.name,
    )
    viewModelScope.launch { navigator.navigate(editClimbContentDialog) }
  }

  private fun onRetryClick() {
    _viewState.update { state ->
      ClimbViewState.Loading(
        name = state.name,
        path = state.path,
      )
    }
    fetchClimb(args.id)
  }
}
