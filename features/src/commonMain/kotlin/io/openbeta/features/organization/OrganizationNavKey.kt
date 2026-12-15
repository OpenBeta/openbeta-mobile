package io.openbeta.features.organization

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class OrganizationNavKey(
  val name: String,
  val websiteUrl: String?,
  val description: String?,
  val facebookUrl: String?,
  val instagramUrl: String?,
) : NavKey
