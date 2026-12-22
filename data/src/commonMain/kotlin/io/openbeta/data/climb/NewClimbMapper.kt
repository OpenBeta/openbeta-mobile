package io.openbeta.data.climb

import com.apollographql.apollo.api.Optional
import io.openbeta.data.remote.type.DisciplineType
import io.openbeta.data.remote.type.GradeTypeInput
import io.openbeta.data.remote.type.PitchInput
import io.openbeta.data.remote.type.SingleClimbChangeInput
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * @return the input that creates this climb with the given [climbId].
 */
internal fun NewClimb.toInput(climbId: String) = SingleClimbChangeInput(
  id = Optional.present(climbId),
  name = Optional.present(name.trim()),
  disciplines = Optional.present(types.toDisciplineType()),
  grade = Optional.presentIfNotNull(grade),
  description = description.toOptionalContent(),
  location = location.toOptionalContent(),
  protection = protection.toOptionalContent(),
  fa = fa.toOptionalContent(),
  length = Optional.presentIfNotNull(length),
  boltsCount = Optional.presentIfNotNull(boltCount),
  pitches = if (pitches.isEmpty()) {
    Optional.absent()
  } else {
    Optional.present(pitches.map { pitch -> pitch.toInput(climbId) })
  },
)

/**
 * @return a new random climb or pitch id.
 */
@OptIn(ExperimentalUuidApi::class)
internal fun newId() = Uuid.random().toString()

private fun NewPitch.toInput(climbId: String) = PitchInput(
  id = Optional.present(newId()),
  parentId = Optional.present(climbId),
  pitchNumber = pitchNumber,
  grades = Optional.presentIfNotNull(grade?.toGradeTypeInput(isBoulder = Type.BOULDERING in types)),
  disciplines = Optional.present(types.toDisciplineType()),
)

private fun String.toGradeTypeInput(isBoulder: Boolean) = if (isBoulder) {
  GradeTypeInput(vscale = Optional.present(this))
} else {
  GradeTypeInput(yds = Optional.present(this))
}

private fun Set<Type>.toDisciplineType() = DisciplineType(
  trad = Optional.present(Type.TRAD in this),
  sport = Optional.present(Type.SPORT in this),
  bouldering = Optional.present(Type.BOULDERING in this),
  deepwatersolo = Optional.present(Type.DEEP_WATER_SOLO in this),
  alpine = Optional.present(Type.ALPINE in this),
  snow = Optional.present(Type.SNOW in this),
  ice = Optional.present(Type.ICE in this),
  mixed = Optional.present(Type.MIXED in this),
  aid = Optional.present(Type.AID in this),
  tr = Optional.present(Type.TR in this),
)

private fun String.toOptionalContent() = trim().takeIf { it.isNotEmpty() }.let { Optional.presentIfNotNull(it) }
