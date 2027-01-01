package io.openbeta.features.profile.edit

internal class EditProfileNavigator(
  private val onGoBack: () -> Unit,
) {
  fun goBack() = onGoBack()
}
