package io.openbeta.data.area

import io.openbeta.data.location.getLocationDomainModel
import io.openbeta.data.media.toDomainModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlin.jvm.JvmName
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
