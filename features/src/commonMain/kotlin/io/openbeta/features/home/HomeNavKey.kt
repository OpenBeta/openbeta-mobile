package io.openbeta.features.home

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data class HomeNavKey(
  val id: String = Uuid.random().toString(),
) : NavKey
