package io.openbeta.data.map

import app.cash.turbine.test
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.testfixtures.local.FakeMapSettingsDataSource
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okio.IOException
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultMapSettingsRepositoryTest {

  private val dataSource = FakeMapSettingsDataSource()
  private val testDispatcher = UnconfinedTestDispatcher()
  private val repository = DefaultMapSettingsRepository(
    dataSource = dataSource,
    coroutineContext = testDispatcher,
  )

  @Test
  fun satelliteEnabledFollowsSetting() = runTest(testDispatcher) {
    repository.satelliteEnabled.test {
      assertEquals(false, awaitItem())

      assertEquals(Ok(Unit), repository.setSatelliteEnabled(true))
      assertEquals(true, awaitItem())

      repository.setSatelliteEnabled(false)
      assertEquals(false, awaitItem())
    }
  }

  @Test
  fun setSatelliteEnabledWriteErrorReturnsWriteError() = runTest(testDispatcher) {
    repository.satelliteEnabled.test {
      assertEquals(false, awaitItem())

      dataSource.writeError = IOException("disk full")
      assertEquals(Err(Error.DbError.WriteError), repository.setSatelliteEnabled(true))
      expectNoEvents()
    }
  }

  @Test
  fun areaOutlineIsEnabledUntilDisabled() = runTest(testDispatcher) {
    repository.areaOutlineEnabled.test {
      assertEquals(true, awaitItem())

      assertEquals(Ok(Unit), repository.setAreaOutlineEnabled(false))
      assertEquals(false, awaitItem())
    }
  }

  @Test
  fun setAreaOutlineEnabledWriteErrorReturnsWriteError() = runTest(testDispatcher) {
    repository.areaOutlineEnabled.test {
      assertEquals(true, awaitItem())

      dataSource.writeError = IOException("disk full")
      assertEquals(Err(Error.DbError.WriteError), repository.setAreaOutlineEnabled(false))
      expectNoEvents()
    }
  }
}
