package io.openbeta.features.area

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class AreaNavKey(
  val id: String,
  val name: String = "",
  val path: List<String> = emptyList(),
) : NavKey
