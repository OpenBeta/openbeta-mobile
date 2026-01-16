package io.openbeta.features.profile

import io.openbeta.data.media.Image

internal sealed interface ProfileUiAction {

  data object BackClick : ProfileUiAction

  data object ShareClick : ProfileUiAction

  data class ImageClick(val index: Int) : ProfileUiAction

  data class ImageTagClick(val tag: Image.Tag) : ProfileUiAction

  data object ShowAllImagesClick : ProfileUiAction

  data object ViewLogbookClick : ProfileUiAction

  data object SignOutClick : ProfileUiAction

  data object RetryClick : ProfileUiAction
}
