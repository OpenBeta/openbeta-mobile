package io.openbeta.features.profile

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class ProfileNavKey(
  val userId: String,
  val name: String = "",
  val username: String = "",
  val profileImage: String? = null,
) : NavKey
