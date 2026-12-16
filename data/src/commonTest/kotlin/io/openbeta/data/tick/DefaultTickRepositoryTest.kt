package io.openbeta.data.tick

import androidx.paging.PagingSource
import app.cash.turbine.test
import co.touchlab.kermit.CommonWriter
import co.touchlab.kermit.Logger
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.get
import io.openbeta.data.media.FakeImageUploadService
import io.openbeta.data.media.Image
import io.openbeta.data.testfixtures.local.FakeUserLocalDataSource
import io.openbeta.data.testfixtures.remote.FakeTickRemoteDataSource
import io.openbeta.data.testfixtures.remote.FakeUserImageRemoteDataSource
import io.openbeta.data.testfixtures.remote.FakeUserRemoteDataSource
import io.openbeta.data.testfixtures.remote.tickFragment
import io.openbeta.data.user.DefaultUserRepository
import io.openbeta.data.user.UserImagePagingSourceFactory
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds
import io.openbeta.data.local.user.User as LocalUser

private val newerTick = tickFragment(
  id = "newer",
  name = "Crack",
  dateClimbed = 2_000L,
  userId = "user",
)
private val olderTick = tickFragment(
  id = "older",
  name = "Slab",
  dateClimbed = 1_000L,
  userId = "user",
)
private val undatedTick = tickFragment(
  id = "undated",
  dateClimbed = null,
  userId = "user",
)

class DefaultTickRepositoryTest {

  private val testDispatcher = StandardTestDispatcher()
  private val userLocalDataSource = FakeUserLocalDataSource()
  private val remoteDataSource = FakeTickRemoteDataSource()
  private val userRepository = DefaultUserRepository(
    localDataSource = userLocalDataSource,
    remoteDataSource = FakeUserRemoteDataSource(),
    imageRemoteDataSource = FakeUserImageRemoteDataSource(),
    imageUploadService = FakeImageUploadService(),
    coroutineContext = UnconfinedTestDispatcher(testDispatcher.scheduler),
    userImagePagingSourceFactory = UnusedUserImagePagingSourceFactory,
  )
  private val repository = DefaultTickRepository(
    userRepository = userRepository,
    remoteDataSource = remoteDataSource,
    coroutineContext = testDispatcher,
  )

  @BeforeTest
  fun setUp() {
    Logger.setLogWriters(CommonWriter())
  }

  @Test
  fun addTickSendsMutationForLoggedInUser() = runTest(testDispatcher) {
    signIn()

    assertEquals(Ok(Unit), repository.addTick(tickUpdate()))
    assertEquals(listOf(tickUpdate().toAddTickMutation(userId = "user")), remoteDataSource.addedTicks)
  }

  @Test
  fun updateTickSendsMutationForLoggedInUser() = runTest(testDispatcher) {
    signIn()
    val update = tickUpdate(tickId = "tick")

    assertEquals(Ok(Unit), repository.updateTick(update))
    assertEquals(listOf(update.toUpdateTickMutation(userId = "user")), remoteDataSource.updatedTicks)
  }

  @Test
  fun writeErrorIsReturned() = runTest(testDispatcher) {
    signIn()
    remoteDataSource.writeResult = Err(Error.Network)

    assertEquals(Err(Error.Network), repository.addTick(tickUpdate()))
  }

  @Test
  fun ticksForUserAreNewestFirstWithoutUndatedTicks() = runTest(testDispatcher) {
    remoteDataSource.setTicks("user", listOf(olderTick, undatedTick, newerTick))

    repository.getTicksForUser("user").test {
      assertEquals(listOf("newer", "older"), awaitItem().ids())
    }
  }

  @Test
  fun ticksForClimbAreNewestFirst() = runTest(testDispatcher) {
    remoteDataSource.climbTicks = Ok(listOf(olderTick, newerTick))

    assertEquals(listOf("newer", "older"), repository.getTicksForClimb("climb").ids())
  }

