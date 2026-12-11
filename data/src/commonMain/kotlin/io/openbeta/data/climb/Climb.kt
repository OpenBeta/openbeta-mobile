package io.openbeta.data.climb

import io.openbeta.data.location.Location
import kotlinx.datetime.LocalDate

data class Climb(
  val id: String,
  val metadata: Metadata,
  val name: String,
  val pathTokens: List<String>,
  val location: Location?,
  val ancestorIds: List<String>,
  val description: Description,
  val length: Int?,
  val boltCount: Int?,
  val fa: String,
  val types: List<Type>,
  val grade: String?,
  val pitches: List<Pitch>,
) {

  val isBoulder: Boolean = types.contains(Type.BOULDERING)

  val hasMetadata = location != null && metadata.createdAt != null && metadata.updatedAt != null

  data class Metadata(
    val leftRightIndex: Int?,
    val createdAt: LocalDate?,
    val updatedAt: LocalDate?,
  )

  data class Description(
    val general: String,
    val location: String,
    val protection: String,
  )
}
