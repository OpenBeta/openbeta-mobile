package io.openbeta.data.tick

import io.openbeta.data.remote.tick.Tick as RemoteTick

internal fun Tick.toRemoteModel(userId: String) = RemoteTick(
  userId = userId,
  climbId = climbId,
  name = name,
  grade = grade,
  dateClimbed = dateClimbed,
  style = style?.toRemoteString(),
  attemptType = attemptType?.toRemoteString(),
  notes = notes,
)

// This is what will be sent to the server and is not a localized user-facing string
private fun TickStyle.toRemoteString() = when (this) {
  TickStyle.Solo -> "solo"
  TickStyle.Lead -> "lead"
  TickStyle.Follow -> "follow"
  TickStyle.TopRope -> "top_rope"
  TickStyle.Flash -> "flash"
  TickStyle.Send -> "send"
  TickStyle.Attempt -> "attempt"
}

// This is what will be sent to the server and is not a localized user-facing string
private fun AttemptType.toRemoteString() = when (this) {
  AttemptType.Onsight -> "onsight"
  AttemptType.Flash -> "flash"
  AttemptType.Redpoint -> "redpoint"
  AttemptType.Pinkpoint -> "pinkpoint"
  AttemptType.FellHung -> "attempt"
}
