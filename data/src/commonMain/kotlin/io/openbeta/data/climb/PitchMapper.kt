package io.openbeta.data.climb

import com.apollographql.apollo.api.Optional
import io.openbeta.data.remote.type.DisciplineType
import io.openbeta.data.remote.type.GradeTypeInput
import io.openbeta.data.remote.type.PitchInput
import kotlin.jvm.JvmName
import io.openbeta.data.remote.fragment.ClimbFragment.Pitch as RemotePitch

@JvmName("remotePitchesToDomainModels")
internal fun List<RemotePitch?>?.toDomainModels() = orEmpty()
  .asSequence()
  .mapNotNull { it?.toDomainModel() }
  .sortedBy { it.pitchNumber }
  .toList()

internal fun RemotePitch.toDomainModel() = Pitch(
  id = id,
  pitchNumber = pitchNumber,
  description = description.orEmpty(),
  length = length,
  boltCount = boltsCount,
  grade = grades?.gradesFragment?.toGradeString(false),
  types = type?.typeFragment?.toDomainModels().orEmpty(),
)

internal fun Pitch.toPitchInput() = PitchInput(
  id = Optional.presentIfNotNull(id),
  pitchNumber = pitchNumber,
  grades = Optional.presentIfNotNull(grade?.toGradeInput()),
  disciplines = Optional.present(types.takeIf { it.isNotEmpty() }?.toInput()),
  length = Optional.present(length),
  boltsCount = Optional.present(boltCount),
  description = Optional.present(description),
)

private fun String.toGradeInput() = GradeTypeInput(yds = Optional.present(this))

private fun List<Type>.toInput() = DisciplineType(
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
