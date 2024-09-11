package io.openbeta.data.remote.search

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ClimbSearchResult(
  @SerialName("climbUUID")
  val id: String,
  @SerialName("climbName")
  val name: String,
  @SerialName("areaNames")
  val pathTokens: List<String>,
  @SerialName("grade")
  val grade: String,
  @SerialName("disciplines")
  val types: List<String>,
)
