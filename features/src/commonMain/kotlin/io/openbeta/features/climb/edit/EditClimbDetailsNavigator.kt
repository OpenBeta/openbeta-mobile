package io.openbeta.features.climb.edit

internal class EditClimbDetailsNavigator(
  private val onGoBack: () -> Unit,
) {
  fun goBack() = onGoBack()
}
