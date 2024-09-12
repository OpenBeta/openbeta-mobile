package io.openbeta.data.local.area

import androidx.sqlite.SQLiteException
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result

internal class AreaRoomDataSource(
  private val areaDao: AreaDao,
) : AreaLocalDataSource {

  override suspend fun getArea(id: String) = try {
    requireNotNull(areaDao.getAreaById(id)) {
      "No area found for id $id"
    }.let { Result.success(it) }
  } catch (e: IllegalArgumentException) {
    log.e(e) { "Error reading area with id $id" }

    Result.failure(Error.DbError.DataNotFound)
  } catch (e: SQLiteException) {
    log.e(e) { "Error reading area with id $id" }

    Result.failure(Error.DbError.ReadError)
  }

  override suspend fun putArea(area: Area) = try {
    areaDao.insertOneArea(area)

    Result.success(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error writing area with id ${area.id} to database" }

    Result.failure(Error.DbError.WriteError)
  }
}
