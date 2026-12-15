package io.openbeta.features.climb

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class ClimbNavKey(
  val id: String,
  val name: String = "",
  val path: List<String> = emptyList(),
) : NavKey
