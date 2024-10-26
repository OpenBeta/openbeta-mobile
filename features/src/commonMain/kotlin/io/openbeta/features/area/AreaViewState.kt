package io.openbeta.features.area

import androidx.compose.runtime.Immutable
import io.openbeta.data.area.Area
import kotlinx.collections.immutable.ImmutableList

internal sealed interface AreaViewState {

  val name: String
  val path: ImmutableList<String>

  @Immutable
  data class Loading(
    override val name: String,
    override val path: ImmutableList<String>,
  ) : AreaViewState

  @Immutable
  data class Content(
    val area: Area,
    val isBookmarked: Boolean,
    override val name: String = area.name,
    override val path: ImmutableList<String> = area.path,
  ) : AreaViewState

  @Immutable
  data class NetworkError(
    override val name: String,
    override val path: ImmutableList<String>,
  ) : AreaViewState

  @Immutable
  data class UnknownError(
    override val name: String,
    override val path: ImmutableList<String>,
  ) : AreaViewState
}
