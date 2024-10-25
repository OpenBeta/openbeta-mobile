package io.openbeta.features.search

import androidx.compose.runtime.Immutable
import io.openbeta.data.user.User

@Immutable
data class NavDrawerViewState(
  val user: User? = null,
)
