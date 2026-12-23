package io.openbeta.data.user

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.github.michaelbull.result.fold
import io.openbeta.data.media.Image
import io.openbeta.data.media.ImagePageKey
import io.openbeta.data.media.toDomainModel
import io.openbeta.data.remote.user.UserImageRemoteDataSource
import kotlin.takeIf

internal class UserImagePagingSource(
  private val userId: String,
  private val userImageRemoteDataSource: UserImageRemoteDataSource,
) : PagingSource<ImagePageKey, Image>() {

  override fun getRefreshKey(state: PagingState<ImagePageKey, Image>) = ImagePageKey(
    imageCount = state.pages.sumOf { page -> page.data.size },
  )

  override suspend fun load(params: LoadParams<ImagePageKey>): LoadResult<ImagePageKey, Image> {
    val key = params.key ?: ImagePageKey()
    val response = userImageRemoteDataSource.getImages(
      userId = userId,
      after = key.after,
      numberPerPage = params.loadSize.coerceAtLeast(key.imageCount),
    )

    return response.fold(
      success = { images ->
        val mediaConnection = images.mediaConnection
        val hasNextPage = mediaConnection.pageInfo.hasNextPage
        val cursor = mediaConnection.edges.lastOrNull()?.cursor

        LoadResult.Page(
          data = mediaConnection.edges.mapNotNull {
            it.node?.mediaFragment?.toDomainModel(targetId = userId)
          },
          prevKey = null,
          nextKey = cursor.takeIf { hasNextPage }?.let { ImagePageKey(after = it) },
        )
      },
      failure = { error ->
        LoadResult.Error(IllegalStateException("Failure fetching user images $error"))
      },
    )
  }
}
