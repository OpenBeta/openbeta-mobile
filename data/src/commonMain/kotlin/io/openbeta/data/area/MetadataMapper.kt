package io.openbeta.data.area

import io.openbeta.util.common.date.toLocalDate
import kotlinx.datetime.TimeZone
import io.openbeta.data.remote.fragment.AreaFragment as RemoteArea

internal fun RemoteArea.getMetadataDomainModel(): Area.Metadata {
  val authorMeta = authorMetadata.authorMetadataFragment
  val createdAtEpoch = (authorMeta.createdAt ?: error("createdAt is null")) as Long
  val updatedAtEpoch = (authorMeta.updatedAt ?: error("updatedAt is null")) as Long

  return Area.Metadata(
    createdAt = createdAtEpoch.toLocalDate(timeZone = TimeZone.UTC),
    updatedAt = updatedAtEpoch.toLocalDate(timeZone = TimeZone.UTC),
    isLeaf = metadata.leaf,
    leftRightIndex = metadata.leftRightIndex,
  )
}
