package io.openbeta.data.tick

import io.ktor.util.toLowerCasePreservingASCIIRules
import io.openbeta.data.remote.AddTickMutation
import io.openbeta.data.remote.UpdateTickMutation
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import io.openbeta.data.remote.fragment.TickFragment as RemoteTick

internal fun TickUpdate.toAddTickMutation(userId: String) = AddTickMutation(
  userId = userId,
  climbId = requireNotNull(climbId) { "Cannot submit tick without a climb id" },
  name = climbName,
  grade = grade ?: "N/A",
  dateClimbed = dateClimbed,
  style = style?.toRemoteString() ?: "N/A",
  attemptType = attemptType?.toRemoteString() ?: "N/A",
  notes = notes,
)

internal fun TickUpdate.toUpdateTickMutation(userId: String) = UpdateTickMutation(
  tickId = requireNotNull(tickId) { "Cannot update tick without tick id" },
  userId = userId,
  climbId = climbId ?: "",
  name = climbName,
  grade = grade ?: "N/A",
  dateClimbed = dateClimbed,
  style = style?.toRemoteString() ?: "N/A",
  attemptType = attemptType?.toRemoteString() ?: "N/A",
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

internal fun List<RemoteTick>.toDomainModels() = filter { it.dateClimbed != null }
  .map { it.toDomainModel() }

internal fun RemoteTick.toDomainModel() = Tick(
  id = requireNotNull(_id),
  climbId = climb?.uuid,
  path = climb?.pathTokens?.toImmutableList() ?: persistentListOf(),
  name = name ?: "",
  dateClimbed = dateClimbed as Long,
  grade = grade,
  style = style?.toTickStyle(),
  attemptType = attemptType?.toAttemptType(),
  notes = notes ?: "",
  userId = requireNotNull(user).userUuid,
  userName = requireNotNull(user).displayName ?: user.username,
  userAvatar = requireNotNull(user).avatar,
)

private fun String.toTickStyle() = when (this.toLowerCasePreservingASCIIRules()) {
  "solo" -> TickStyle.Solo
  "lead" -> TickStyle.Lead
  "follow" -> TickStyle.Follow
  "top_rope", "tr" -> TickStyle.TopRope
  "flash" -> TickStyle.Flash
  "send" -> TickStyle.Send
  "attempt" -> TickStyle.Attempt
  else -> null
}

private fun String.toAttemptType() = when (this.toLowerCasePreservingASCIIRules()) {
  "onsight" -> AttemptType.Onsight
  "flash" -> AttemptType.Flash
  "redpoint" -> AttemptType.Redpoint
  "pinkpoint" -> AttemptType.Pinkpoint
  "attempt", "fell/hung" -> AttemptType.FellHung
  else -> null
}
