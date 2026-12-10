package io.openbeta.data.climb

import kotlin.jvm.JvmName
import io.openbeta.data.remote.fragment.ClimbFragment.Pitch as RemotePitch

@JvmName("remotePitchesToDomainModels")
internal fun List<RemotePitch?>?.toDomainModels() = this?.mapNotNull {
  it?.toDomainModel()
}.orEmpty()

internal fun RemotePitch.toDomainModel() = Pitch(
  pitchNumber = pitchNumber,
  description = description.orEmpty(),
  length = length,
  boltCount = boltsCount,
  grade = grades?.gradesFragment?.toGradeString(false),
  types = type?.typeFragment?.toDomainModels(),
)
