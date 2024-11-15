package io.openbeta.data.area

import io.openbeta.data.climb.toTypes
import io.openbeta.data.location.getLocationDomainModel
import io.openbeta.data.location.getLocationLocalModel
import io.openbeta.data.location.toDomainModel
import io.openbeta.data.media.toDomainModel
import io.openbeta.data.media.toDomainModels
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import kotlin.jvm.JvmName
import io.openbeta.data.local.area.Area as LocalArea
import io.openbeta.data.local.area.Area.Climb as LocalClimb
import io.openbeta.data.local.area.AreaWithClimbsChildrenAndImages as LocalAreaWithClimbsChildrenAndImages
import io.openbeta.data.local.area.Child as LocalChild
import io.openbeta.data.remote.AreaQuery.Area as RemoteArea
import io.openbeta.data.remote.AreaQuery.Child as RemoteAreaChild

internal fun RemoteArea.toDomainModel() = Area(
  id = uuid,
  metadata = getMetadataDomainModel(),
  name = areaName,
  description = content?.description ?: "",
  path = pathTokens.filterNotNull().toImmutableList(),
  ancestorIds = ancestors.filterNotNull().toImmutableList(),
  gradeMap = getGradeMap(),
  location = metadata.getLocationDomainModel(),
  children = children?.toDomainModels() ?: persistentListOf(),
  climbCount = getClimbCountDomainModel(),
  climbs = climbs?.toDomainModels() ?: persistentListOf(),
  organizations = organizations?.toDomainModels() ?: persistentListOf(),
  images = media?.mapNotNull { it?.mediaFragment?.toDomainModel(uuid) }?.toImmutableList() ?: persistentListOf(),
)

@JvmName("remoteChildrenToDomainModels")
private fun List<RemoteAreaChild?>.toDomainModels() = filterNotNull()
  .map { it.toDomainModel() }
  .sortedBy { it.leftRightIndex }
  .toImmutableList()

private fun RemoteAreaChild.toDomainModel() = Area.Child(
  id = uuid,
  name = areaName,
  totalClimbs = totalClimbs,
  numberOfChildren = children?.filterNotNull()?.count() ?: 0,
  leftRightIndex = metadata.leftRightIndex,
)

internal fun LocalAreaWithClimbsChildrenAndImages.toDomainModel() = Area(
  id = area.id,
  metadata = area.metadata.toDomainModel(),
  name = area.name,
  description = area.description,
  path = area.path.toImmutableList(),
  ancestorIds = area.ancestorIds.toImmutableList(),
  gradeMap = area.gradeMap.toImmutableMap(),
  location = area.location.toDomainModel(),
  children = children.toDomainModels(),
  climbCount = area.climbCount.toDomainModel(),
  climbs = climbs.toDomainModels(),
  // Organizations aren't important to save for offline use.
  organizations = persistentListOf(),
  images = images.toDomainModels(area.id).toImmutableList(),
)

@JvmName("localChildrenToDomainModels")
private fun List<LocalChild>.toDomainModels() = map { it.toDomainModel() }
  .sortedBy { it.leftRightIndex }
  .toImmutableList()

private fun LocalChild.toDomainModel() = Area.Child(
  id = id,
  name = name,
  totalClimbs = totalClimbs,
  numberOfChildren = numberOfChildren,
  leftRightIndex = leftRightIndex,
)

@JvmName("localClimbsToDomainModels")
private fun List<LocalClimb>.toDomainModels() = map { it.toDomainModel() }
  .sortedBy { it.leftRightIndex }
  .toImmutableList()

private fun LocalClimb.toDomainModel() = Area.Climb(
  id = id,
  name = name,
  grade = grade,
  types = types.toTypes(),
  numberOfPitches = numberOfPitches,
  leftRightIndex = leftRightIndex,
)

internal fun RemoteArea.toLocalModel() = LocalArea(
  id = uuid,
  metadata = getMetadataLocalModel(),
  name = areaName,
  description = content?.description ?: "",
  path = pathTokens.filterNotNull()
    .toImmutableList(),
  ancestorIds = ancestors.filterNotNull()
    .toImmutableList(),
  gradeMap = getGradeMap(),
  location = metadata.getLocationLocalModel(),
  climbCount = getClimbCountLocalModel(),
)
