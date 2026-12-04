package io.openbeta.features.imageviewer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.cachedIn
import io.openbeta.data.area.AreaImagePagingSourceFactory
import io.openbeta.data.climb.ClimbImagePagingSourceFactory
import io.openbeta.data.media.Image
import io.openbeta.data.user.UserImagePagingSourceFactory
import io.openbeta.features.area.AreaScreen
import io.openbeta.features.climb.ClimbScreen
import io.openbeta.features.imageviewer.ImageViewerUiAction.BackClick
import io.openbeta.features.imageviewer.ImageViewerUiAction.ScreenClick
import io.openbeta.features.imageviewer.ImageViewerUiAction.TagClick
import io.openbeta.features.imageviewer.ImageViewerUiAction.UsernameClick
import io.openbeta.features.profile.ProfileScreen
import io.openbeta.navigation.Navigator
import io.openbeta.util.common.log.log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val IMAGE_PAGE_SIZE = 5

internal class ImageViewerViewModel(
  private val args: ImageViewerScreenArgs,
  private val navigator: Navigator,
  private val areaImagePagingSourceFactory: AreaImagePagingSourceFactory,
  private val climbImagePagingSourceFactory: ClimbImagePagingSourceFactory,
  private val userImagePagingSourceFactory: UserImagePagingSourceFactory,
) : ViewModel() {

  private val _viewState = MutableStateFlow(
    ImageViewerViewState(
      index = args.index,
    ),
  )
  val viewState = _viewState.asStateFlow()

  private val imagePagingConfig = PagingConfig(
    pageSize = IMAGE_PAGE_SIZE,
    // we need to fetch all previous images to allow for swiping backwards.
    initialLoadSize = args.index + 1 + IMAGE_PAGE_SIZE,
  )
  private val pagingSource: PagingSource<String, Image>
    get() = when (args.source) {
      Source.Area -> areaImagePagingSourceFactory.createPagingSource(areaId = args.id)
      Source.Climb -> climbImagePagingSourceFactory.createPagingSource(climbId = args.id)
      Source.User -> userImagePagingSourceFactory.createPagingSource(userId = args.id)
    }

  val images = Pager(
    config = imagePagingConfig,
  ) { pagingSource }
    .flow
    .cachedIn(viewModelScope)

  fun onUiAction(action: ImageViewerUiAction) {
    log.i { "Ui Action: $action" }
    when (action) {
      BackClick -> onBackClick()
      ScreenClick -> onScreenClick()
      is TagClick -> onTagClick(action.tag)
      is UsernameClick -> onUsernameClick(action.userId)
    }
  }

  private fun onBackClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  private fun onTagClick(tag: Image.Tag) {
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

  private fun onUsernameClick(userId: String) {
    val screen = ProfileScreen(userId = userId)
    viewModelScope.launch { navigator.navigate(screen) }
  }

  private fun onScreenClick() = _viewState.update { state ->
    state.copy(
      uiVisible = !state.uiVisible,
    )
  }
}
