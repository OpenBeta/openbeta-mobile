package io.openbeta.features.climb.edit

internal class EditClimbNavigator(
  private val onGoBack: () -> Unit,
) {
  fun goBack() = onGoBack()
}
