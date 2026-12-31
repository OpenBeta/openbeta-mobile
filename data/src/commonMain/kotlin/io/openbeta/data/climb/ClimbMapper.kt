package io.openbeta.data.climb

import com.apollographql.apollo.api.Optional
import io.openbeta.data.location.getLocationDomainModel
import io.openbeta.data.remote.type.SingleClimbChangeInput
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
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
 * @return the input that creates this climb with the given [climbId]. The climb's own id, path, location and safety are
 * ignored, and every pitch gets a new id.
 */
internal fun Climb.toInput(climbId: String) = SingleClimbChangeInput(
  id = Optional.present(climbId),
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
      pitches.map { pitch ->
        pitch.toPitchInput().copy(
          id = Optional.present(newId()),
          parentId = Optional.present(climbId),
        )
      },
    )
  },
)

/**
 * @return a new random climb or pitch id.
 */
@OptIn(ExperimentalUuidApi::class)
internal fun newId() = Uuid.random().toString()

private fun String.toOptionalContent() = trim().takeIf { it.isNotEmpty() }.let { Optional.presentIfNotNull(it) }
