package io.openbeta.data.climb

import io.openbeta.data.local.climb.Climb as LocalClimb
import io.openbeta.data.remote.ClimbQuery.Climb as RemoteClimb

internal fun RemoteClimb.getDescriptionDomainModel() = Climb.Description(
  general = content.description ?: "",
  location = content.location ?: "",
  protection = content.protection ?: "",
)

internal fun LocalClimb.Description.toDomainModel() = Climb.Description(
  general = general,
  location = location,
  protection = protection,
)

internal fun RemoteClimb.getDescriptionLocalModel() = LocalClimb.Description(
  general = content.description ?: "",
  location = content.location ?: "",
  protection = content.protection ?: "",
)
