package io.openbeta.features.climb.edit

internal class EditClimbDescriptionNavigator(
  private val onGoBack: () -> Unit,
) {
  fun goBack() = onGoBack()
}
