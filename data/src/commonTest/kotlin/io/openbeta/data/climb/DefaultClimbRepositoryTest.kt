package io.openbeta.data.climb

import app.cash.turbine.test
import com.apollographql.apollo.api.Optional
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.remote.type.GradeTypeInput
import io.openbeta.data.remote.type.PitchInput
import io.openbeta.data.testfixtures.remote.FakeClimbRemoteDataSource
import io.openbeta.data.testfixtures.remote.climbFragment
import io.openbeta.data.testfixtures.remote.climbQueryClimb
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultClimbRepositoryTest {

  private val remoteDataSource = FakeClimbRemoteDataSource()
  private val testDispatcher = UnconfinedTestDispatcher()
  private val repository = DefaultClimbRepository(
    remoteDataSource = remoteDataSource,
    coroutineContext = testDispatcher,
  )

  @Test
  fun getClimbFollowsRemoteClimb() = runTest(testDispatcher) {
    val fragment = climbFragment(
      uuid = "climb",
      name = "Bolt Line",
    )
    val climb = climbQueryClimb(
      climbFragment = fragment,
      myRating = 3,
    )
    remoteDataSource.setClimb("climb", Ok(climb))

    repository.getClimb("climb").test {
      assertEquals(Ok(fragment.toDomainModel(userRating = 3)), awaitItem())

      remoteDataSource.setClimb("climb", Err(Error.Network))
      assertEquals(Err(Error.Network), awaitItem())
    }
  }

  @Test
  fun getClimbReturnsRemoteError() = runTest(testDispatcher) {
    remoteDataSource.setClimb("climb", Err(Error.Network))

    repository.getClimb("climb").test {
      assertEquals(Err(Error.Network), awaitItem())
    }
  }

  @Test
  fun updatesAreSentToRemote() = runTest(testDispatcher) {
    assertEquals(
      Ok(Unit),
      repository.updateClimbDescription(
        id = "climb",
        description = "Fun",
      ),
    )
    assertEquals(
      Ok(Unit),
      repository.updateClimbLocation(
        id = "climb",
        location = "Left",
      ),
    )
    assertEquals(
      Ok(Unit),
      repository.updateClimbProtection(
        id = "climb",
        protection = "Bolts",
      ),
    )

    assertEquals(listOf("climb" to "Fun"), remoteDataSource.descriptionUpdates)
    assertEquals(listOf("climb" to "Left"), remoteDataSource.locationUpdates)
    assertEquals(listOf("climb" to "Bolts"), remoteDataSource.protectionUpdates)
  }

  @Test
  fun ratingUpdatesAreSentToRemote() = runTest(testDispatcher) {
    assertEquals(
      Ok(Unit),
      repository.rateClimb(
        id = "climb",
        rating = 3,
      ),
    )
    assertEquals(Ok(Unit), repository.removeClimbRating("climb"))

    assertEquals(listOf("climb" to 3, "climb" to null), remoteDataSource.ratingUpdates)
  }

  @Test
  fun detailsUpdatesAreSentToRemote() = runTest(testDispatcher) {
    assertEquals(
      Ok(Unit),
      repository.updateClimbDetails(
        id = "climb",
        name = "Bolt Line",
        types = listOf(Type.SPORT),
        grade = "5.8",
        length = 20,
        boltCount = 8,
      ),
    )
    assertEquals(
      Ok(Unit),
      repository.updateClimbDetails(
        id = "climb",
        name = "Bolt Line",
        types = listOf(Type.SPORT),
        grade = null,
        length = null,
        boltCount = null,
      ),
    )

    val (mutation, mutationWithoutOptionals) = remoteDataSource.detailsUpdates
    assertEquals("climb", mutation.id)
    assertEquals("Bolt Line", mutation.name)
    assertEquals(Optional.present(true), mutation.disciplines.sport)
    assertEquals(Optional.present(false), mutation.disciplines.trad)
    assertEquals(Optional.present("5.8"), mutation.grade)
    assertEquals(Optional.present(20), mutation.length)
    assertEquals(Optional.present(8), mutation.boltsCount)
    assertEquals(Optional.absent(), mutationWithoutOptionals.grade)
    assertEquals(Optional.absent(), mutationWithoutOptionals.length)
    assertEquals(Optional.absent(), mutationWithoutOptionals.boltsCount)
  }

  @Test
  fun pitchUpdatesAreSentToRemote() = runTest(testDispatcher) {
    val savedPitch = Pitch(
      id = "pitch",
      pitchNumber = 1,
      description = "Slab",
      length = 20,
      boltCount = 4,
      grade = "5.8",
      types = emptyList(),
    )
    val newPitch = Pitch(
      id = null,
      pitchNumber = 2,
      description = "",
      length = null,
      boltCount = null,
      grade = null,
      types = listOf(Type.SPORT),
    )

    assertEquals(
      Ok(Unit),
      repository.updateClimbPitches(
        climbId = "climb",
        pitches = listOf(savedPitch, newPitch),
      ),
    )

    val mutation = remoteDataSource.pitchUpdates.single()
    assertEquals("climb", mutation.id)

    val (savedPitchInput, newPitchInput) = mutation.pitches
    assertEquals(
      PitchInput(
        id = Optional.present("pitch"),
        pitchNumber = 1,
        description = Optional.present("Slab"),
        length = Optional.present(20),
        boltsCount = Optional.present(4),
        grades = Optional.present(GradeTypeInput(yds = Optional.present("5.8"))),
        disciplines = Optional.present(null),
      ),
      savedPitchInput,
    )
    assertEquals(Optional.absent(), newPitchInput.id)
    assertEquals(2, newPitchInput.pitchNumber)
    assertEquals(Optional.absent(), newPitchInput.grades)
    assertEquals(Optional.present(true), newPitchInput.disciplines.getOrNull()?.sport)
    assertEquals(Optional.present(false), newPitchInput.disciplines.getOrNull()?.trad)
  }

  @Test
  fun updateErrorIsReturned() = runTest(testDispatcher) {
    remoteDataSource.updateResult = Err(Error.HttpError.ForbiddenError)

    assertEquals(
      Err(Error.HttpError.ForbiddenError),
      repository.updateClimbDescription(
        id = "climb",
        description = "Fun",
      ),
    )
  }
}
