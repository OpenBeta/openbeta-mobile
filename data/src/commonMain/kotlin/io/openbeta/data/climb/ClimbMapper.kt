package io.openbeta.data.climb

import io.openbeta.data.location.getLocationDomainModel
import io.openbeta.data.remote.fragment.ClimbFragment as RemoteClimb

internal fun RemoteClimb.toDomainModel() = Climb(
  id = uuid,
  metadata = getMetadataDomainModel(),
  name = name,
  pathTokens = pathTokens.orEmpty(),
  location = metadata.getLocationDomainModel(),
  ancestorIds = ancestors.orEmpty(),
  description = getDescriptionDomainModel(),
  length = length.takeIf { it > 0 },
  boltCount = boltsCount,
  fa = fa.orEmpty(),
  types = type.typeFragment.toDomainModels(),
  grade = grades?.gradesFragment?.toGradeString(type.typeFragment.bouldering == true),
  safety = safety?.toDomainModel(),
  pitches = pitches.toDomainModels(),
)
