package io.openbeta.features.profile.edit

import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface EditProfileUiAction : UiAction {
  data object CloseClick : EditProfileUiAction

  data object SaveClick : EditProfileUiAction

  data object DiscardConfirmClick : EditProfileUiAction

  data object DiscardDismissClick : EditProfileUiAction
}
