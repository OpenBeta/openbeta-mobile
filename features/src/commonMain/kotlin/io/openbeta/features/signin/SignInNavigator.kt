package io.openbeta.features.signin

internal class SignInNavigator(
  private val onGoBack: () -> Unit,
) {
  fun goBack() = onGoBack()
}
