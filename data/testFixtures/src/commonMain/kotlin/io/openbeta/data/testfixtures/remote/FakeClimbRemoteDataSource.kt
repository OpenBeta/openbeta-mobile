package io.openbeta.data.testfixtures.remote

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.remote.ClimbQuery
import io.openbeta.data.remote.climb.ClimbRemoteDataSource
import io.openbeta.data.remote.type.SingleClimbChangeInput
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * In-memory [ClimbRemoteDataSource] where climbs that were not added are not found.
 */
class FakeClimbRemoteDataSource : ClimbRemoteDataSource {

  private val climbs = MutableStateFlow(emptyMap<String, ErrorOr<ClimbQuery.Climb>>())

  /**
   * Description updates as pairs of climb id and new description.
   */
  val descriptionUpdates = mutableListOf<Pair<String, String>>()

  /**
   * Location updates as pairs of climb id and new location.
   */
  val locationUpdates = mutableListOf<Pair<String, String>>()

  /**
   * Protection updates as pairs of climb id and new protection.
   */
  val protectionUpdates = mutableListOf<Pair<String, String>>()

  /**
   * Result returned by every update.
   */
  var updateResult: ErrorOr<Unit> = Ok(Unit)

  /**
   * Added climbs as pairs of area id and climb input.
   */
  val addedClimbs = mutableListOf<Pair<String, SingleClimbChangeInput>>()

  /**
   * Result returned by every add. Defaults to the id of the added climb.
   */
  var addResult: ErrorOr<String>? = null

  /**
   * Sets the [result] returned for the climb with the given [id].
   */
  fun setClimb(
    id: String,
    result: ErrorOr<ClimbQuery.Climb>,
  ) {
    climbs.value += id to result
  }

  override fun getClimb(id: String): Flow<ErrorOr<ClimbQuery.Climb>> = climbs.map { climbs ->
    climbs[id] ?: Err(Error.HttpError.NotFoundError)
  }

  override suspend fun updateClimbDescription(
    id: String,
    description: String,
  ): ErrorOr<Unit> {
    descriptionUpdates += id to description
    return updateResult
  }

  override suspend fun updateClimbLocation(
    id: String,
    location: String,
  ): ErrorOr<Unit> {
    locationUpdates += id to location
    return updateResult
  }

  override suspend fun updateClimbProtection(
    id: String,
    protection: String,
  ): ErrorOr<Unit> {
    protectionUpdates += id to protection
    return updateResult
  }

  override suspend fun addClimb(
    areaId: String,
    climb: SingleClimbChangeInput,
  ): ErrorOr<String> {
    addedClimbs += areaId to climb
    return addResult ?: Ok(climb.id.getOrNull() ?: "added-climb")
  }
}
