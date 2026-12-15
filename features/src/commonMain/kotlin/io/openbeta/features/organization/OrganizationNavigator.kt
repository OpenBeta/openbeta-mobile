package io.openbeta.features.organization

internal class OrganizationNavigator(
  private val onGoBack: () -> Unit,
) {
  fun goBack() = onGoBack()
}
