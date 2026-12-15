package io.openbeta.features.settings

internal class SettingsNavigator(
  private val onGoBack: () -> Unit,
) {
  fun goBack() = onGoBack()
}
