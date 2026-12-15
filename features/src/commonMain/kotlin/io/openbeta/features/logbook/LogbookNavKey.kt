package io.openbeta.features.logbook

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class LogbookNavKey(
  val userId: String,
  val username: String? = null,
) : NavKey
