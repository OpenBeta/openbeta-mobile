package io.openbeta.data.climb

import io.openbeta.data.remote.fragment.ClimbFragment as RemoteClimb

internal fun RemoteClimb.getDescriptionDomainModel() = Climb.Description(
  general = content.description ?: "",
  location = content.location ?: "",
  protection = content.protection ?: "",
)
