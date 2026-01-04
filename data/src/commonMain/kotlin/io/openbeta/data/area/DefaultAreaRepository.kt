package io.openbeta.data.area

import io.openbeta.data.remote.area.AreaRemoteDataSource
import io.openbeta.util.common.result.map
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultAreaRepository(
  private val remoteDataSource: AreaRemoteDataSource,
  private val coroutineContext: CoroutineContext,
) : AreaRepository {

  override fun getArea(id: String) = remoteDataSource.getArea(id)
    .map { result -> result.map { it.toDomainModel() } }
    .flowOn(coroutineContext)

  override suspend fun downloadArea(ancestors: List<String>) = withContext(coroutineContext) {
    remoteDataSource.downloadArea(ancestors)
  }

  override suspend fun updateAreaDescription(
    id: String,
    description: String,
  ) = withContext(coroutineContext) {
    remoteDataSource.updateAreaDescription(
      id = id,
      description = description,
    )
  }

  override suspend fun updateAreaLocation(
    id: String,
    location: String,
  ) = withContext(coroutineContext) {
    remoteDataSource.updateAreaLocation(
      id = id,
      location = location,
    )
  }
}
