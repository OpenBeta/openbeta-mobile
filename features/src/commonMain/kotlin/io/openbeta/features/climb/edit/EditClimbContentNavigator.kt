package io.openbeta.features.climb.edit

internal class EditClimbContentNavigator(
  private val onGoBack: () -> Unit,
) {
  fun goBack() = onGoBack()
}
