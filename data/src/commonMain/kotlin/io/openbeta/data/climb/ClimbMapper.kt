package io.openbeta.data.climb

import io.openbeta.data.location.getLocationDomainModel
import io.openbeta.data.location.getLocationLocalModel
import io.openbeta.data.location.toDomainModel
import io.openbeta.data.media.toDomainModel
import io.openbeta.data.media.toDomainModels
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import io.openbeta.data.local.climb.Climb as LocalClimb
import io.openbeta.data.local.climb.ClimbWithPitchesAndImages as LocalClimbWithPitches
import io.openbeta.data.remote.ClimbQuery.Climb as RemoteClimb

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
  fa = fa ?: "",
  types = type.typeFragment.toDomainModels(),
  grade = grades?.gradesFragment?.toGradeString(type.typeFragment.bouldering == true),
  pitches = pitches.toDomainModels(),
  images = media?.mapNotNull { it?.mediaFragment?.toDomainModel(uuid) }?.toImmutableList() ?: persistentListOf(),
)

internal fun LocalClimbWithPitches.toDomainModel() = Climb(
  id = climb.id,
  metadata = climb.metadata.toDomainModel(),
  name = climb.name,
  pathTokens = climb.pathTokens.toImmutableList(),
  location = climb.location?.toDomainModel(),
  ancestorIds = climb.ancestorIds.toImmutableList(),
  description = climb.description.toDomainModel(),
  length = climb.length,
  boltCount = climb.boltCount,
  fa = climb.fa,
  types = climb.types.toTypes(),
  grade = climb.grade,
  pitches = pitches.toDomainModels(),
  images = images.toDomainModels(climb.id).toImmutableList(),
)

internal fun List<RemoteClimb>.toLocalModels() = map { it.toLocalModel() }

internal fun RemoteClimb.toLocalModel() = LocalClimb(
  areaId = checkNotNull(ancestors).last(),
  id = uuid,
  metadata = getMetadataLocalModel(),
  name = name,
  pathTokens = pathTokens ?: emptyList(),
  location = metadata.getLocationLocalModel(),
  ancestorIds = ancestors ?: emptyList(),
  description = getDescriptionLocalModel(),
  length = length.takeIf { it > 0 },
  boltCount = boltsCount,
  fa = fa ?: "",
  types = type.typeFragment.toLocalModels(),
  grade = grades?.gradesFragment?.toGradeString(type.typeFragment.bouldering == true),
  numberOfPitches = pitches?.size ?: 1,
)
