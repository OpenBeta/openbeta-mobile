package io.openbeta.data.climb

import com.apollographql.apollo.api.Optional
import io.openbeta.data.location.getLocationDomainModel
import io.openbeta.data.remote.type.SingleClimbChangeInput
import io.openbeta.data.remote.fragment.ClimbFragment as RemoteClimb

internal fun RemoteClimb.toDomainModel() = Climb(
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
  pitches = pitches.toDomainModels(),
)

private fun RemoteClimb.getLength(): Int? {
  if (length > 0) return length

  val pitchLengths = pitches.orEmpty().map { it?.length ?: 0 }
  return pitchLengths
    .takeIf { lengths -> lengths.isNotEmpty() && lengths.all { it > 0 } }
    ?.sum()
}

/**
 * @return the input that creates this climb. The ids of the climb and its pitches are left out so the server assigns
 * them, and the climb's path, location and safety are ignored.
 */
internal fun Climb.toInput() = SingleClimbChangeInput(
  id = Optional.absent(),
  name = Optional.present(name.trim()),
  disciplines = Optional.present(types.toInput()),
  grade = Optional.presentIfNotNull(grade),
  leftRightIndex = Optional.presentIfNotNull(metadata.leftRightIndex),
  description = description.general.toOptionalContent(),
  location = description.location.toOptionalContent(),
  protection = description.protection.toOptionalContent(),
  fa = fa.toOptionalContent(),
  length = Optional.presentIfNotNull(length),
  boltsCount = Optional.presentIfNotNull(boltCount),
  pitches = if (pitches.isEmpty()) {
    Optional.absent()
  } else {
    Optional.present(
      pitches.map { pitch -> pitch.toPitchInput().copy(id = Optional.absent()) },
    )
  },
)

private fun String.toOptionalContent() = trim().takeIf { it.isNotEmpty() }.let { Optional.presentIfNotNull(it) }
