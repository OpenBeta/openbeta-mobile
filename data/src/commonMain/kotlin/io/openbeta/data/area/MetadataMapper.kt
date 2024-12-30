package io.openbeta.data.area

import io.openbeta.util.common.date.toLocalDate
import kotlinx.datetime.TimeZone
import io.openbeta.data.remote.fragment.AreaFragment as RemoteArea

internal fun RemoteArea.getMetadataDomainModel() = Area.Metadata(
  createdAt = (authorMetadata.authorMetadataFragment.createdAt as Long).toLocalDate(timeZone = TimeZone.UTC),
  updatedAt = (authorMetadata.authorMetadataFragment.updatedAt as Long).toLocalDate(timeZone = TimeZone.UTC),
  isLeaf = metadata.leaf,
  leftRightIndex = metadata.leftRightIndex,
)
