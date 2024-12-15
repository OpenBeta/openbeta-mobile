package io.openbeta.data.local.climbfilter

import androidx.sqlite.SQLiteException
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

internal class ClimbFilterRoomDataSource(
  private val climbFilterDao: ClimbFilterDao,
) : ClimbFilterLocalDataSource {

  override val climbFilter = climbFilterDao.getClimbFilter()
    .map { (Result.success(it)) as Result<ClimbFilter?> }
    .catch { e ->
      log.e(e) { "Error reading climb filter" }

      emit(Result.failure(Error.DbError.ReadError))
    }

  override suspend fun setClimbFilter(climbFilter: ClimbFilter) = try {
    climbFilterDao.putClimbFilter(climbFilter)
    Result.success(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error writing climb filter" }

    Result.failure(Error.DbError.WriteError)
  }

  override suspend fun deleteClimbFilter() = try {
    climbFilterDao.deleteClimbFilter()
    Result.success(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error deleting climb filter" }

    Result.failure(Error.DbError.WriteError)
  }
}
