package io.openbeta.data.tick

import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.testing.asSnapshot
import app.cash.turbine.test
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.get
import io.openbeta.data.media.Image
import io.openbeta.data.media.ImagePageKey
import io.openbeta.data.testfixtures.local.FakeUserLocalDataSource
import io.openbeta.data.testfixtures.remote.FakeTickRemoteDataSource
import io.openbeta.data.testfixtures.remote.FakeUserRemoteDataSource
import io.openbeta.data.testfixtures.remote.tickFragment
import io.openbeta.data.user.DefaultUserRepository
import io.openbeta.data.user.UserImagePagingSourceFactory
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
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
    coroutineContext = UnconfinedTestDispatcher(testDispatcher.scheduler),
    userImagePagingSourceFactory = UnusedUserImagePagingSourceFactory,
  )
  private val repository = DefaultTickRepository(
    userRepository = userRepository,
    remoteDataSource = remoteDataSource,
    coroutineContext = testDispatcher,
  )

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
  fun ticksForUserLeaveOutUndatedTicks() = runTest(testDispatcher) {
    remoteDataSource.setTicks("user", listOf(newerTick, undatedTick, olderTick))

    repository.getTicksForUser(
      userId = "user",
      scope = backgroundScope,
    ).test {
      assertEquals(listOf("newer", "older"), awaitItem().ids())
    }
  }

  @Test
  fun addedTickReloadsTicksForUser() = runTest(testDispatcher) {
    signIn()
    remoteDataSource.setTicks("user", listOf(olderTick))

    repository.getTicksForUser(
      userId = "user",
      scope = backgroundScope,
    ).test {
      assertEquals(listOf("older"), awaitItem().ids())

      remoteDataSource.setTicks("user", listOf(newerTick, olderTick))
      repository.addTick(tickUpdate())
      assertEquals(listOf("newer", "older"), awaitItem().ids())
    }
  }

  @Test
  fun updatedTickReloadsTicksForUser() = runTest(testDispatcher) {
    signIn()
    remoteDataSource.setTicks("user", listOf(olderTick))

    repository.getTicksForUser(
      userId = "user",
      scope = backgroundScope,
    ).test {
      assertEquals(listOf("Slab"), awaitItem().names())

      remoteDataSource.setTicks("user", listOf(olderTick.copy(name = "Arete")))
      repository.updateTick(tickUpdate(tickId = "older"))
      assertEquals(listOf("Arete"), awaitItem().names())
    }
  }

  @Test
  fun tickStatsReloadWhenTickIsAdded() = runTest(testDispatcher) {
    signIn()
    remoteDataSource.setTicks("user", listOf(olderTick))

    repository.getTickStatsForUser("user").test {
      assertEquals(1, awaitItem().get()?.totalTicks)

      remoteDataSource.setTicks("user", listOf(newerTick, olderTick))
      repository.addTick(tickUpdate())
      assertEquals(2, awaitItem().get()?.totalTicks)
    }
  }

  @Test
  fun tickStatsLeaveOutTicksScheduledForDeletion() = runTest(testDispatcher) {
    remoteDataSource.setTicks("user", listOf(newerTick, olderTick))

    repository.getTickStatsForUser("user").test {
      assertEquals(2, awaitItem().get()?.totalTicks)

      repository.scheduleDeletion(
        tickId = "newer",
        delay = 5.seconds,
      )
      assertEquals(1, awaitItem().get()?.totalTicks)

      repository.cancelDeletion("newer")
      assertEquals(2, awaitItem().get()?.totalTicks)
    }
  }

  @Test
  fun tickStatsErrorIsReturned() = runTest(testDispatcher) {
    remoteDataSource.userTicksError = Error.Network

    repository.getTickStatsForUser("user").test {
      assertEquals(Err(Error.Network), awaitItem())
    }
  }

  @Test
  fun ticksForClimbAreNewestFirst() = runTest(testDispatcher) {
    remoteDataSource.climbTicks = Ok(listOf(olderTick, newerTick))

    assertEquals(listOf("newer", "older"), repository.getTicksForClimb("climb").ids())
  }

  @Test
  fun scheduledTickIsHiddenThenDeletedAfterDelay() = runTest(testDispatcher) {
    remoteDataSource.setTicks("user", listOf(newerTick, olderTick))

    repository.getTicksForUser(
      userId = "user",
      scope = backgroundScope,
    ).test {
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
  fun cancelledDeletionShowsTickAgain() = runTest(testDispatcher) {
    remoteDataSource.setTicks("user", listOf(newerTick, olderTick))

    repository.getTicksForUser(
      userId = "user",
      scope = backgroundScope,
    ).test {
      awaitItem()
      repository.scheduleDeletion(
        tickId = "newer",
        delay = 5.seconds,
      )
      assertEquals(listOf("older"), awaitItem().ids())

      repository.cancelDeletion("newer")
      assertEquals(listOf("newer", "older"), awaitItem().ids())
    }

    advanceUntilIdle()
    assertEquals(emptyList(), remoteDataSource.deletedTickIds)
  }

  @Test
  fun failedDeletionShowsTickAgain() = runTest(testDispatcher) {
    remoteDataSource.setTicks("user", listOf(newerTick, olderTick))
    remoteDataSource.deleteResult = Err(Error.Network)

    repository.getTicksForUser(
      userId = "user",
      scope = backgroundScope,
    ).test {
      awaitItem()
      repository.scheduleDeletion(
        tickId = "newer",
        delay = 5.seconds,
      )
      assertEquals(listOf("older"), awaitItem().ids())

      advanceUntilIdle()
      assertEquals(listOf("newer", "older"), awaitItem().ids())
    }

    assertEquals(listOf("newer"), remoteDataSource.deletedTickIds)
  }

  @Test
  fun reschedulingPendingDeletionRestartsDelay() = runTest(testDispatcher) {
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

  private suspend fun PagingData<Tick>.ids() = flowOf(this).asSnapshot().map { it.id }

  private suspend fun PagingData<Tick>.names() = flowOf(this).asSnapshot().map { it.name }

  private object UnusedUserImagePagingSourceFactory : UserImagePagingSourceFactory {
    override fun createPagingSource(userId: String): PagingSource<ImagePageKey, Image> = error("Not used")
  }
}
