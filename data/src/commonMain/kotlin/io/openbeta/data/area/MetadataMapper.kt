package io.openbeta.data.area

import io.openbeta.util.common.date.toLocalDate
import kotlinx.datetime.TimeZone
import io.openbeta.data.local.area.Area as LocalArea
import io.openbeta.data.remote.AreaQuery.Area as RemoteArea

internal fun RemoteArea.getMetadataDomainModel() = Area.Metadata(
  createdAt = (authorMetadata.authorMetadataFragment.createdAt as Long).toLocalDate(timeZone = TimeZone.UTC),
  updatedAt = (authorMetadata.authorMetadataFragment.updatedAt as Long).toLocalDate(timeZone = TimeZone.UTC),
  isLeaf = metadata.leaf,
  leftRightIndex = metadata.leftRightIndex,
)

internal fun LocalArea.MetaData.toDomainModel() = Area.Metadata(
  createdAt = createdAt.toLocalDate(timeZone = TimeZone.UTC),
  updatedAt = updatedAt.toLocalDate(timeZone = TimeZone.UTC),
  isLeaf = isLeaf,
  leftRightIndex = leftRightIndex,
)

internal fun RemoteArea.getMetadataLocalModel() = LocalArea.MetaData(
  createdAt = (authorMetadata.authorMetadataFragment.createdAt as Long),
  updatedAt = (authorMetadata.authorMetadataFragment.updatedAt as Long),
  isLeaf = metadata.leaf,
  leftRightIndex = metadata.leftRightIndex,
)
