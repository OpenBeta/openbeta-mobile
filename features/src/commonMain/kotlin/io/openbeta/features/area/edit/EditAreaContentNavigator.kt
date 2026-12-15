package io.openbeta.features.area.edit

internal class EditAreaContentNavigator(
  private val onGoBack: () -> Unit,
) {
  fun goBack() = onGoBack()
}
