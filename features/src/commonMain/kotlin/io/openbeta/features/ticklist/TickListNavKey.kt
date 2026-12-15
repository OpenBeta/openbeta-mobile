package io.openbeta.features.ticklist

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class TickListNavKey(
  val climbId: String,
) : NavKey
