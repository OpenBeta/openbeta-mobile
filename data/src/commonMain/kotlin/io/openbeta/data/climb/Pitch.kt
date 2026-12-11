package io.openbeta.data.climb

data class Pitch(
  val pitchNumber: Int,
  val description: String,
  val length: Int?,
  val boltCount: Int?,
  val grade: String?,
  val types: List<Type>?,
)
