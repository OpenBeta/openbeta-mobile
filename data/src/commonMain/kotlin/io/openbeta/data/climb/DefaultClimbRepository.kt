package io.openbeta.data.climb

import io.openbeta.data.remote.climb.ClimbRemoteDataSource
import io.openbeta.util.common.result.map
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlin.coroutines.CoroutineContext

internal class DefaultClimbRepository(
  private val remoteDataSource: ClimbRemoteDataSource,
  private val coroutineContext: CoroutineContext,
) : ClimbRepository {

  override fun getClimb(id: String) = remoteDataSource.getClimb(id)
    .map { result -> result.map { it.climbFragment.toDomainModel() } }
    .flowOn(coroutineContext)

  override suspend fun updateClimbDescription(
    id: String,
    description: String,
  ) = remoteDataSource.updateClimbDescription(
    id = id,
    description = description,
  )

  override suspend fun updateClimbLocation(
    id: String,
    location: String,
  ) = remoteDataSource.updateClimbLocation(
    id = id,
    location = location,
  )

  override suspend fun updateClimbProtection(
    id: String,
    protection: String,
  ) = remoteDataSource.updateClimbProtection(
    id = id,
    protection = protection,
  )
}
