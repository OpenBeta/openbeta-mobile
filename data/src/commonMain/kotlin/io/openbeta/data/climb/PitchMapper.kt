package io.openbeta.data.climb

import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlin.jvm.JvmName
import io.openbeta.data.remote.fragment.ClimbFragment.Pitch as RemotePitch

@JvmName("remotePitchesToDomainModels")
internal fun List<RemotePitch?>?.toDomainModels() = this?.mapNotNull {
  it?.toDomainModel()
}?.toImmutableList() ?: persistentListOf()

internal fun RemotePitch.toDomainModel() = Pitch(
  pitchNumber = pitchNumber,
  description = description.orEmpty(),
  length = length,
  boltCount = boltsCount,
  grade = grades?.gradesFragment?.toGradeString(false),
  types = type?.typeFragment?.toDomainModels(),
)
