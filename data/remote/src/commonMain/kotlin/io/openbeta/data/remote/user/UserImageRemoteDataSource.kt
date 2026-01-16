package io.openbeta.data.remote.user

import io.openbeta.data.remote.UserMediaQuery
import io.openbeta.util.common.result.Result

interface UserImageRemoteDataSource {

  suspend fun getImages(
    userId: String,
    after: String? = null,
    numberPerPage: Int,
  ): Result<UserMediaQuery.GetUserMediaPagination>
}
