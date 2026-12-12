package io.openbeta.data.remote.climb

import io.openbeta.data.remote.ClimbImagesQuery
import io.openbeta.util.common.result.ErrorOr

interface ClimbImageRemoteDataSource {

  suspend fun getImages(
    climbId: String,
    after: String? = null,
    numberPerPage: Int,
  ): ErrorOr<ClimbImagesQuery.MediaPagination>
}
