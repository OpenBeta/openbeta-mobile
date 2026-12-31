package io.openbeta.data.location

import io.openbeta.data.remote.fragment.AreaFragment.Metadata as RemoteAreaMetadata
import io.openbeta.data.remote.fragment.ClimbFragment.Metadata as RemoteClimbMetadata

internal fun RemoteClimbMetadata.getLocationDomainModel(): Location? {
  val latitude = lat
  val longitude = lng
  return if (latitude != null && longitude != null) {
    Location(
      latitude = latitude,
      longitude = longitude,
    )
  } else {
    null
  }
}

internal fun RemoteAreaMetadata.getLocationDomainModel() = Location(
  latitude = checkNotNull(lat),
  longitude = checkNotNull(lng),
)

// The API returns each vertex as a longitude followed by a latitude.
internal fun RemoteAreaMetadata.getPolygonDomainModel() = polygon.orEmpty().mapNotNull { vertex ->
  val (longitude, latitude) = vertex?.filterNotNull()?.takeIf { it.size == 2 } ?: return@mapNotNull null
  Location(
    latitude = latitude,
    longitude = longitude,
  )
}
