package io.openbeta.data.remote.search

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * An area returned by the search api.
 *
 * @property id Unique id of the area.
 * @property name Display name of the area.
 * @property pathTokens Names of the areas from the root area down to this area.
 * @property totalClimbs Number of climbs in the area and its sub-areas.
 */
@Serializable
data class AreaSearchResult(
  @SerialName("areaUUID")
  val id: String,
  @SerialName("name")
  val name: String,
  @SerialName("pathTokens")
  val pathTokens: List<String>,
  @SerialName("totalClimbs")
  val totalClimbs: Int,
)
