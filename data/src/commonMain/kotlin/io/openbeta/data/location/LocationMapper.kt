package io.openbeta.data.location

import io.openbeta.data.remote.AreaQuery.Metadata as RemoteAreaMetadata
import io.openbeta.data.remote.ClimbQuery.Metadata as RemoteClimbMetadata

internal fun RemoteClimbMetadata.getLocationDomainModel(): Location? {
  if (lat == null || lng == null) return null

  return Location(
    latitude = lat!!,
    longitude = lng!!,
  )
}

internal fun RemoteAreaMetadata.getLocationDomainModel() = Location(
  latitude = checkNotNull(lat),
  longitude = checkNotNull(lng),
)
