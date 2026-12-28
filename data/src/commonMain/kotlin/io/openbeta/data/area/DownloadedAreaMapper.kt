package io.openbeta.data.area

import io.openbeta.data.climb.toDomainModel
import io.openbeta.data.remote.fragment.BulkAreaFragment
import io.openbeta.util.common.date.toLocalDate
import io.openbeta.data.local.download.DownloadedArea as LocalDownloadedArea
import io.openbeta.data.local.download.DownloadedClimb as LocalDownloadedClimb

internal fun BulkAreaFragment.toDownloadedArea(
  includesImages: Boolean,
  lastUpdated: Long,
) = LocalDownloadedArea(
  id = areaFragment.uuid,
  name = areaFragment.areaName,
  path = areaFragment.pathTokens.filterNotNull(),
  ancestorIds = areaFragment.ancestors.filterNotNull(),
  totalClimbs = areaFragment.totalClimbs,
  imageByteSum = areaFragment.imageByteSum.toLong(),
  includesImages = includesImages,
  lastUpdated = lastUpdated,
)

internal fun BulkAreaFragment.toDownloadedClimbs() = climbs.orEmpty()
  .asSequence()
  .filterNotNull()
  .map { climb ->
    val domainClimb = climb.climbFragment.toDomainModel()
    LocalDownloadedClimb(
      id = domainClimb.id,
      name = domainClimb.name,
      path = areaFragment.pathTokens.filterNotNull(),
      grade = domainClimb.grade,
      types = domainClimb.types.map { it.toString() },
      ancestorIds = areaFragment.ancestors.filterNotNull(),
    )
  }
  .toList()

internal fun LocalDownloadedArea.toDomainModel() = DownloadedArea(
  id = id,
  name = name,
  path = path.toList(),
  ancestorIds = ancestorIds,
  imageByteSum = imageByteSum,
  includesImages = includesImages,
  lastUpdated = lastUpdated.toLocalDate(),
)
