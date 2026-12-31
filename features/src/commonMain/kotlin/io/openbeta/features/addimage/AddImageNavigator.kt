package io.openbeta.features.addimage

internal class AddImageNavigator(
  private val onGoBack: () -> Unit,
) {
  fun goBack() = onGoBack()
}
