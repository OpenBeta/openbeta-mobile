package io.openbeta.data.remote.search

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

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
