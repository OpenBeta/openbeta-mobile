package io.openbeta.features.imageviewer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.cachedIn
import androidx.paging.compose.collectAsLazyPagingItems
import io.openbeta.data.area.AreaImagePagingSourceFactory
import io.openbeta.data.climb.ClimbImagePagingSourceFactory
import io.openbeta.data.media.Image
import io.openbeta.data.user.UserImagePagingSourceFactory
import io.openbeta.features.imageviewer.ImageViewerUiAction.BackClick
import io.openbeta.features.imageviewer.ImageViewerUiAction.MoreTagsClick
import io.openbeta.features.imageviewer.ImageViewerUiAction.ScreenClick
import io.openbeta.features.imageviewer.ImageViewerUiAction.TagClick
import io.openbeta.features.imageviewer.ImageViewerUiAction.TagsSheetDismiss
import io.openbeta.features.imageviewer.ImageViewerUiAction.UsernameClick
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.log.log

private const val IMAGE_PAGE_SIZE = 5

internal class ImageViewerUiModel(
  private val navKey: ImageViewerNavKey,
  private val navigator: ImageViewerNavigator,
  private val areaImagePagingSourceFactory: AreaImagePagingSourceFactory,
  private val climbImagePagingSourceFactory: ClimbImagePagingSourceFactory,
  private val userImagePagingSourceFactory: UserImagePagingSourceFactory,
) : UiModel<ImageViewerUiState> {

  private val imagePagingConfig = PagingConfig(
    pageSize = IMAGE_PAGE_SIZE,
    // we need to fetch all previous images to allow for swiping backwards.
    initialLoadSize = navKey.index + 1 + IMAGE_PAGE_SIZE,
  )
  private val pagingSource: PagingSource<String, Image>
    get() = when (Source.valueOf(navKey.source)) {
      Source.Area -> areaImagePagingSourceFactory.createPagingSource(areaId = navKey.id)
      Source.Climb -> climbImagePagingSourceFactory.createPagingSource(climbId = navKey.id)
      Source.User -> userImagePagingSourceFactory.createPagingSource(userId = navKey.id)
    }

  @Composable
  override fun produceState(): ImageViewerUiState {
    val scope = retainCoroutineScope()
    val images = retain {
      Pager(
        config = imagePagingConfig,
      ) { pagingSource }
        .flow
        .cachedIn(scope)
    }
    var uiVisible by retain { mutableStateOf(false) }
    var tagsSheetTags by retain { mutableStateOf<List<Image.Tag>?>(null) }

    return ImageViewerUiState(
      index = navKey.index,
      images = images.collectAsLazyPagingItems(),
      uiVisible = uiVisible,
      tagsSheetTags = tagsSheetTags,
      onAction = { action ->
        log.i { "Ui Action: $action" }
        when (action) {
          BackClick -> navigator.goBack()
          ScreenClick -> uiVisible = !uiVisible
          is TagClick -> {
            tagsSheetTags = null
            onTagClick(action.tag)
          }
          is UsernameClick -> navigator.goToProfile(action.userId)
          is MoreTagsClick -> tagsSheetTags = action.tags
          TagsSheetDismiss -> tagsSheetTags = null
        }
      },
    )
  }

  private fun onTagClick(tag: Image.Tag) {
    if (tag.type == Image.Tag.Type.Area) {
      navigator.goToArea(
        id = tag.targetId,
        name = tag.name,
        // Tags do not have path data right now
        path = emptyList(),
      )
    } else {
      navigator.goToClimb(
        id = tag.targetId,
        name = tag.name,
        // Tags do not have path data right now
        path = emptyList(),
      )
    }
  }
}
