package io.openbeta.features.testfixtures

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.climb.Climb
import io.openbeta.data.climb.ClimbRepository
import io.openbeta.data.climb.NewClimb
import io.openbeta.data.climb.Pitch
import io.openbeta.data.climb.Type
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlin.time.Duration

/**
 * In-memory [ClimbRepository] that starts with [initialClimbs].
 */
class FakeClimbRepository(
  initialClimbs: List<Climb> = emptyList(),
) : ClimbRepository {

  private val climbs = MutableStateFlow(initialClimbs.associateBy { it.id })

  /**
   * Error emitted by every read while set.
   */
  var readError: Error? = null

  /**
   * Error returned by every write while set.
   */
  var writeError: Error? = null

  /**
   * How long every write takes.
   */
  var writeDelay: Duration = Duration.ZERO

  /**
   * Added climbs as pairs of area id and climb.
   */
  val addedClimbs = mutableListOf<Pair<String, NewClimb>>()

  override fun getClimb(id: String): Flow<ErrorOr<Climb>> = climbs.map { climbs ->
    val climb = climbs[id]
    when {
      readError != null -> Err(checkNotNull(readError))
      climb != null -> Ok(climb)
      else -> Err(Error.DbError.DataNotFound)
    }
  }

  override suspend fun updateClimbDetails(
    id: String,
    name: String,
    types: List<Type>,
    grade: String?,
    length: Int?,
    boltCount: Int?,
  ): ErrorOr<Unit> = updateClimb(id) { savedClimb ->
    savedClimb.copy(
      name = name,
      types = types,
      grade = grade ?: savedClimb.grade,
      length = length ?: savedClimb.length,
      boltCount = boltCount ?: savedClimb.boltCount,
    )
  }

  override suspend fun updateClimbDescription(
    id: String,
    description: String,
  ): ErrorOr<Unit> = updateDescription(id) { it.copy(general = description) }

  override suspend fun updateClimbLocation(
    id: String,
    location: String,
  ): ErrorOr<Unit> = updateDescription(id) { it.copy(location = location) }

  override suspend fun updateClimbProtection(
    id: String,
    protection: String,
  ): ErrorOr<Unit> = updateDescription(id) { it.copy(protection = protection) }

  override suspend fun updateClimbPitches(
    climbId: String,
    pitches: List<Pitch>,
  ): ErrorOr<Unit> = updateClimb(climbId) { savedClimb ->
    savedClimb.copy(
      pitches = pitches.mapIndexed { index, pitch ->
        pitch.copy(id = pitch.id ?: "new-pitch-$index")
      },
    )
  }

  override suspend fun addClimb(
    areaId: String,
    climb: NewClimb,
  ): ErrorOr<String> {
    delay(writeDelay)
    writeError?.let { return Err(it) }
    addedClimbs += areaId to climb
    return Ok("new-climb-${addedClimbs.size}")
  }

  private suspend fun updateDescription(
    id: String,
    transform: (Climb.Description) -> Climb.Description,
  ) = updateClimb(id) { it.copy(description = transform(it.description)) }

  private suspend fun updateClimb(
    id: String,
    transform: (Climb) -> Climb,
  ): ErrorOr<Unit> {
    delay(writeDelay)
    writeError?.let { return Err(it) }
    climbs.value += id to transform(climbs.value.getValue(id))
    return Ok(Unit)
  }
}
