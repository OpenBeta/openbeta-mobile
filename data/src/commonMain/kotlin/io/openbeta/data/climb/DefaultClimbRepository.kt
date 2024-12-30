package io.openbeta.data.climb

import io.openbeta.data.remote.climb.ClimbRemoteDataSource
import io.openbeta.util.common.result.map
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultClimbRepository(
  private val remoteDataSource: ClimbRemoteDataSource,
  private val coroutineContext: CoroutineContext,
) : ClimbRepository {

  override suspend fun getClimb(id: String) = withContext(coroutineContext) {
    remoteDataSource.getClimb(id)
      .map { it.climbFragment.toDomainModel() }
  }
}
