package io.openbeta.features.profile

import io.openbeta.data.media.Image
import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface ProfileUiAction : UiAction {

  data object BackClick : ProfileUiAction

  data object ShareClick : ProfileUiAction

  data object EditProfileClick : ProfileUiAction

  data object EditProfileImageClick : ProfileUiAction

  data class ImageClick(val index: Int) : ProfileUiAction

  data class ImageTagClick(val tag: Image.Tag) : ProfileUiAction

  data object ShowAllImagesClick : ProfileUiAction

  data object ViewLogbookClick : ProfileUiAction

  data object SignOutClick : ProfileUiAction

  data object RetryClick : ProfileUiAction
}
