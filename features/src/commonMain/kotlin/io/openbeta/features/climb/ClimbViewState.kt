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

  @Immutable
  data class Content(
    val climb: Climb,
    val isBookmarked: Boolean,
    val isUserLoggedIn: Boolean,
    val canEdit: Boolean,
    val canAddImage: Boolean = false,
    override val name: String = climb.name,
    override val path: ImmutableList<String> = climb.pathTokens,
  ) : ClimbViewState

  @Immutable
  data class NetworkError(
    override val name: String,
    override val path: ImmutableList<String>,
  ) : ClimbViewState

  @Immutable
  data class UnknownError(
    override val name: String,
    override val path: ImmutableList<String>,
  ) : ClimbViewState
}
