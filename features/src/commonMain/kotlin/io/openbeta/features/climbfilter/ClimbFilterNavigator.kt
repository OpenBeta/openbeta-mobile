package io.openbeta.features.climbfilter

internal class ClimbFilterNavigator(
  private val onGoBack: () -> Unit,
) {
  fun goBack() = onGoBack()
}
