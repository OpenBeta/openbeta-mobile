package io.openbeta.data.climb

import io.openbeta.data.remote.climb.ClimbImageRemoteDataSource

internal class DefaultClimbImagePagingSourceFactory(
  private val climbImageRemoteDataSource: ClimbImageRemoteDataSource,
) : ClimbImagePagingSourceFactory {

  override fun createPagingSource(climbId: String) = ClimbImagePagingSource(
    climbId = climbId,
    climbImageRemoteDataSource = climbImageRemoteDataSource,
  )
}
