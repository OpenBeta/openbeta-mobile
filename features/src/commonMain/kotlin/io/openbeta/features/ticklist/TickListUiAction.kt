package io.openbeta.features.ticklist

import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface TickListUiAction : UiAction {
  data object BackClick : TickListUiAction

  data class UserClick(val userId: String) : TickListUiAction

  data object RetryClick : TickListUiAction
}
