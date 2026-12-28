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
   * @property grade Display grade of the climb.
   */
  data class Climb(
    val name: String,
    val grade: String? = null,
  ) {

    /**
     * Name of the climb followed by its grade, if it has one, formatted for display.
     */
    val title = if (grade != null) "$name • $grade" else name
  }
}
