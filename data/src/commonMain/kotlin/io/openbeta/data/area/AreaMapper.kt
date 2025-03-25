package io.openbeta.data.area

import io.openbeta.data.location.getLocationDomainModel
import io.openbeta.data.media.toDomainModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlin.jvm.JvmName
import io.openbeta.data.remote.AreaQuery.Area as RemoteArea
import io.openbeta.data.remote.AreaQuery.Child as RemoteAreaChild

internal fun RemoteArea.toDomainModel() = Area(
  id = areaFragment.uuid,
  metadata = areaFragment.getMetadataDomainModel(),
  name = areaFragment.areaName,
  description = areaFragment.content?.description ?: "",
  path = areaFragment.pathTokens.filterNotNull().toImmutableList(),
  ancestorIds = areaFragment.ancestors.filterNotNull().toImmutableList(),
  gradeMap = areaFragment.getGradeMap(),
  location = areaFragment.metadata.getLocationDomainModel(),
  children = children?.toDomainModels() ?: persistentListOf(),
  climbCount = areaFragment.getClimbCountDomainModel(),
  climbs = areaFragment.climbs?.toDomainModels() ?: persistentListOf(),
  organizations = areaFragment.organizations?.toDomainModels() ?: persistentListOf(),
  images = areaFragment.media
    ?.mapNotNull { it?.mediaFragment?.toDomainModel(areaFragment.uuid) }
    ?.toImmutableList()
    ?: persistentListOf(),
)

@JvmName("remoteChildrenToDomainModels")
private fun List<RemoteAreaChild?>.toDomainModels() = filterNotNull()
  .map { it.toDomainModel() }
  .sortedBy { it.name }
  .toImmutableList()

private fun RemoteAreaChild.toDomainModel() = Area.Child(
  id = uuid,
  name = areaName,
  totalClimbs = totalClimbs,
  numberOfChildren = children?.filterNotNull()?.count() ?: 0,
  leftRightIndex = metadata.leftRightIndex,
)
