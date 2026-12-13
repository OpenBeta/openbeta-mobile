package io.openbeta.data.map

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * A crag shown on the map.
 *
 * @property id Unique id of the area.
 * @property name Display name of the area.
 * @property path Names of the areas from the root area down to this area.
 * @property description General description of the area.
 * @property climbs Climbs in the area.
 */
data class CragMapArea(
  val id: String,
  val name: String,
  val path: List<String>,
  val description: String,
  val climbs: List<Climb>,
) {

  /**
   * Content of a [CragMapArea].
   *
   * @property description General description of the area.
   */
  @Serializable
  data class Content(
    @SerialName("description")
    val description: String = "",
  )

  /**
   * A climb in a [CragMapArea].
   *
   * @property name Display name of the climb.
   * @property grade Grade of the climb.
   * @property discipline Disciplines the climb can be climbed in.
   */
  @Serializable
  data class Climb(
    @SerialName("name")
    val name: String,
    @SerialName("grade")
    val grade: Grade = Grade(),
    @SerialName("discipline")
    val discipline: Discipline = Discipline(),
  ) {

    /**
     * Grade of a [Climb].
     *
     * @property yds Yosemite Decimal System grade of the climb.
     * @property vScale V-scale grade of the climb.
     */
    @Serializable
    data class Grade(
      @SerialName("yds")
      val yds: String? = null,
      @SerialName("vscale")
      val vScale: String? = null,
    )

    /**
     * Disciplines of a [Climb].
     *
     * @property bouldering True if the climb is a boulder problem.
     */
    @Serializable
    data class Discipline(
      @SerialName("bouldering")
      val bouldering: Boolean? = null,
    )

    private val gradeText = if (discipline.bouldering == true) grade.vScale else grade.yds

    /**
     * Name of the climb followed by its grade, if it has one, formatted for display.
     */
    val title = if (gradeText != null) "$name • $gradeText" else name
  }
}
