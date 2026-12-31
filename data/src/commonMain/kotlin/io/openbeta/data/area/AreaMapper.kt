package io.openbeta.data.area

import io.openbeta.data.grade.toGradeContext
import io.openbeta.data.location.getLocationDomainModel
import io.openbeta.data.location.getPolygonDomainModel
import kotlin.jvm.JvmName
import io.openbeta.data.remote.AreaQuery.Area as RemoteArea
import io.openbeta.data.remote.AreaQuery.Child as RemoteAreaChild

internal fun RemoteArea.toDomainModel() = Area(
  id = areaFragment.uuid,
  metadata = areaFragment.getMetadataDomainModel(),
  name = areaFragment.areaName,
  description = areaFragment.content?.description.orEmpty(),
  areaLocation = areaFragment.content?.areaLocation.orEmpty(),
  path = areaFragment.pathTokens.filterNotNull().toList(),
  ancestorIds = areaFragment.ancestors.filterNotNull().toList(),
  gradeMap = areaFragment.getGradeMap(),
  location = areaFragment.metadata.getLocationDomainModel(),
  polygon = areaFragment.metadata.getPolygonDomainModel(),
  children = children?.toDomainModels().orEmpty(),
  climbCount = areaFragment.getClimbCountDomainModel(),
  climbs = areaFragment.climbs?.toDomainModels().orEmpty(),
  organizations = areaFragment.organizations?.toDomainModels().orEmpty(),
  imageByteSum = areaFragment.imageByteSum.toLong(),
  gradeContext = areaFragment.gradeContext.toGradeContext(),
)

@JvmName("remoteChildrenToDomainModels")
private fun List<RemoteAreaChild?>.toDomainModels() = asSequence()
  .filterNotNull()
  .map { it.toDomainModel() }
  .sortedBy { it.name }
  .toList()

private fun RemoteAreaChild.toDomainModel() = Area.Child(
  id = uuid,
  name = areaName,
  totalClimbs = totalClimbs,
  numberOfChildren = children?.filterNotNull()?.count() ?: 0,
  leftRightIndex = metadata.leftRightIndex,
)
