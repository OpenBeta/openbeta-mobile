package io.openbeta.features.featureflags

internal class FeatureFlagsNavigator(
  private val onGoBack: () -> Unit,
) {
  fun goBack() = onGoBack()
}
