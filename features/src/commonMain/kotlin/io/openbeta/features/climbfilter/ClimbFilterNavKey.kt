package io.openbeta.features.climbfilter

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class ClimbFilterNavKey(
  val isBoulderingArea: Boolean,
) : NavKey
