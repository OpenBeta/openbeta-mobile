package io.openbeta.data.area

import io.openbeta.data.climb.Type
import io.openbeta.data.location.Location
import kotlinx.datetime.LocalDate

data class Area(
  val id: String,
  val metadata: Metadata,
  val name: String,
  val description: String,
  val areaLocation: String,
  val path: List<String>,
  val ancestorIds: List<String>,
  val gradeMap: Map<String, Int>,
  val location: Location,
  val climbCount: ClimbCount,
  val children: List<Child>,
  val climbs: List<Climb>,
  val organizations: List<Organization>,
  val imageByteSum: Long,
) {

  val isBoulderingArea: Boolean = climbCount.bouldering > climbCount.roped

  data class ClimbCount(
    val total: Int,
    val sport: Int,
    val trad: Int,
    val tr: Int,
    val bouldering: Int,
  ) {
    val roped = sport + trad + tr
  }

  data class Metadata(
    val createdAt: LocalDate,
    val updatedAt: LocalDate,
    val isLeaf: Boolean,
    val leftRightIndex: Int?,
  )

  data class Child(
    val id: String,
    val name: String,
    val totalClimbs: Int,
    val numberOfChildren: Int,
    val leftRightIndex: Int?,
  )

  data class Climb(
    val id: String,
    val grade: String?,
    val name: String,
    val types: List<Type>,
    val numberOfPitches: Int,
    val leftRightIndex: Int?,
  ) {
    val isBoulder: Boolean = types.contains(Type.BOULDERING)
  }

  data class Organization(
    val id: String,
    val name: String,
    val website: String?,
    val description: String?,
    val facebookUrl: String?,
    val instagramUrl: String?,
  )
}
