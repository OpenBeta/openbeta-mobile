package io.openbeta.features.downloads

import io.openbeta.data.area.DownloadedArea
import io.openbeta.ui.common.uimodel.UiState

internal data class DownloadsUiState(
  val content: DownloadsContent,
  val onAction: (DownloadsUiAction) -> Unit,
) : UiState

internal sealed interface DownloadsContent {

  data object Loading : DownloadsContent

  data class Loaded(
    val areas: List<DownloadedArea> = emptyList(),
    val refreshingAreaIds: Set<String> = emptySet(),
    val areaPendingDelete: DownloadedArea? = null,
  ) : DownloadsContent

  data object Error : DownloadsContent
}
