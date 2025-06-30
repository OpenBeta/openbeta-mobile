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
import io.openbeta.navigation.Navigator
import kotlinx.coroutines.launch

private const val IMAGE_PAGE_SIZE = 10

internal class GalleryViewModel(
  private val args: GalleryScreenArgs,
  private val areaImagePagingSourceFactory: AreaImagePagingSourceFactory,
  private val climbImagePagingSourceFactory: ClimbImagePagingSourceFactory,
  private val navigator: Navigator,
) : ViewModel() {

  private val imagePagingConfig = PagingConfig(
    pageSize = IMAGE_PAGE_SIZE,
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
    TODO("Update once the image viewer screen supports pagination")
  }
}
