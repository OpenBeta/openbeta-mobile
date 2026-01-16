package io.openbeta.data.user

import io.openbeta.data.remote.user.UserImageRemoteDataSource

internal class DefaultUserImagePagingSourceFactory(
  private val userImageRemoteDataSource: UserImageRemoteDataSource,
) : UserImagePagingSourceFactory {

  override fun createPagingSource(userId: String) = UserImagePagingSource(
    userId = userId,
    userImageRemoteDataSource = userImageRemoteDataSource,
  )
}
