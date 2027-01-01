package io.openbeta.data.climb

import io.openbeta.data.location.getLocationDomainModel
import io.openbeta.data.remote.fragment.RatingFragment
import io.openbeta.data.remote.fragment.ClimbFragment as RemoteClimb

internal fun RemoteClimb.toDomainModel(userRating: Int? = null) = Climb(
  id = uuid,
  metadata = getMetadataDomainModel(),
  name = name,
  pathTokens = pathTokens.orEmpty(),
  location = metadata.getLocationDomainModel(),
  ancestorIds = ancestors.orEmpty(),
  description = getDescriptionDomainModel(),
  length = getLength(),
  boltCount = boltsCount,
  fa = fa.orEmpty(),
  types = type.typeFragment.toDomainModels(),
  grade = grades?.gradesFragment?.toGradeString(type.typeFragment.bouldering == true),
  safety = safety?.toDomainModel(),
  rating = rating?.ratingFragment?.toDomainModel(),
  userRating = userRating,
  pitches = pitches.toDomainModels(),
)

internal fun RatingFragment.toDomainModel() = Climb.Rating(
  average = average,
  count = count,
)

private fun RemoteClimb.getLength(): Int? {
  if (length > 0) return length

  val pitchLengths = pitches.orEmpty().map { it?.length ?: 0 }
  return pitchLengths
    .takeIf { lengths -> lengths.isNotEmpty() && lengths.all { it > 0 } }
    ?.sum()
}
