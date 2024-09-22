package io.openbeta.data.climb

import io.openbeta.util.common.date.toLocalDate
import io.openbeta.data.local.climb.Climb as LocalClimb
import io.openbeta.data.remote.ClimbQuery.Climb as RemoteClimb

internal fun RemoteClimb.getMetadataDomainModel() = Climb.Metadata(
  leftRightIndex = metadata.leftRightIndex,
  createdAt = (authorMetadata.authorMetadataFragment.createdAt as? Long)?.toLocalDate(),
  updatedAt = (authorMetadata.authorMetadataFragment.updatedAt as? Long)?.toLocalDate(),
)

internal fun LocalClimb.MetaData.toDomainModel() = Climb.Metadata(
  leftRightIndex = leftRightIndex,
  createdAt = createdAt?.toLocalDate(),
  updatedAt = updatedAt?.toLocalDate(),
)

internal fun RemoteClimb.getMetadataLocalModel() = LocalClimb.MetaData(
  leftRightIndex = metadata.leftRightIndex,
  createdAt = (authorMetadata.authorMetadataFragment.createdAt as? Long),
  updatedAt = (authorMetadata.authorMetadataFragment.updatedAt as? Long),
)
