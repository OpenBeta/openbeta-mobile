package io.openbeta.features.gallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.cachedIn
import io.openbeta.data.area.AreaImagePagingSourceFactory
import io.openbeta.data.climb.ClimbImagePagingSourceFactory
import io.openbeta.data.media.Image
import io.openbeta.data.media.ImageUploadService
import io.openbeta.data.media.MediaEntityType
import io.openbeta.data.user.UserImagePagingSourceFactory
import io.openbeta.data.user.UserRepository
import io.openbeta.features.gallery.GalleryUiAction.AddImageClick
import io.openbeta.features.gallery.GalleryUiAction.BackClick
import io.openbeta.features.gallery.GalleryUiAction.ImageClick
import io.openbeta.features.gallery.Source.Area
import io.openbeta.features.gallery.Source.Climb
import io.openbeta.features.gallery.Source.User
import io.openbeta.features.imageviewer.ImageViewerScreen
import io.openbeta.file.FilePickerController
import io.openbeta.navigation.Navigator
import io.openbeta.util.common.log.log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import io.openbeta.features.imageviewer.Source as ImageViewerSource

private const val IMAGE_PAGE_SIZE = 10
private const val IMAGE_INITIAL_LOAD_SIZE = IMAGE_PAGE_SIZE * 2

@Suppress("detekt:LongParameterList")
internal class GalleryViewModel(
  private val args: GalleryScreenArgs,
  private val userRepository: UserRepository,
  private val areaImagePagingSourceFactory: AreaImagePagingSourceFactory,
  private val climbImagePagingSourceFactory: ClimbImagePagingSourceFactory,
  private val userImagePagingSourceFactory: UserImagePagingSourceFactory,
  private val imageUploadService: ImageUploadService,
  private val navigator: Navigator,
  private val filePickerController: FilePickerController,
) : ViewModel() {

  private val _viewState = MutableStateFlow(
    GalleryScreenViewState(
      addImageButtonVisible = args.source != User && userRepository.currentlyLoggedInUser.value != null,
    ),
  )
  val viewState = _viewState.asStateFlow()

  private val imagePagingConfig = PagingConfig(
    pageSize = IMAGE_PAGE_SIZE,
    initialLoadSize = IMAGE_INITIAL_LOAD_SIZE,
  )
  private val pagingSource: PagingSource<String, Image>
    get() = when (args.source) {
      Area -> areaImagePagingSourceFactory.createPagingSource(areaId = args.id)
      Climb -> climbImagePagingSourceFactory.createPagingSource(climbId = args.id)
      User -> userImagePagingSourceFactory.createPagingSource(userId = args.id)
    }

  val images = Pager(imagePagingConfig) { pagingSource }
    .flow
    .cachedIn(viewModelScope)

  init {
    observeLoginStatus()
  }

  private fun observeLoginStatus() = userRepository.currentlyLoggedInUser
    .map { it != null }
    .onEach(::onUserLoginStatusChange)
    .launchIn(viewModelScope)

  private fun onUserLoginStatusChange(userLoggedIn: Boolean) = _viewState.update {
    it.copy(addImageButtonVisible = args.source != User && userLoggedIn)
  }

  fun onUiAction(action: GalleryUiAction) {
    log.i { "Ui Action: $action" }
    when (action) {
      BackClick -> onBackClick()
      is ImageClick -> onImageClick(action.index)
      AddImageClick -> onAddImageClick()
    }
  }

  private fun onBackClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  private fun onImageClick(index: Int) {
    val imageViewerScreen = ImageViewerScreen(
      id = args.id,
      source = args.source.toImageViewerSource().name,
      index = index,
    )
    viewModelScope.launch { navigator.navigate(imageViewerScreen) }
  }

  private fun onAddImageClick() {
    viewModelScope.launch {
      filePickerController.pickImage()?.let { source ->
        imageUploadService.uploadImage(
          source = source,
          entityId = args.id,
          entityType = args.source.toMediaEntityType(),
        )
      }
    }
  }
}

private fun Source.toImageViewerSource() = when (this) {
  Area -> ImageViewerSource.Area
  Climb -> ImageViewerSource.Climb
  User -> ImageViewerSource.User
}

private fun Source.toMediaEntityType() = when (this) {
  Area -> MediaEntityType.Area
  Climb -> MediaEntityType.Climb
  User -> error("Cannot upload images to a user profile")
}
