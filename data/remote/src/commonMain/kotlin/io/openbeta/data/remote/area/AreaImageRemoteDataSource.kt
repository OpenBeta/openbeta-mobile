package io.openbeta.data.remote.area

import io.openbeta.data.remote.AreaImagesQuery
import io.openbeta.util.common.result.Result

interface AreaImageRemoteDataSource {

  suspend fun getImages(
    areaId: String,
    after: String? = null,
    numberPerPage: Int,
  ): Result<AreaImagesQuery.MediaPagination>
}
