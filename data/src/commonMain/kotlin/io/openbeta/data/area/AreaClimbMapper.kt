package io.openbeta.data.area

import io.openbeta.data.climb.toDomainModels
import io.openbeta.data.climb.toGradeString
import io.openbeta.data.remote.AreaQuery
import kotlinx.collections.immutable.toImmutableList
import kotlin.jvm.JvmName
import io.openbeta.data.remote.fragment.AreaFragment as RemoteArea

@JvmName("remoteClimbsToDomainModels")
internal fun List<AreaQuery.Climb?>.toDomainModels() = filterNotNull()
  .map { it.toDomainModel() }
  .sortedBy { it.leftRightIndex }
  .toImmutableList()

internal fun AreaQuery.Climb.toDomainModel() = Area.Climb(
  id = uuid,
  grade = grades?.gradesFragment?.toGradeString(type.typeFragment.bouldering == true),
  name = name,
  types = type.typeFragment.toDomainModels(),
  numberOfPitches = pitches?.count() ?: 1,
  leftRightIndex = metadata.leftRightIndex,
)
