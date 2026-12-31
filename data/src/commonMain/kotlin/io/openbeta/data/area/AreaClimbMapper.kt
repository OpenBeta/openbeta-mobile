package io.openbeta.data.area

import io.openbeta.data.climb.toDomainModel
import io.openbeta.data.climb.toDomainModels
import io.openbeta.data.climb.toGradeString
import kotlin.jvm.JvmName
import io.openbeta.data.remote.fragment.AreaFragment as RemoteArea

@JvmName("remoteClimbsToDomainModels")
internal fun List<RemoteArea.Climb?>.toDomainModels() = asSequence()
  .filterNotNull()
  .map { it.toDomainModel() }
  .sortedBy { it.leftRightIndex }
  .toList()

internal fun RemoteArea.Climb.toDomainModel() = Area.Climb(
  id = uuid,
  grade = grades?.gradesFragment?.toGradeString(type.typeFragment.bouldering == true),
  safety = safety?.toDomainModel(),
  rating = rating?.ratingFragment?.toDomainModel(),
  name = name,
  types = type.typeFragment.toDomainModels(),
  numberOfPitches = pitches?.count() ?: 1,
  leftRightIndex = metadata.leftRightIndex,
)
