package io.openbeta.data.tick

import com.apollographql.apollo.api.Optional
import io.openbeta.data.remote.AddTickMutation
import io.openbeta.data.remote.UpdateTickMutation
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import io.openbeta.data.remote.fragment.TickFragment as RemoteTick
import io.openbeta.data.remote.type.TickAttemptType as RemoteAttemptType
import io.openbeta.data.remote.type.TickStyle as RemoteTickStyle

internal fun TickUpdate.toAddTickMutation(userId: String) = AddTickMutation(
  userId = userId,
  climbId = requireNotNull(climbId) { "Cannot submit tick without a climb id" },
  name = climbName,
  grade = grade ?: "N/A",
  dateClimbed = dateClimbed,
  style = Optional.presentIfNotNull(style?.toRemoteStyle()),
  attemptType = Optional.presentIfNotNull(attemptType?.toRemoteAttemptType()),
  notes = notes,
)

internal fun TickUpdate.toUpdateTickMutation(userId: String) = UpdateTickMutation(
  tickId = requireNotNull(tickId) { "Cannot update tick without tick id" },
  userId = userId,
  climbId = climbId.orEmpty(),
  name = climbName,
  grade = grade ?: "N/A",
  dateClimbed = dateClimbed,
  style = Optional.presentIfNotNull(style?.toRemoteStyle()),
  attemptType = Optional.presentIfNotNull(attemptType?.toRemoteAttemptType()),
  notes = notes,
)

// This is what will be sent to the server and is not a localized user-facing string
private fun TickStyle.toRemoteStyle() = when (this) {
  TickStyle.Solo -> RemoteTickStyle.Solo
  TickStyle.Lead -> RemoteTickStyle.Lead
  TickStyle.Follow -> RemoteTickStyle.Follow
  TickStyle.TopRope -> RemoteTickStyle.TR
  TickStyle.Aid -> RemoteTickStyle.Aid
  TickStyle.Boulder -> RemoteTickStyle.Boulder
}

// This is what will be sent to the server and is not a localized user-facing string
private fun AttemptType.toRemoteAttemptType() = when (this) {
  AttemptType.Onsight -> RemoteAttemptType.Onsight
  AttemptType.Flash -> RemoteAttemptType.Flash
  AttemptType.Redpoint -> RemoteAttemptType.Redpoint
  AttemptType.Pinkpoint -> RemoteAttemptType.Pinkpoint
  AttemptType.FellHung, AttemptType.Attempt -> RemoteAttemptType.Attempt
  AttemptType.FrenchFree -> RemoteAttemptType.Frenchfree
  AttemptType.Send -> RemoteAttemptType.Send
}

internal fun List<RemoteTick>.toDomainModels() = filter { it.dateClimbed != null }
  .map { it.toDomainModel() }

internal fun RemoteTick.toDomainModel(): Tick {
  val domainStyle = style?.toDomainTickStyle()
  val domainAttemptType = attemptType?.toDomainAttemptType(domainStyle)
  val isBoulder = domainStyle == TickStyle.Boulder

  val username = user.displayName ?: user.username
  return Tick(
    id = requireNotNull(_id),
    climbId = climb?.uuid,
    isBoulder = isBoulder,
    path = climb?.pathTokens?.toImmutableList() ?: persistentListOf(),
    name = name.orEmpty(),
    dateClimbed = (dateClimbed ?: error("dateClimbed is null")) as Long,
    grade = grade,
    style = domainStyle,
    attemptType = domainAttemptType,
    notes = notes.orEmpty(),
    userId = user.userUuid,
    userName = username,
    userAvatar = user.avatar,
  )
}

private fun RemoteTickStyle.toDomainTickStyle() = when (this) {
  RemoteTickStyle.Aid -> TickStyle.Aid
  RemoteTickStyle.Solo -> TickStyle.Solo
  RemoteTickStyle.Lead -> TickStyle.Lead
  RemoteTickStyle.Follow -> TickStyle.Follow
  RemoteTickStyle.TR -> TickStyle.TopRope
  RemoteTickStyle.Boulder -> TickStyle.Boulder
  RemoteTickStyle.UNKNOWN__ -> null
}

private fun RemoteAttemptType.toDomainAttemptType(style: TickStyle? = null) = when (this) {
  RemoteAttemptType.Onsight -> AttemptType.Onsight
  RemoteAttemptType.Flash -> AttemptType.Flash
  RemoteAttemptType.Redpoint -> AttemptType.Redpoint
  RemoteAttemptType.Pinkpoint -> AttemptType.Pinkpoint
  RemoteAttemptType.Frenchfree -> AttemptType.FrenchFree
  RemoteAttemptType.Attempt -> if (style == TickStyle.Boulder) AttemptType.Attempt else AttemptType.FellHung
  RemoteAttemptType.Send -> AttemptType.Send
  RemoteAttemptType.Repeat -> null
  RemoteAttemptType.UNKNOWN__ -> null
}
