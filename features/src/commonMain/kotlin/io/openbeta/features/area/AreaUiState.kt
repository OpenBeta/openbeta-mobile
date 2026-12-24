package io.openbeta.features.area

import androidx.compose.runtime.Immutable
import androidx.paging.PagingData
import io.openbeta.data.area.Area
import io.openbeta.data.media.Image
import io.openbeta.ui.common.uimodel.UiState
import kotlinx.coroutines.flow.Flow

internal data class AreaUiState(
  val name: String,
  val path: List<String>,
  val content: AreaContent,
  val images: Flow<PagingData<Image>>,
  val canEdit: Boolean,
  val canAddImage: Boolean,
  val onAction: (AreaUiAction) -> Unit,
) : UiState

internal sealed interface AreaContent {

  data object Loading : AreaContent

  @Immutable
  data class Loaded(
    val area: Area,
    // Climbs remaining after filtering
    val filteredClimbIds: List<String> = area.climbs.map { it.id },
    val isBookmarked: Boolean,
    val isDownloaded: Boolean = false,
    val downloadInProgress: Boolean = false,
    val isTooLargeToDownload: Boolean = false,
    val showDownloadDialog: Boolean = false,
    val downloadImagesChecked: Boolean = true,
  ) : AreaContent

  data object NetworkError : AreaContent

  data object UnknownError : AreaContent
}
