package io.openbeta.data.climb

import io.openbeta.data.location.getLocationDomainModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import io.openbeta.data.remote.fragment.ClimbFragment as RemoteClimb

internal fun RemoteClimb.toDomainModel() = Climb(
  id = uuid,
  metadata = getMetadataDomainModel(),
  name = name,
  pathTokens = pathTokens?.toImmutableList() ?: persistentListOf(),
  location = metadata.getLocationDomainModel(),
  ancestorIds = ancestors?.toImmutableList() ?: persistentListOf(),
  description = getDescriptionDomainModel(),
  length = length.takeIf { it > 0 },
  boltCount = boltsCount,
  fa = fa.orEmpty(),
  types = type.typeFragment.toDomainModels(),
  grade = grades?.gradesFragment?.toGradeString(type.typeFragment.bouldering == true),
  pitches = pitches.toDomainModels(),
)
