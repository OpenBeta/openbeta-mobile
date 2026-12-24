package io.openbeta.features.testfixtures

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.climbfilter.ClimbFilter
import io.openbeta.data.climbfilter.ClimbFilterRepository
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * In-memory [ClimbFilterRepository].
 */
class FakeClimbFilterRepository : ClimbFilterRepository {

  /**
   * Error returned by every write while set.
   */
  var writeError: Error? = null

  override val climbFilter = MutableStateFlow(ClimbFilter())

  override suspend fun saveClimbFilter(climbFilter: ClimbFilter): ErrorOr<Unit> {
    writeError?.let { return Err(it) }
    this.climbFilter.value = climbFilter
    return Ok(Unit)
  }

  override suspend fun deleteClimbFilter(): ErrorOr<Unit> = saveClimbFilter(ClimbFilter())
}
