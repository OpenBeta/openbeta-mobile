package io.openbeta.data.climb

import com.apollographql.apollo.api.Optional
import com.github.michaelbull.result.map
import com.github.michaelbull.result.onOk
import io.openbeta.data.remote.UpdateClimbDetailsMutation
import io.openbeta.data.remote.UpdateClimbPitchesMutation
import io.openbeta.data.remote.area.AreaRemoteDataSource
import io.openbeta.data.remote.climb.ClimbRemoteDataSource
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultClimbRepository(
  private val remoteDataSource: ClimbRemoteDataSource,
  private val areaRemoteDataSource: AreaRemoteDataSource,
  private val coroutineContext: CoroutineContext,
) : ClimbRepository {

  override fun getClimb(id: String) = remoteDataSource.getClimb(id)
    .map { result -> result.map { it.climbFragment.toDomainModel() } }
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

  override suspend fun addClimb(
    areaId: String,
    climb: NewClimb,
  ) = withContext(coroutineContext) {
    remoteDataSource.addClimb(
      areaId = areaId,
      climb = climb.toInput(climbId = newId()),
    ).onOk {
      // TODO: Drop this refresh once the addClimb mutation returns the created climb instead of just its id.
      areaRemoteDataSource.refreshArea(areaId)
    }
  }
}
