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
  TickStyle.Solo -> "Solo"
  TickStyle.Lead -> "Lead"
  TickStyle.Follow -> "Follow"
  TickStyle.TopRope -> "TR"
  TickStyle.Aid -> "Aid"
  TickStyle.Boulder -> "Boulder"
}

// This is what will be sent to the server and is not a localized user-facing string
private fun AttemptType.toRemoteString() = when (this) {
  AttemptType.Onsight -> "Onsight"
  AttemptType.Flash -> "Flash"
  AttemptType.Redpoint -> "Redpoint"
  AttemptType.Pinkpoint -> "Pinkpoint"
  AttemptType.FellHung, AttemptType.Attempt -> "Attempt"
  AttemptType.FrenchFree -> "Frenchfree"
  AttemptType.Send -> "Send"
}

internal fun List<RemoteTick>.toDomainModels() = filter { it.dateClimbed != null }
  .map { it.toDomainModel() }

internal fun RemoteTick.toDomainModel(): Tick {
  val domainStyle = style?.toTickStyle()
  val domainAttemptType = attemptType?.toAttemptType(domainStyle)
  val isBoulder = domainStyle == TickStyle.Boulder

  val username = requireNotNull(user).displayName ?: user.username
  return Tick(
    id = requireNotNull(_id),
    climbId = climb?.uuid,
    isBoulder = isBoulder,
    path = climb?.pathTokens?.toImmutableList() ?: persistentListOf(),
    name = name ?: "",
    dateClimbed = dateClimbed as Long,
    grade = grade,
    style = domainStyle,
    attemptType = domainAttemptType,
    notes = notes ?: "",
    userId = user.userUuid,
    userName = username,
    userAvatar = user.avatar,
  )
}

private fun String.toTickStyle() = when (this.toLowerCasePreservingASCIIRules()) {
  "aid" -> TickStyle.Aid
  "solo" -> TickStyle.Solo
  "lead" -> TickStyle.Lead
  "follow" -> TickStyle.Follow
  "top_rope", "toprope", "tr" -> TickStyle.TopRope
  "boulder" -> TickStyle.Boulder
  else -> null
}

private fun String.toAttemptType(style: TickStyle? = null) = when (this.toLowerCasePreservingASCIIRules()) {
  "onsight" -> AttemptType.Onsight
  "flash" -> AttemptType.Flash
  "redpoint" -> AttemptType.Redpoint
  "pinkpoint" -> AttemptType.Pinkpoint
  "frenchfree" -> AttemptType.FrenchFree
  "attempt" -> if (style == TickStyle.Boulder) AttemptType.Attempt else AttemptType.FellHung
  "send" -> AttemptType.Send
  else -> null
}
