package io.openbeta.data.climb

import com.apollographql.apollo.api.Optional
import com.github.michaelbull.result.map
import io.openbeta.data.remote.UpdateClimbDetailsMutation
import io.openbeta.data.remote.UpdateClimbPitchesMutation
import io.openbeta.data.remote.climb.ClimbRemoteDataSource
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlin.coroutines.CoroutineContext

internal class DefaultClimbRepository(
  private val remoteDataSource: ClimbRemoteDataSource,
  private val coroutineContext: CoroutineContext,
) : ClimbRepository {

  override fun getClimb(id: String) = remoteDataSource.getClimb(id)
    .map { result -> result.map { it.climbFragment.toDomainModel(userRating = it.myRating) } }
    .flowOn(coroutineContext)

  override suspend fun updateClimbDetails(
    id: String,
    name: String,
    types: List<Type>,
    grade: String?,
    length: Int?,
    boltCount: Int?,
  ) = remoteDataSource.updateClimbDetails(
    UpdateClimbDetailsMutation(
      id = id,
      name = name,
      disciplines = types.toInput(),
      grade = Optional.presentIfNotNull(grade),
      length = Optional.presentIfNotNull(length),
      boltsCount = Optional.presentIfNotNull(boltCount),
    ),
  )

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

  override suspend fun updateClimbPitches(
    climbId: String,
    pitches: List<Pitch>,
  ) = remoteDataSource.updateClimbPitches(
    UpdateClimbPitchesMutation(
      id = climbId,
      pitches = pitches.map { it.toPitchInput() },
    ),
  )

  override suspend fun rateClimb(
    id: String,
    rating: Int,
  ) = remoteDataSource.rateClimb(
    id = id,
    rating = rating,
  )

  override suspend fun removeClimbRating(id: String) = remoteDataSource.removeClimbRating(id)
}
