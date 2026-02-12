package io.openbeta.features.ticklist

internal sealed interface TickListUiAction {
  data object BackClick : TickListUiAction

  data class UserClick(val userId: String) : TickListUiAction

  data object RetryClick : TickListUiAction
}