  @Test
  fun scheduledTickIsRemovedFromCacheThenDeletedAfterDelay() = runTest(testDispatcher) {
    signIn()
    remoteDataSource.setTicks("user", listOf(olderTick, newerTick))

    repository.getTicksForUser("user").test {
      assertEquals(listOf("newer", "older"), awaitItem().ids())

      repository.scheduleDeletion(
        tickId = "newer",
        delay = 5.seconds,
      )
      assertEquals(listOf("older"), awaitItem().ids())
    }

    advanceTimeBy(4.seconds)
    runCurrent()
    assertEquals(emptyList(), remoteDataSource.deletedTickIds)

    advanceTimeBy(2.seconds)
    runCurrent()
    assertEquals(listOf("newer"), remoteDataSource.deletedTickIds)
  }

  @Test
  fun cancelledDeletionRestoresTick() = runTest(testDispatcher) {
    signIn()
    remoteDataSource.setTicks("user", listOf(olderTick, newerTick))
    repository.scheduleDeletion(
      tickId = "newer",
      delay = 5.seconds,
    )
    runCurrent()

    repository.cancelDeletion("newer")
    advanceUntilIdle()

    assertEquals(emptyList(), remoteDataSource.deletedTickIds)
    repository.getTicksForUser("user").test {
      assertEquals(listOf("newer", "older"), awaitItem().ids())
    }
  }

  @Test
  fun failedDeletionRestoresTick() = runTest(testDispatcher) {
    signIn()
    remoteDataSource.setTicks("user", listOf(olderTick, newerTick))
    remoteDataSource.deleteResult = Err(Error.Network)

    repository.scheduleDeletion(
      tickId = "newer",
      delay = 5.seconds,
    )
    advanceUntilIdle()

    assertEquals(listOf("newer"), remoteDataSource.deletedTickIds)
    repository.getTicksForUser("user").test {
      assertEquals(listOf("newer", "older"), awaitItem().ids())
    }
  }

  @Test
  fun reschedulingPendingDeletionRestartsDelay() = runTest(testDispatcher) {
    signIn()
    remoteDataSource.setTicks("user", listOf(olderTick, newerTick))
    repository.scheduleDeletion(
      tickId = "newer",
      delay = 5.seconds,
    )
    advanceTimeBy(4.seconds)
    runCurrent()

    repository.scheduleDeletion(
      tickId = "newer",
      delay = 5.seconds,
    )
    advanceTimeBy(4.seconds)
    runCurrent()
    assertEquals(emptyList(), remoteDataSource.deletedTickIds)

    advanceTimeBy(2.seconds)
    runCurrent()
    assertEquals(listOf("newer"), remoteDataSource.deletedTickIds)
  }

  @Test
  fun deletingUncachedTickDoesNothing() = runTest(testDispatcher) {
    signIn()

    repository.scheduleDeletion(
      tickId = "missing",
      delay = 5.seconds,
    )
    advanceUntilIdle()

    assertEquals(emptyList(), remoteDataSource.deletedTickIds)
  }

  private suspend fun signIn() {
    userLocalDataSource.setUser(
      LocalUser(
        id = "user",
        name = "Climber",
        username = "climber",
        bio = "",
        profileImage = null,
      ),
    )
  }

  private fun tickUpdate(tickId: String? = null) = TickUpdate(
    tickId = tickId,
    climbId = "climb",
    climbName = "Crack",
    dateClimbed = 1_000L,
    grade = "5.10a",
    style = TickStyle.Lead,
    attemptType = AttemptType.Redpoint,
    notes = "",
  )

  private fun ErrorOr<List<Tick>>.ids() = get()?.map { it.id }

  private object UnusedUserImagePagingSourceFactory : UserImagePagingSourceFactory {
    override fun createPagingSource(userId: String): PagingSource<String, Image> = error("Not used")
  }
}
