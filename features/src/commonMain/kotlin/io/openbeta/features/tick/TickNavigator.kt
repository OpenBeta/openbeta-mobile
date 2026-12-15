package io.openbeta.features.tick

internal class TickNavigator(
  private val onGoBack: () -> Unit,
) {
  fun goBack() = onGoBack()
}
