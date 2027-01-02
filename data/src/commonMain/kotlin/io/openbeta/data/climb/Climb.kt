package io.openbeta.data.climb

import io.openbeta.data.location.Location
import kotlinx.datetime.LocalDate

/**
 * A climb, such as a route or boulder problem.
 *
 * @property id Unique id of the climb.
 * @property metadata Creation and sorting metadata for the climb.
 * @property name Display name of the climb.
 * @property pathTokens Names of the areas from the root area down to the area the climb is in.
 * @property location Coordinates of the climb.
 * @property ancestorIds Ids of the areas from the root area down to the area the climb is in.
 * @property description Descriptive text about the climb.
 * @property length Length of the climb in meters. Defaults to the total length of its pitches.
 * @property boltCount Number of bolts on the climb.
 * @property fa First ascent party.
 * @property types Disciplines the climb can be climbed in.
 * @property grade Display grade of the climb.
 * @property safety Safety rating of the climb, or null if it has none.
 * @property rating Star rating of the climb by all users, or null if nobody has rated it.
 * @property userRating Number of stars from 1 to 4 the signed in user gave the climb, or null if they haven't rated it.
 * @property pitches Pitches of the climb if it is a multi-pitch climb.
 */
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
  val safety: Safety?,
  val rating: Rating?,
  val userRating: Int?,
  val pitches: List<Pitch>,
) {

  /**
   * Display grade of the climb followed by its safety rating.
   */
  val gradeText = grade?.withSafety(safety)

  /**
   * True if the climb is a boulder problem.
   */
  val isBoulder: Boolean = types.contains(Type.BOULDERING)

  /**
   * True if the location and creation and update dates of the climb are known.
   */
  val hasMetadata = location != null && metadata.createdAt != null && metadata.updatedAt != null

  /**
   * Metadata for a [Climb].
   *
   * @property leftRightIndex Left to right sort order of the climb within its area, or null if unsorted.
   * @property createdAt Date the climb was created.
   * @property updatedAt Date the climb was last updated.
   */
  data class Metadata(
    val leftRightIndex: Int?,
    val createdAt: LocalDate?,
    val updatedAt: LocalDate?,
  )

  /**
   * Descriptive text about a [Climb].
   *
   * @property general General description of the climb.
   * @property location Description of where the climb starts.
   * @property protection Description of the protection needed for the climb.
   */
  data class Description(
    val general: String,
    val location: String,
    val protection: String,
  )

  /**
   * Star rating of a [Climb] by all users.
   *
   * @property average Average number of stars from 1 to 4, rounded to the nearest half star.
   * @property count Number of users who rated the climb.
   */
  data class Rating(
    val average: Double,
    val count: Int,
  )
}
