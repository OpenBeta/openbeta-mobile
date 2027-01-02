package io.openbeta.features.climb

import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface ClimbUiAction : UiAction {
  data object BackClick : ClimbUiAction

  data class PathSectionClick(val pathSection: String) : ClimbUiAction

  data object LocationClick : ClimbUiAction

  data object EditClick : ClimbUiAction

  data object EditDescriptionClick : ClimbUiAction

  data object EditLocationClick : ClimbUiAction

  data object EditProtectionClick : ClimbUiAction

  data object ShowAllImagesClick : ClimbUiAction

  data object TickClick : ClimbUiAction

  data object ViewTicksClick : ClimbUiAction

  data object BookmarkClick : ClimbUiAction

  data object RateClick : ClimbUiAction

  data class RatingStarsChange(val stars: Int) : ClimbUiAction

  data object RatingSaveClick : ClimbUiAction

  data object RatingDialogDismiss : ClimbUiAction

  data object ShareClick : ClimbUiAction

  data class ImageClick(val index: Int) : ClimbUiAction

  data object AddImageClick : ClimbUiAction

  data object RetryClick : ClimbUiAction
}
