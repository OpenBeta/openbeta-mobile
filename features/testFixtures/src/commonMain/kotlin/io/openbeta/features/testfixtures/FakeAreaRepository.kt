package io.openbeta.features.testfixtures

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.area.Area
import io.openbeta.data.area.AreaRepository
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlin.time.Duration

/**
 * In-memory [AreaRepository] that starts with [initialAreas].
 */
class FakeAreaRepository(
  initialAreas: List<Area> = emptyList(),
) : AreaRepository {

  private val areas = MutableStateFlow(initialAreas.associateBy { it.id })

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

  override fun getArea(id: String): Flow<ErrorOr<Area>> = areas.map { areas ->
    val area = areas[id]
    when {
      readError != null -> Err(checkNotNull(readError))
      area != null -> Ok(area)
      else -> Err(Error.DbError.DataNotFound)
    }
  }

  override suspend fun updateAreaDescription(
    id: String,
    description: String,
  ): ErrorOr<Unit> = update(id) { it.copy(description = description) }

  override suspend fun updateAreaLocation(
    id: String,
    location: String,
  ): ErrorOr<Unit> = update(id) { it.copy(areaLocation = location) }

  private suspend fun update(
    id: String,
    transform: (Area) -> Area,
  ): ErrorOr<Unit> {
    delay(writeDelay)
    writeError?.let { return Err(it) }
    areas.value += id to transform(areas.value.getValue(id))
    return Ok(Unit)
  }
}
