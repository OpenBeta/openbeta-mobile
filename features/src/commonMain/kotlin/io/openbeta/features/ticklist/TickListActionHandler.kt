package io.openbeta.features.ticklist

internal interface TickListActionHandler {

  fun onBackClick() = Unit

  fun onUserClick(userId: String) = Unit

  fun onRetryClick() = Unit
}
