package io.openbeta.features.about

internal class AboutNavigator(
  private val onGoBack: () -> Unit,
) {
  fun goBack() = onGoBack()
}
