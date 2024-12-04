package io.openbeta.data.location

import io.openbeta.data.local.climb.Location as LocalLocation
import io.openbeta.data.remote.AreaQuery.Metadata as RemoteAreaMetadata
import io.openbeta.data.remote.ClimbQuery.Metadata as RemoteClimbMetadata

internal fun RemoteClimbMetadata.getLocationDomainModel(): Location? {
  if (lat == null || lng == null) return null

  return Location(
    latitude = lat!!,
    longitude = lng!!,
  )
}

internal fun RemoteClimbMetadata.getLocationLocalModel(): LocalLocation? {
  if (lat == null || lng == null) return null

  return LocalLocation(
    latitude = lat!!,
    longitude = lng!!,
  )
}

internal fun RemoteAreaMetadata.getLocationDomainModel() = Location(
  latitude = checkNotNull(lat),
  longitude = checkNotNull(lng),
)

internal fun LocalLocation.toDomainModel() = Location(
  latitude = latitude,
  longitude = longitude,
)

internal fun RemoteAreaMetadata.getLocationLocalModel() = LocalLocation(
  latitude = checkNotNull(lat),
  longitude = checkNotNull(lng),
)
