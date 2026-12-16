package io.openbeta.features.area

import io.openbeta.data.area.Area
import io.openbeta.data.media.Image
import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface AreaUiAction : UiAction {
  data object BackClick : AreaUiAction

  data object HomeClick : AreaUiAction

  data class PathSectionClick(val pathSection: String) : AreaUiAction

  data object LocationClick : AreaUiAction

  data object ViewOnMapClick : AreaUiAction

  data object BookmarkClick : AreaUiAction

  data object DownloadClick : AreaUiAction

  data object DownloadDialogDismissClick : AreaUiAction

  data class DownloadImagesCheckedChange(val checked: Boolean) : AreaUiAction

  data object DownloadDialogConfirmClick : AreaUiAction

  data object ShareClick : AreaUiAction

  data class OrganizationClick(val organization: Area.Organization) : AreaUiAction

  data object FilterClimbsClick : AreaUiAction

  data class ClimbClick(val id: String) : AreaUiAction

  data class AreaClick(val id: String) : AreaUiAction

  data object ShowAllImagesClick : AreaUiAction

  data class ImageClick(val index: Int) : AreaUiAction

  data class ImageTagClick(val tag: Image.Tag) : AreaUiAction

  data object AddImageClick : AreaUiAction

  data object RetryClick : AreaUiAction

  data object LoadMoreImages : AreaUiAction

  data object EditDescriptionClick : AreaUiAction

  data object EditLocationClick : AreaUiAction
}
