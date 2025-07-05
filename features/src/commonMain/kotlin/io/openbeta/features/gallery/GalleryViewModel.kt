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
import io.openbeta.features.imageviewer.ImageViewerScreen
import io.openbeta.navigation.Navigator
import kotlinx.coroutines.launch
import io.openbeta.features.imageviewer.Source as ImageViewerSource

private const val IMAGE_PAGE_SIZE = 10
private const val IMAGE_INITIAL_LOAD_SIZE = IMAGE_PAGE_SIZE * 2

internal class GalleryViewModel(
  private val args: GalleryScreenArgs,
  private val areaImagePagingSourceFactory: AreaImagePagingSourceFactory,
  private val climbImagePagingSourceFactory: ClimbImagePagingSourceFactory,
  private val navigator: Navigator,
) : ViewModel() {

  private val imagePagingConfig = PagingConfig(
    pageSize = IMAGE_PAGE_SIZE,
    initialLoadSize = IMAGE_INITIAL_LOAD_SIZE,
  )
  private val pagingSource: PagingSource<String, Image>
    get() = when (args.source) {
      Source.Area -> areaImagePagingSourceFactory.createPagingSource(areaId = args.id)
      Source.Climb -> climbImagePagingSourceFactory.createPagingSource(climbId = args.id)
    }

  val imageFlow = Pager(imagePagingConfig) { pagingSource }
    .flow
    .cachedIn(viewModelScope)

  fun onBackClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  fun onImageClick(index: Int) {
    val imageViewerScreen = ImageViewerScreen(
      id = args.id,
      source = args.source.toImageViewerSource(),
      index = index,
    )
    viewModelScope.launch { navigator.navigate(imageViewerScreen) }
  }
}

private fun Source.toImageViewerSource() = when (this) {
  Source.Area -> ImageViewerSource.Area
  Source.Climb -> ImageViewerSource.Climb
}
