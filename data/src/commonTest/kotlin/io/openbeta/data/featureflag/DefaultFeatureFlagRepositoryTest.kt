package io.openbeta.data.featureflag

import app.cash.turbine.test
import co.touchlab.kermit.CommonWriter
import co.touchlab.kermit.Logger
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.testfixtures.local.FakeFeatureFlagDataSource
import io.openbeta.featureflags.FeatureFlag
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okio.IOException
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

private val allFlagsDisabled = FeatureFlag.entries.associateWith { false }

class DefaultFeatureFlagRepositoryTest {

  private val dataSource = FakeFeatureFlagDataSource()
  private val testDispatcher = UnconfinedTestDispatcher()
  private val repository = DefaultFeatureFlagRepository(
    dataSource = dataSource,
    coroutineContext = testDispatcher,
  )

  @BeforeTest
  fun setUp() {
    Logger.setLogWriters(CommonWriter())
  }

  @Test
  fun featureFlagsFollowSavedValues() = runTest(testDispatcher) {
    repository.featureFlags.test {
      assertEquals(allFlagsDisabled, awaitItem())

      assertEquals(Ok(Unit), repository.enable(FeatureFlag.AreaDownload))
      assertEquals(allFlagsDisabled + (FeatureFlag.AreaDownload to true), awaitItem())

      assertEquals(Ok(Unit), repository.disable(FeatureFlag.AreaDownload))
      assertEquals(allFlagsDisabled, awaitItem())
    }
  }

  @Test
  fun isFlagEnabledFollowsSavedValues() = runTest(testDispatcher) {
    assertEquals(false, repository.isFlagEnabled(FeatureFlag.AreaDownload))

    repository.enable(FeatureFlag.AreaDownload)
    assertEquals(true, repository.isFlagEnabled(FeatureFlag.AreaDownload))

    repository.disable(FeatureFlag.AreaDownload)
    assertEquals(false, repository.isFlagEnabled(FeatureFlag.AreaDownload))
  }

  @Test
  fun featureFlagsUnlockedFollowsUnlock() = runTest(testDispatcher) {
    repository.featureFlagsUnlocked.test {
      assertEquals(false, awaitItem())

      assertEquals(Ok(Unit), repository.unlockFeatureFlags())
      assertEquals(true, awaitItem())
    }
  }

  @Test
  fun unlockFeatureFlagsWriteErrorReturnsWriteError() = runTest(testDispatcher) {
    repository.featureFlagsUnlocked.test {
      assertEquals(false, awaitItem())

      dataSource.writeError = IOException("disk full")
      assertEquals(Err(Error.DbError.WriteError), repository.unlockFeatureFlags())
      expectNoEvents()
    }
  }

  @Test
  fun unknownSavedFeatureFlagsAreIgnored() = runTest(testDispatcher) {
    repository.featureFlags.test {
      assertEquals(allFlagsDisabled, awaitItem())

      dataSource.enable("RemovedFeature")
      expectNoEvents()
    }
  }

  @Test
  fun enableWriteErrorReturnsWriteError() = runTest(testDispatcher) {
    repository.featureFlags.test {
      assertEquals(allFlagsDisabled, awaitItem())

      dataSource.writeError = IOException("disk full")
      assertEquals(Err(Error.DbError.WriteError), repository.enable(FeatureFlag.AreaDownload))
      expectNoEvents()
    }
  }

  @Test
  fun disableWriteErrorReturnsWriteError() = runTest(testDispatcher) {
    repository.featureFlags.test {
      assertEquals(allFlagsDisabled, awaitItem())

      dataSource.writeError = IOException("disk full")
      assertEquals(Err(Error.DbError.WriteError), repository.disable(FeatureFlag.AreaDownload))
      expectNoEvents()
    }
  }
}
