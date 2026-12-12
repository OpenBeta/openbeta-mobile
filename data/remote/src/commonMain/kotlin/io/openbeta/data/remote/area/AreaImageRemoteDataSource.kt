package io.openbeta.data.remote.area

import io.openbeta.data.remote.AreaImagesQuery
import io.openbeta.util.common.result.ErrorOr

interface AreaImageRemoteDataSource {

  suspend fun getImages(
    areaId: String,
    after: String? = null,
    numberPerPage: Int,
  ): ErrorOr<AreaImagesQuery.MediaPagination>
}
