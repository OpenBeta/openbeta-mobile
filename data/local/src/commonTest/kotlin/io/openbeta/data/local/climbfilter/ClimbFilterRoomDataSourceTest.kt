package io.openbeta.data.local.climbfilter

import androidx.sqlite.SQLiteException
import app.cash.turbine.test
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ClimbFilterRoomDataSourceTest {

  private val dao = FakeClimbFilterDao()
  private val dataSource = ClimbFilterRoomDataSource(dao)
  private val climbFilter = ClimbFilter(
    minRopeGrade = "FIVE_NINE",
    maxRopeGrade = "FIVE_TWELVE_A",
    minBoulderGrade = "V_TWO",
    maxBoulderGrade = "V_EIGHT",
    type = "SPORT",
    pitches = "ONE",
  )

  @Test
  fun climbFilterFollowsSetsAndDeletes() = runTest {
    dataSource.climbFilter.test {
      assertEquals(Ok(null), awaitItem())

      assertEquals(Ok(Unit), dataSource.setClimbFilter(climbFilter))
      assertEquals(Ok(climbFilter), awaitItem())

      assertEquals(Ok(Unit), dataSource.deleteClimbFilter())
      assertEquals(Ok(null), awaitItem())
    }
  }

  @Test
  fun readFailureEmitsReadErrorAndCompletes() = runTest {
    dao.error = SQLiteException("closed")

    dataSource.climbFilter.test {
      assertEquals(Err(Error.DbError.ReadError), awaitItem())
      awaitComplete()
    }
  }

  @Test
  fun writeFailuresReturnWriteError() = runTest {
    dao.error = SQLiteException("full")

    assertEquals(Err(Error.DbError.WriteError), dataSource.setClimbFilter(climbFilter))
    assertEquals(Err(Error.DbError.WriteError), dataSource.deleteClimbFilter())
  }
}
