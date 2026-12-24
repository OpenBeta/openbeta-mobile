package io.openbeta.features.testfixtures

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.climb.Climb
import io.openbeta.data.climb.ClimbRepository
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

  override fun getClimb(id: String): Flow<ErrorOr<Climb>> = climbs.map { climbs ->
    val climb = climbs[id]
    when {
      readError != null -> Err(checkNotNull(readError))
      climb != null -> Ok(climb)
      else -> Err(Error.DbError.DataNotFound)
    }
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

  private suspend fun updateDescription(
    id: String,
    transform: (Climb.Description) -> Climb.Description,
  ): ErrorOr<Unit> {
    delay(writeDelay)
    writeError?.let { return Err(it) }
    val climb = climbs.value.getValue(id)
    climbs.value += id to climb.copy(description = transform(climb.description))
    return Ok(Unit)
  }
}
