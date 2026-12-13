package io.openbeta.data.remote.search

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * A climb returned by the search api.
 *
 * @property id Unique id of the climb.
 * @property name Display name of the climb.
 * @property path Names of the areas from the root area down to the area the climb is in.
 * @property grade Display grade of the climb.
 * @property types Names of the disciplines the climb can be climbed in.
 */
@Serializable
data class ClimbSearchResult(
  @SerialName("climbUUID")
  val id: String,
  @SerialName("climbName")
  val name: String,
  @SerialName("areaNames")
  val path: List<String>,
  @SerialName("grade")
  val grade: String,
  @SerialName("disciplines")
  val types: List<String>,
)
