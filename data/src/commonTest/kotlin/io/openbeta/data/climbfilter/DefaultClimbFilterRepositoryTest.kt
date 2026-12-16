package io.openbeta.data.climbfilter

import app.cash.turbine.test
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.grade.VScaleGrade
import io.openbeta.data.grade.YdsGrade
import io.openbeta.data.testfixtures.local.FakeClimbFilterLocalDataSource
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultClimbFilterRepositoryTest {

  private val dataSource = FakeClimbFilterLocalDataSource()
  private val testDispatcher = UnconfinedTestDispatcher()
  private val repository = DefaultClimbFilterRepository(
    localDataSource = dataSource,
    coroutineContext = testDispatcher,
  )

  @Test
  fun climbFilterFollowsSavedFilter() = runTest(testDispatcher) {
    val climbFilter = ClimbFilter(
      minRopeGrade = YdsGrade.FIVE_TEN_A,
      maxBoulderGrade = VScaleGrade.V_FIVE,
      type = ClimbFilter.Type.TRAD,
      pitches = ClimbFilter.Pitch.TWO,
    )

    repository.climbFilter.test {
      val default = awaitItem()
      assertEquals(ClimbFilter(id = default.id), default)

      assertEquals(Ok(Unit), repository.saveClimbFilter(climbFilter))
      assertEquals(climbFilter, awaitItem().copy(id = climbFilter.id))
    }
  }

  @Test
  fun deleteClimbFilterRemovesSavedFilter() = runTest(testDispatcher) {
    val climbFilter = ClimbFilter(type = ClimbFilter.Type.SPORT)

    dataSource.climbFilter.test {
      assertEquals(Ok(null), awaitItem())

      repository.saveClimbFilter(climbFilter)
      assertEquals(Ok(climbFilter.toLocalClimbFilter()), awaitItem())

      assertEquals(Ok(Unit), repository.deleteClimbFilter())
      assertEquals(Ok(null), awaitItem())
    }
  }

  @Test
  fun climbFilterResetsToDefaultWhenDeleted() = runTest(testDispatcher) {
    repository.climbFilter.test {
      awaitItem()
      repository.saveClimbFilter(ClimbFilter(type = ClimbFilter.Type.SPORT))
      awaitItem()

      repository.deleteClimbFilter()

      val reset = awaitItem()
      assertEquals(ClimbFilter(id = reset.id), reset)
    }
  }

  @Test
  fun writeErrorIsReturned() = runTest(testDispatcher) {
    dataSource.writeError = Error.DbError.WriteError

    assertEquals(Err(Error.DbError.WriteError), repository.saveClimbFilter(ClimbFilter()))
  }
}
