package io.openbeta.data.local.climb

import androidx.sqlite.SQLiteException
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result

internal class ClimbRoomDataSource(
  private val climbDao: ClimbDao,
) : ClimbLocalDataSource {

  override suspend fun getClimb(id: String) = try {
    requireNotNull(climbDao.getClimbById(id)) {
      "No area found for id $id"
    }.let { Result.success(it) }
  } catch (e: IllegalArgumentException) {
    log.e(e) { "Error reading climb with id $id" }

    Result.failure(Error.DbError.DataNotFound)
  } catch (e: SQLiteException) {
    log.e(e) { "Error reading climb with id $id" }

    Result.failure(Error.DbError.ReadError)
  }

  override suspend fun putClimb(climb: Climb) = try {
    climbDao.putClimb(climb)

    Result.success(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error writing climb with id ${climb.id} to database" }

    Result.failure(Error.DbError.WriteError)
  }

  override suspend fun putClimbs(climbs: List<Climb>) = try {
    climbDao.putClimbs(climbs)

    Result.success(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error writing climbs with ids ${climbs.map { it.id }} to database" }

    Result.failure(Error.DbError.WriteError)
  }

  override suspend fun putPitches(pitches: List<Pitch>) = try {
    climbDao.putPitches(pitches)

    Result.success(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error writing pitches from climb with id $ to database" }

    Result.failure(Error.DbError.WriteError)
  }
}
