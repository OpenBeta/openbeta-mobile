package io.openbeta.data.area

import io.openbeta.data.remote.area.AreaImageRemoteDataSource

internal class DefaultAreaImagePagingSourceFactory(
  private val areaImageRemoteDataSource: AreaImageRemoteDataSource,
) : AreaImagePagingSourceFactory {

  override fun createPagingSource(areaId: String) = AreaImagePagingSource(
    areaId = areaId,
    areaImageRemoteDataSource = areaImageRemoteDataSource,
  )
}
