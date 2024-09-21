package io.openbeta.data.area

import io.openbeta.data.local.area.AreaLocalDataSource
import io.openbeta.data.remote.area.AreaRemoteDataSource
import io.openbeta.util.common.result.flatMap
import io.openbeta.util.common.result.map
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultAreaRepository(
  private val localDataSource: AreaLocalDataSource,
  private val remoteDataSource: AreaRemoteDataSource,
  private val coroutineContext: CoroutineContext,
) : AreaRepository {

  override suspend fun getArea(id: String) = withContext(coroutineContext) {
    remoteDataSource.getArea(id)
      .map { it.toDomainModel() }
  }

  override suspend fun downloadArea(id: String) = withContext(coroutineContext) {
    remoteDataSource.getArea(id)
      .flatMap { localDataSource.putArea(it.toLocalModel()) }
  }
}
