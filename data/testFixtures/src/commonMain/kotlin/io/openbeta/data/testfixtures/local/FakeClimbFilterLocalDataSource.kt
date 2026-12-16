package io.openbeta.data.testfixtures.local

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.local.climbfilter.ClimbFilter
import io.openbeta.data.local.climbfilter.ClimbFilterLocalDataSource
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * In-memory [ClimbFilterLocalDataSource] that has no saved filter until one is set.
 */
class FakeClimbFilterLocalDataSource : ClimbFilterLocalDataSource {

  private val savedClimbFilter = MutableStateFlow<ClimbFilter?>(null)

  /**
   * Error emitted by every read while set.
   */
  var readError: Error? = null

  /**
   * Error returned by every write while set.
   */
  var writeError: Error? = null

  override val climbFilter: Flow<ErrorOr<ClimbFilter?>> = savedClimbFilter.map { climbFilter ->
    readError?.let { Err(it) } ?: Ok(climbFilter)
  }

  override suspend fun setClimbFilter(climbFilter: ClimbFilter): ErrorOr<Unit> {
    writeError?.let { return Err(it) }
    savedClimbFilter.value = climbFilter
    return Ok(Unit)
  }

  override suspend fun deleteClimbFilter(): ErrorOr<Unit> {
    writeError?.let { return Err(it) }
    savedClimbFilter.value = null
    return Ok(Unit)
  }
}
