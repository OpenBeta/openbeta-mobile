package io.openbeta.features.profile.edit

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class EditProfileNavKey(
  val name: String,
  val username: String,
  val bio: String,
) : NavKey
