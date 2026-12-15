package io.openbeta.features.gallery

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.retain.retain
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.cachedIn
import androidx.paging.compose.collectAsLazyPagingItems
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
import io.openbeta.features.imageviewer.ImageViewerNavKey
import io.openbeta.file.FilePickerController
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.log.log
import kotlinx.coroutines.launch
import io.openbeta.features.imageviewer.Source as ImageViewerSource

private const val IMAGE_PAGE_SIZE = 10
private const val IMAGE_INITIAL_LOAD_SIZE = IMAGE_PAGE_SIZE * 2

@Suppress("detekt:LongParameterList")
internal class GalleryUiModel(
  private val navKey: GalleryNavKey,
  private val navigator: GalleryNavigator,
  private val userRepository: UserRepository,
  private val areaImagePagingSourceFactory: AreaImagePagingSourceFactory,
  private val climbImagePagingSourceFactory: ClimbImagePagingSourceFactory,
  private val userImagePagingSourceFactory: UserImagePagingSourceFactory,
  private val imageUploadService: ImageUploadService,
  private val filePickerController: FilePickerController,
) : UiModel<GalleryUiState> {

  private val source = Source.valueOf(navKey.source)

  private val imagePagingConfig = PagingConfig(
    pageSize = IMAGE_PAGE_SIZE,
    initialLoadSize = IMAGE_INITIAL_LOAD_SIZE,
  )
  private val pagingSource: PagingSource<String, Image>
    get() = when (source) {
      Area -> areaImagePagingSourceFactory.createPagingSource(areaId = navKey.id)
      Climb -> climbImagePagingSourceFactory.createPagingSource(climbId = navKey.id)
      User -> userImagePagingSourceFactory.createPagingSource(userId = navKey.id)
    }

  @Composable
  override fun produceState(): GalleryUiState {
    val scope = retainCoroutineScope()
    val images = retain {
      Pager(imagePagingConfig) { pagingSource }
        .flow
        .cachedIn(scope)
    }
    val currentlyLoggedInUser by userRepository.currentlyLoggedInUser.collectAsStateWithLifecycle()

    return GalleryUiState(
      addImageButtonVisible = source != User && currentlyLoggedInUser != null,
      images = images.collectAsLazyPagingItems(),
      onAction = { action -> scope.launch { onAction(action) } },
    )
  }

  private suspend fun onAction(action: GalleryUiAction) {
    log.i { "Ui Action: $action" }

    when (action) {
      BackClick -> navigator.goBack()
      is ImageClick -> onImageClick(action.index)
      AddImageClick -> onAddImageClick()
    }
  }

  private fun onImageClick(index: Int) {
    navigator.goToImageViewer(
      ImageViewerNavKey(
        id = navKey.id,
        source = source.toImageViewerSource().name,
        index = index,
      ),
    )
  }

  private suspend fun onAddImageClick() {
    filePickerController.pickImage()?.let { imageSource ->
      imageUploadService.uploadImage(
        source = imageSource,
        entityId = navKey.id,
        entityType = source.toMediaEntityType(),
      )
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
