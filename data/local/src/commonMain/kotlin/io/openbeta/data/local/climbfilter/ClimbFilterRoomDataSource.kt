package io.openbeta.data.local.climbfilter

import androidx.sqlite.SQLiteException
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

internal class ClimbFilterRoomDataSource(
  private val climbFilterDao: ClimbFilterDao,
) : ClimbFilterLocalDataSource {

  override val climbFilter = climbFilterDao.getClimbFilter()
    .map { Ok(it) as ErrorOr<ClimbFilter?> }
    .catch { e ->
      log.e(e) { "Error reading climb filter" }

      emit(Err(Error.DbError.ReadError))
    }

  override suspend fun setClimbFilter(climbFilter: ClimbFilter) = try {
    climbFilterDao.putClimbFilter(climbFilter)
    Ok(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error writing climb filter" }

    Err(Error.DbError.WriteError)
  }

  override suspend fun deleteClimbFilter() = try {
    climbFilterDao.deleteClimbFilter()
    Ok(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error deleting climb filter" }

    Err(Error.DbError.WriteError)
  }
}
