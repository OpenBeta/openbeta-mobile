package io.openbeta.features.climb

import androidx.compose.runtime.Immutable
import io.openbeta.data.climb.Climb
import kotlinx.collections.immutable.ImmutableList

internal sealed interface ClimbViewState {

  val name: String
  val path: ImmutableList<String>

  @Immutable
  data class Loading(
    override val name: String,
    override val path: ImmutableList<String>,
  ) : ClimbViewState

  data class Content(
    val climb: Climb,
    override val name: String = climb.name,
    override val path: ImmutableList<String> = climb.pathTokens,
  ) : ClimbViewState

  data class Idle(
    override val name: String,
    override val path: ImmutableList<String>,
  ) : ClimbViewState
}
