package io.openbeta.features.testfixtures

import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.Tick
import io.openbeta.data.tick.TickStyle

/**
 * @return a [Tick] for an onsighted sport climb.
 */
fun tick() = Tick(
  id = "tick",
  climbId = "climb",
  isBoulder = false,
  userId = "user",
  userDisplayName = "User",
  username = "username",
  userAvatar = null,
  name = "Climb",
  path = listOf("USA", "Colorado"),
  dateClimbed = 0,
  grade = "5.9",
  style = TickStyle.Lead,
  attemptType = AttemptType.Onsight,
  notes = "",
)
