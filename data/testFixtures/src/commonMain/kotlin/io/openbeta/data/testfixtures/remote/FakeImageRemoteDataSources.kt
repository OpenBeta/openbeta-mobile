package io.openbeta.data.testfixtures.remote

import com.github.michaelbull.result.Ok
import io.openbeta.data.remote.AreaImagesQuery
import io.openbeta.data.remote.ClimbImagesQuery
import io.openbeta.data.remote.UserMediaQuery
import io.openbeta.data.remote.area.AreaImageRemoteDataSource
import io.openbeta.data.remote.climb.ClimbImageRemoteDataSource
import io.openbeta.data.remote.user.UserImageRemoteDataSource
import io.openbeta.util.common.result.ErrorOr

/**
 * In-memory [AreaImageRemoteDataSource] that returns an empty page for cursors without a page.
 */
class FakeAreaImageRemoteDataSource : AreaImageRemoteDataSource {

  /**
   * Pages of images keyed by the cursor they come after, where null is the first page.
   */
  val pages = mutableMapOf<String?, ErrorOr<AreaImagesQuery.MediaPagination>>()

  override suspend fun getImages(
    areaId: String,
    after: String?,
    numberPerPage: Int,
  ) = pages[after] ?: Ok(areaImagesPage(emptyList()))
}

/**
 * In-memory [ClimbImageRemoteDataSource] that returns an empty page for cursors without a page.
 */
class FakeClimbImageRemoteDataSource : ClimbImageRemoteDataSource {

  /**
   * Pages of images keyed by the cursor they come after, where null is the first page.
   */
  val pages = mutableMapOf<String?, ErrorOr<ClimbImagesQuery.MediaPagination>>()

  override suspend fun getImages(
    climbId: String,
    after: String?,
    numberPerPage: Int,
  ) = pages[after] ?: Ok(climbImagesPage(emptyList()))
}

/**
 * In-memory [UserImageRemoteDataSource] that returns an empty page for cursors without a page.
 */
class FakeUserImageRemoteDataSource : UserImageRemoteDataSource {

  /**
   * Pages of images keyed by the cursor they come after, where null is the first page.
   */
  val pages = mutableMapOf<String?, ErrorOr<UserMediaQuery.GetUserMediaPagination>>()

  override suspend fun getImages(
    userId: String,
    after: String?,
    numberPerPage: Int,
  ) = pages[after] ?: Ok(userImagesPage(emptyList()))
}
