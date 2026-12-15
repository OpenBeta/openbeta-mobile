package io.openbeta.features.organization

import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface OrganizationUiAction : UiAction {
  data object DismissRequest : OrganizationUiAction

  data object FacebookClick : OrganizationUiAction

  data object InstagramClick : OrganizationUiAction
}
