package io.openbeta.features.downloads

import io.openbeta.data.area.DownloadedArea
import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface DownloadsUiAction : UiAction {

  data object BackClick : DownloadsUiAction

  data class AreaClick(val area: DownloadedArea) : DownloadsUiAction

  data class RefreshClick(val area: DownloadedArea) : DownloadsUiAction

  data class DeleteArea(val area: DownloadedArea) : DownloadsUiAction

  data object DeleteDialogDismissClick : DownloadsUiAction

  data object DeleteDialogConfirmClick : DownloadsUiAction

  data object RetryClick : DownloadsUiAction
}
