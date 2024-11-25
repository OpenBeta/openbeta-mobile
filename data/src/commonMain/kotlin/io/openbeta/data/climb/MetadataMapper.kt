package io.openbeta.data.climb

import io.openbeta.util.common.date.toLocalDate
import kotlinx.datetime.TimeZone
import io.openbeta.data.local.climb.Climb as LocalClimb
import io.openbeta.data.remote.ClimbQuery.Climb as RemoteClimb

internal fun RemoteClimb.getMetadataDomainModel() = Climb.Metadata(
  leftRightIndex = metadata.leftRightIndex,
  createdAt = (authorMetadata.authorMetadataFragment.createdAt as? Long)?.toLocalDate(timeZone = TimeZone.UTC),
  updatedAt = (authorMetadata.authorMetadataFragment.updatedAt as? Long)?.toLocalDate(timeZone = TimeZone.UTC),
)

internal fun LocalClimb.MetaData.toDomainModel() = Climb.Metadata(
  leftRightIndex = leftRightIndex,
  createdAt = createdAt?.toLocalDate(timeZone = TimeZone.UTC),
  updatedAt = updatedAt?.toLocalDate(timeZone = TimeZone.UTC),
)

internal fun RemoteClimb.getMetadataLocalModel() = LocalClimb.MetaData(
  leftRightIndex = metadata.leftRightIndex,
  createdAt = (authorMetadata.authorMetadataFragment.createdAt as? Long),
  updatedAt = (authorMetadata.authorMetadataFragment.updatedAt as? Long),
)
