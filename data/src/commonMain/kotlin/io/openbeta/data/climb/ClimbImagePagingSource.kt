package io.openbeta.data.climb

import androidx.paging.PagingSource
import androidx.paging.PagingState
import io.openbeta.data.media.Image
import io.openbeta.data.media.toDomainModel
import io.openbeta.data.remote.climb.ClimbImageRemoteDataSource
import io.openbeta.util.common.result.Result
import kotlin.takeIf

internal class ClimbImagePagingSource(
  private val climbId: String,
  private val climbImageRemoteDataSource: ClimbImageRemoteDataSource,
) : PagingSource<String, Image>() {

  override fun getRefreshKey(state: PagingState<String, Image>) = state.anchorPosition?.let { anchorPosition ->
    state.closestPageToPosition(anchorPosition)?.nextKey
  }

  override suspend fun load(params: LoadParams<String>): LoadResult<String, Image> {
    val currentPage = params.key
    val numberPerPage = params.loadSize
    val response = climbImageRemoteDataSource.getImages(
      climbId = climbId,
      after = currentPage,
      numberPerPage = numberPerPage,
    )

    return if (response.isSuccess) {
      val mediaConnection = (response as Result.Success).value.mediaConnection
      val hasNextPage = mediaConnection.pageInfo.hasNextPage
      val cursor = mediaConnection.edges.lastOrNull()?.cursor

      LoadResult.Page(
        data = mediaConnection.edges.mapNotNull {
          it.node?.mediaFragment?.toDomainModel(targetId = climbId)
        },
        prevKey = null,
        nextKey = (cursor).takeIf { hasNextPage },
      )
    } else {
      val error = (response as Result.Failure).error
      LoadResult.Error(IllegalStateException("Failure fetching climb images $error"))
    }
  }
}
