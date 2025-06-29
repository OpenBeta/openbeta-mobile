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
import io.openbeta.data.media.ImageRepository
import io.openbeta.data.user.UserRepository
import io.openbeta.features.area.AreaScreen
import io.openbeta.features.gallery.GalleryScreen
import io.openbeta.features.imageviewer.ImageViewerScreen
import io.openbeta.features.tick.TickDialog
import io.openbeta.features.ticklist.TickListScreen
import io.openbeta.navigation.Navigator
import io.openbeta.ui.common.map.MapLauncher
import io.openbeta.ui.common.share.ShareLauncher
import io.openbeta.ui.common.snackbar.SnackbarManager
import io.openbeta.util.common.date.toLong
import io.openbeta.util.common.date.today
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.Result
import io.openbeta.util.common.result.getOrDefault
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.climb_screen_bookmark_error_message
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_urls_open_beta_climb
import org.jetbrains.compose.resources.getString

private const val IMAGE_PAGE_SIZE = 10

@Suppress("detekt:LongParameterList")
internal class ClimbViewModel(
  val args: ClimbScreenArgs,
  private val climbRepository: ClimbRepository,
  private val bookmarkRepository: BookmarkRepository,
  private val imageRepository: ImageRepository,
  private val userRepository: UserRepository,
  private val navigator: Navigator,
  private val mapLauncher: MapLauncher,
  private val shareLauncher: ShareLauncher,
  private val snackbarManager: SnackbarManager,
  imagePagingSourceFactory: ClimbImagePagingSourceFactory,
) : ViewModel(), ClimbScreenActionHandler {

  private val _viewState = MutableStateFlow<ClimbViewState>(
    ClimbViewState.Loading(
      name = args.name,
      path = args.path.toImmutableList(),
    ),
  )
  val viewState = _viewState.asStateFlow()

  private val imagePagingConfig = PagingConfig(
    pageSize = IMAGE_PAGE_SIZE,
  )
  val images = Pager(imagePagingConfig) {
    imagePagingSourceFactory.createPagingSource(climbId = args.id)
  }.flow.cachedIn(viewModelScope)

  init {
    fetchClimb(args.id)
  }

  private fun fetchClimb(climbId: String) = viewModelScope.launch {
    val isBookmarked = bookmarkRepository.isClimbBookmarked(climbId)
      .getOrDefault(false)
    climbRepository.getClimb(climbId)
      .onSuccess { climb ->
        onFetchClimbSuccess(
          climb = climb,
          isBookmarked = isBookmarked,
        )
      }
      .onFailure(::onFetchClimbFailure)
  }

  private fun onFetchClimbSuccess(
    climb: Climb,
    isBookmarked: Boolean,
  ) = _viewState.update {
    ClimbViewState.Content(
      climb,
      isBookmarked = isBookmarked,
      userLoggedIn = userRepository.currentlyLoggedInUser.value != null,
    )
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

  override fun onBackClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  override fun onTickClick() {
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

  override fun onViewTicksClick() {
    val screen = TickListScreen(climbId = args.id)
    viewModelScope.launch { navigator.navigate(screen) }
  }

  override fun onBookmarkClick() {
    val isBookmarked = (viewState.value as ClimbViewState.Content).isBookmarked
    _viewState.update {
      (it as ClimbViewState.Content).copy(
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
    snackbarManager.showSnackbar(Res.string.climb_screen_bookmark_error_message)
  }

  private fun removeBookmark() = viewModelScope.launch {
    bookmarkRepository.removeClimbBookmark(args.id)
      .onFailure { onRemoveBookmarkFailure() }
  }

  private suspend fun onRemoveBookmarkFailure() {
    _viewState.update {
      (it as ClimbViewState.Content).copy(isBookmarked = true)
    }
    snackbarManager.showSnackbar(Res.string.common_generic_error_message)
  }

  override fun onShareClick() {
    viewModelScope.launch {
      val url = getString(
        resource = Res.string.common_urls_open_beta_climb,
        formatArgs = arrayOf(args.id),
      )
      shareLauncher.launchShareMenu(url)
    }
  }

  override fun onPathSectionClick(pathSection: String) {
    val climb = (viewState.value as? ClimbViewState.Content)?.climb ?: return
    val pathIndex = climb.pathTokens.indexOf(pathSection)
    val ancestorId = climb.ancestorIds[pathIndex]
    val ancestorPath = climb.pathTokens.subList(0, pathIndex + 1)

    val areaScreen = AreaScreen(
      id = ancestorId,
      name = pathSection,
      path = ancestorPath,
    )
    viewModelScope.launch { navigator.navigate(areaScreen) }
  }

  override fun onLocationClick() = (viewState.value as? ClimbViewState.Content)?.run {
    val location = climb.location ?: return@run

    mapLauncher.openMap(
      location = location,
      name = climb.name,
    )
  } ?: Unit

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
    val images = (viewState.value as ClimbViewState.Content).climb.images

    return imageRepository.putImages(images)
      .onFailure { onSaveImagesFailure() }
  }

  private suspend fun onSaveImagesFailure() {
    snackbarManager.showSnackbar(Res.string.common_generic_error_message)
  }

  private fun openImageViewerScreen(index: Int) {
    val imageUrls = (viewState.value as? ClimbViewState.Content)?.climb
      ?.images
      ?.map { it.url } ?: return
    val imageViewerScreen = ImageViewerScreen(
      urls = imageUrls,
      index = index,
    )
    viewModelScope.launch { navigator.navigate(imageViewerScreen) }
  }

  private fun openGalleryScreen() {
    val imageUrls = (viewState.value as? ClimbViewState.Content)?.climb
      ?.images
      ?.map { it.url } ?: return

    val galleryScreen = GalleryScreen(urls = imageUrls)
    viewModelScope.launch { navigator.navigate(galleryScreen) }
  }

  override fun onRetryClick() {
    _viewState.update {
      ClimbViewState.Loading(
        name = it.name,
        path = it.path,
      )
    }
    fetchClimb(args.id)
  }
}
