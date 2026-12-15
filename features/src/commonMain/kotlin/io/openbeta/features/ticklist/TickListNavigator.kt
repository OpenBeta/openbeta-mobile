package io.openbeta.features.ticklist

internal class TickListNavigator(
  private val onGoBack: () -> Unit,
  private val onGoToProfile: (String) -> Unit,
) {
  fun goBack() = onGoBack()

  fun goToProfile(userId: String) = onGoToProfile(userId)
}
