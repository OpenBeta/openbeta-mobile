package io.openbeta.data.climb

import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlin.jvm.JvmName
import io.openbeta.data.local.climb.Pitch as LocalPitch
import io.openbeta.data.remote.ClimbQuery.Pitch as RemotePitch

@JvmName("remotePitchesToDomainModels")
internal fun List<RemotePitch?>?.toDomainModels() = this?.mapNotNull {
  it?.toDomainModel()
}?.toImmutableList() ?: persistentListOf()

internal fun RemotePitch.toDomainModel() = Pitch(
  pitchNumber = pitchNumber,
  description = description ?: "",
  length = length,
  boltCount = boltsCount,
  grade = grades?.gradesFragment?.toGradeString(false),
  types = type?.typeFragment?.toDomainModels(),
)

@JvmName("localPitchesToDomainModels")
internal fun List<LocalPitch>.toDomainModels() = map { it.toDomainModel() }
  .toImmutableList()

internal fun LocalPitch.toDomainModel() = Pitch(
  pitchNumber = pitchNumber,
  description = description,
  length = length,
  boltCount = boltCount,
  grade = grade,
  types = types?.toTypes(),
)

@JvmName("remotePitchesToDomainModels")
internal fun List<RemotePitch?>?.toLocalModels(climbId: String) = this?.mapNotNull {
  it?.toLocalModel(climbId)
} ?: emptyList()

internal fun RemotePitch.toLocalModel(climbId: String) = LocalPitch(
  climbId = climbId,
  pitchNumber = pitchNumber,
  description = description ?: "",
  length = length,
  boltCount = boltsCount,
  grade = grades?.gradesFragment?.toGradeString(false),
  types = type?.typeFragment?.toLocalModels(),
)
