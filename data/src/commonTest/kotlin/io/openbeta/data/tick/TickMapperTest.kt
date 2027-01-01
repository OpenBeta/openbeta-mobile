package io.openbeta.data.tick

import com.apollographql.apollo.api.Optional
import io.openbeta.data.media.MEDIA_BASE_URL
import io.openbeta.data.remote.AddTickMutation
import io.openbeta.data.remote.UpdateTickMutation
import io.openbeta.data.testfixtures.remote.tickFragment
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import io.openbeta.data.remote.type.TickAttemptType as RemoteAttemptType
import io.openbeta.data.remote.type.TickStyle as RemoteTickStyle

class TickMapperTest {

  @Test
  fun mapsTickFragment() {
    val tick = tickFragment(
      id = "id",
      climbId = "climb",
      pathTokens = listOf("USA", "Utah"),
      name = "Crack",
      dateClimbed = 1_000L,
      grade = "5.11a",
      notes = "Pumpy",
      style = RemoteTickStyle.TR,
      attemptType = RemoteAttemptType.Onsight,
      userId = "user",
      username = "climber",
      displayName = "Climber",
      avatar = "/avatar.png",
    ).toDomainModel()

    assertEquals(
      Tick(
        id = "id",
        climbId = "climb",
        isBoulder = false,
        userId = "user",
        userDisplayName = "Climber",
        username = "climber",
        userAvatar = "$MEDIA_BASE_URL/avatar.png",
        name = "Crack",
        path = listOf("USA", "Utah"),
        dateClimbed = 1_000L,
        grade = "5.11a",
        style = TickStyle.TopRope,
        attemptType = AttemptType.Onsight,
        notes = "Pumpy",
      ),
      tick,
    )
  }

  @Test
  fun missingOptionalFieldsMapToDefaults() {
    val tick = tickFragment(
      climbId = null,
      name = null,
      notes = null,
      style = null,
      attemptType = null,
      displayName = null,
    ).toDomainModel()

    assertNull(tick.climbId)
    assertEquals(emptyList(), tick.path)
    assertEquals("", tick.name)
    assertEquals("", tick.notes)
    assertNull(tick.style)
    assertNull(tick.attemptType)
    assertNull(tick.userDisplayName)
  }

  @Test
  fun boulderStyleMakesBoulderTick() {
    assertEquals(true, tickFragment(style = RemoteTickStyle.Boulder).toDomainModel().isBoulder)
  }

  @Test
  fun attemptMapsToAttemptForBoulders() {
    val tick = tickFragment(
      style = RemoteTickStyle.Boulder,
      attemptType = RemoteAttemptType.Attempt,
    ).toDomainModel()

    assertEquals(AttemptType.Attempt, tick.attemptType)
  }

  @Test
  fun attemptMapsToFellHungForRopedClimbs() {
    val tick = tickFragment(
      style = RemoteTickStyle.Lead,
      attemptType = RemoteAttemptType.Attempt,
    ).toDomainModel()

    assertEquals(AttemptType.FellHung, tick.attemptType)
  }

  @Test
  fun unknownValuesMapToNull() {
    val tick = tickFragment(
      style = RemoteTickStyle.UNKNOWN__,
      attemptType = RemoteAttemptType.Repeat,
    ).toDomainModel()

    assertNull(tick.style)
    assertNull(tick.attemptType)
  }

  @Test
  fun ticksWithoutDateAreRemoved() {
    val ticks = listOf(
      tickFragment(
        id = "dated",
        dateClimbed = 1L,
      ),
      tickFragment(
        id = "undated",
        dateClimbed = null,
      ),
    )

    assertEquals(listOf("dated"), ticks.toDomainModels().map { it.id })
  }

  @Test
  fun tickWithoutIdThrows() {
    assertFailsWith<IllegalArgumentException> { tickFragment(id = null).toDomainModel() }
  }

  @Test
  fun mapsAddTickMutation() {
    val update = tickUpdate(
      style = TickStyle.TopRope,
      attemptType = AttemptType.FellHung,
    )

    assertEquals(
      AddTickMutation(
        climbId = "climb",
        userId = "user",
        name = "Crack",
        grade = "5.11a",
        dateClimbed = 1_000L,
        style = Optional.present(RemoteTickStyle.TR),
        notes = "Pumpy",
        attemptType = Optional.present(RemoteAttemptType.Attempt),
      ),
      update.toAddTickMutation(userId = "user"),
    )
  }

  @Test
  fun addTickMutationDefaultsMissingValues() {
    val mutation = tickUpdate(
      grade = null,
      style = null,
      attemptType = null,
    ).toAddTickMutation(userId = "user")

    assertEquals("N/A", mutation.grade)
    assertEquals(Optional.Absent, mutation.style)
    assertEquals(Optional.Absent, mutation.attemptType)
  }

  @Test
  fun addTickMutationRequiresClimbId() {
    assertFailsWith<IllegalArgumentException> { tickUpdate(climbId = null).toAddTickMutation(userId = "user") }
  }

  @Test
  fun mapsUpdateTickMutation() {
    val update = tickUpdate(
      tickId = "tick",
      style = TickStyle.Boulder,
      attemptType = AttemptType.Send,
    )

    assertEquals(
      UpdateTickMutation(
        tickId = "tick",
        climbId = "climb",
        userId = "user",
        name = "Crack",
        grade = "5.11a",
        dateClimbed = 1_000L,
        style = Optional.present(RemoteTickStyle.Boulder),
        notes = "Pumpy",
        attemptType = Optional.present(RemoteAttemptType.Send),
      ),
      update.toUpdateTickMutation(userId = "user"),
    )
  }

  @Test
  fun updateTickMutationRequiresTickId() {
    assertFailsWith<IllegalArgumentException> { tickUpdate(tickId = null).toUpdateTickMutation(userId = "user") }
  }

  private fun tickUpdate(
    tickId: String? = null,
    climbId: String? = "climb",
    grade: String? = "5.11a",
    style: TickStyle? = TickStyle.Lead,
    attemptType: AttemptType? = AttemptType.Redpoint,
  ) = TickUpdate(
    tickId = tickId,
    climbId = climbId,
    climbName = "Crack",
    dateClimbed = 1_000L,
    grade = grade,
    style = style,
    attemptType = attemptType,
    notes = "Pumpy",
  )
}
