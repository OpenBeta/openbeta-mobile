package io.openbeta.data.area

import androidx.compose.runtime.Immutable
import io.openbeta.data.climb.Type
import io.openbeta.data.location.Location
import io.openbeta.data.media.Image
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.datetime.LocalDate

@Immutable
data class Area(
  val id: String,
  val metadata: Metadata,
  val name: String,
  val description: String,
  val path: ImmutableList<String>,
  val ancestorIds: ImmutableList<String>,
  val gradeMap: ImmutableMap<String, Int>,
  val location: Location,
  val climbCount: ClimbCount,
  val children: ImmutableList<Child>,
  val climbs: ImmutableList<Climb>,
  val organizations: ImmutableList<Organization>,
  val images: ImmutableList<Image>,
) {

  val isBoulderingArea: Boolean = climbCount.bouldering > climbCount.total

  @Immutable
  data class ClimbCount(
    val total: Int,
    val sport: Int,
    val trad: Int,
    val tr: Int,
    val bouldering: Int,
  ) {
    val roped = sport + trad + tr
  }

  @Immutable
  data class Metadata(
    val createdAt: LocalDate,
    val updatedAt: LocalDate,
    val isLeaf: Boolean,
    val leftRightIndex: Int?,
  )

  @Immutable
  data class Child(
    val id: String,
    val name: String,
    val totalClimbs: Int,
    val numberOfChildren: Int,
    val leftRightIndex: Int?,
  )

  @Immutable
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

  @Immutable
  data class Organization(
    val id: String,
    val name: String,
    val website: String?,
    val description: String?,
    val facebookUrl: String?,
    val instagramUrl: String?,
  )
}
