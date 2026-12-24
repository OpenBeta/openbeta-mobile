package io.openbeta.features.imageviewer

import androidx.paging.PagingData
import io.openbeta.data.media.Image
import io.openbeta.ui.common.uimodel.UiState
import kotlinx.coroutines.flow.Flow

internal data class ImageViewerUiState(
  val index: Int,
  val images: Flow<PagingData<Image>>,
  val uiVisible: Boolean,
  val tagsSheetTags: List<Image.Tag>?,
  val onAction: (ImageViewerUiAction) -> Unit,
) : UiState
