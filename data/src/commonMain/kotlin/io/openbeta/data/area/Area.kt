package io.openbeta.data.area

import io.openbeta.data.climb.Safety
import io.openbeta.data.climb.Type
import io.openbeta.data.climb.withSafety
import io.openbeta.data.grade.GradeContext
import io.openbeta.data.location.Location
import kotlinx.datetime.LocalDate

/**
 * A climbing area, such as a region, crag or boulder, along with its sub-areas and climbs.
 *
 * @property id Unique id of the area.
 * @property metadata Creation and sorting metadata for the area.
 * @property name Display name of the area.
 * @property description General description of the area.
 * @property areaLocation Directions and other information about where the area is.
 * @property path Names of the areas from the root area down to this area.
 * @property ancestorIds Ids of the areas from the root area down to this area.
 * @property gradeMap Number of climbs in this area and its sub-areas for each grade label.
 * @property location Coordinates of the area.
 * @property polygon Vertices of the convex hull around the area, or empty if it is unknown.
 * @property climbCount Number of climbs in this area and its sub-areas by discipline.
 * @property children Direct sub-areas of this area, sorted by name.
 * @property climbs Climbs that belong directly to this area.
 * @property organizations Organizations, such as local climbing organizations, associated with this area.
 * @property imageByteSum Total size in bytes of all images in this area and its sub-areas.
 * @property gradeContext Grading system used in the area, inherited from parent areas.
 */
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
  val polygon: List<Location>,
  val climbCount: ClimbCount,
  val children: List<Child>,
  val climbs: List<Climb>,
  val organizations: List<Organization>,
  val imageByteSum: Long,
  val gradeContext: GradeContext,
) {

  /**
   * True if the area has more bouldering problems than roped climbs.
   */
  val isBoulderingArea: Boolean = climbCount.bouldering > climbCount.roped

  /**
   * Number of climbs in an area by discipline.
   *
   * @property total Total number of climbs.
   * @property sport Number of sport climbs.
   * @property trad Number of trad climbs.
   * @property tr Number of top rope climbs.
   * @property bouldering Number of boulder problems.
   */
  data class ClimbCount(
    val total: Int,
    val sport: Int,
    val trad: Int,
    val tr: Int,
    val bouldering: Int,
  ) {
    /**
     * Number of sport, trad and top rope climbs combined.
     */
    val roped = sport + trad + tr
  }

  /**
   * Metadata for an [Area].
   *
   * @property createdAt Date the area was created.
   * @property updatedAt Date the area was last updated.
   * @property isLeaf True if the area contains climbs instead of sub-areas.
   * @property leftRightIndex Left to right sort order of the area within its parent, or null if unsorted.
   */
  data class Metadata(
    val createdAt: LocalDate,
    val updatedAt: LocalDate,
    val isLeaf: Boolean,
    val leftRightIndex: Int?,
  )

  /**
   * Summary of a direct sub-area of an [Area].
   *
   * @property id Unique id of the sub-area.
   * @property name Display name of the sub-area.
   * @property totalClimbs Number of climbs in the sub-area and its own sub-areas.
   * @property numberOfChildren Number of direct sub-areas of the sub-area.
   * @property leftRightIndex Left to right sort order of the sub-area within the area, or null if unsorted.
   */
  data class Child(
    val id: String,
    val name: String,
    val totalClimbs: Int,
    val numberOfChildren: Int,
    val leftRightIndex: Int?,
  )

  /**
   * Summary of a climb that belongs directly to an [Area].
   *
   * @property id Unique id of the climb.
   * @property grade Display grade of the climb.
   * @property safety Safety rating of the climb, or null if it has none.
   * @property name Display name of the climb.
   * @property types Disciplines the climb can be climbed in.
   * @property numberOfPitches Number of pitches the climb has.
   * @property leftRightIndex Left to right sort order of the climb within the area, or null if unsorted.
   */
  data class Climb(
    val id: String,
    val grade: String?,
    val safety: Safety?,
    val name: String,
    val types: List<Type>,
    val numberOfPitches: Int,
    val leftRightIndex: Int?,
  ) {
    /**
     * Display grade of the climb followed by its safety rating.
     */
    val gradeText = grade?.withSafety(safety)

    /**
     * True if the climb is a boulder problem.
     */
    val isBoulder: Boolean = types.contains(Type.BOULDERING)
  }

  /**
   * An organization, such as a local climbing organization, associated with an [Area].
   *
   * @property id Unique id of the organization.
   * @property name Display name of the organization.
   * @property website Website of the organization.
   * @property description Description of the organization.
   * @property facebookUrl Facebook page of the organization.
   * @property instagramUrl Instagram page of the organization.
   */
  data class Organization(
    val id: String,
    val name: String,
    val website: String?,
    val description: String?,
    val facebookUrl: String?,
    val instagramUrl: String?,
  )
}
