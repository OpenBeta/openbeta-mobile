package io.openbeta.features.climb

import androidx.compose.runtime.Immutable
import io.openbeta.data.climb.Climb
import kotlinx.collections.immutable.ImmutableList

internal sealed interface ClimbViewState {

  @Immutable
  data class Loading(
    val name: String,
    val path: ImmutableList<String>,
  ) : ClimbViewState

  data class Content(
    val climb: Climb,
  ) : ClimbViewState

  data object Idle : ClimbViewState
}
