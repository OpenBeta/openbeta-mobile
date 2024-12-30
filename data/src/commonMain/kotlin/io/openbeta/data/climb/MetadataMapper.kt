package io.openbeta.data.climb

import io.openbeta.util.common.date.toLocalDate
import kotlinx.datetime.TimeZone
import io.openbeta.data.remote.fragment.ClimbFragment as RemoteClimb

internal fun RemoteClimb.getMetadataDomainModel() = Climb.Metadata(
  leftRightIndex = metadata.leftRightIndex,
  createdAt = (authorMetadata.authorMetadataFragment.createdAt as? Long)?.toLocalDate(timeZone = TimeZone.UTC),
  updatedAt = (authorMetadata.authorMetadataFragment.updatedAt as? Long)?.toLocalDate(timeZone = TimeZone.UTC),
)
