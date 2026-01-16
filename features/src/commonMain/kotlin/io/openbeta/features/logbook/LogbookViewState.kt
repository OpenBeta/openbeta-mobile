package io.openbeta.features.logbook

import io.openbeta.data.tick.Tick
import kotlinx.collections.immutable.ImmutableList

internal sealed interface LogbookViewState {

  val username: String?

  data class Loading(override val username: String? = null) : LogbookViewState

  data class Content(
    override val username: String? = null,
    val isCurrentUser: Boolean,
    val ticks: ImmutableList<Tick>,
    val totalTicks: Int,
    val lastTickDate: Long?,
  ) : LogbookViewState

  data class NetworkError(override val username: String? = null) : LogbookViewState

  data class UnknownError(override val username: String? = null) : LogbookViewState
}
