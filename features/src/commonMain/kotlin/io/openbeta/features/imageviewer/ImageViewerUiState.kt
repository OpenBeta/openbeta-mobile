package io.openbeta.features.imageviewer

import androidx.paging.compose.LazyPagingItems
import io.openbeta.data.media.Image
import io.openbeta.ui.common.uimodel.UiState

internal data class ImageViewerUiState(
  val index: Int,
  val images: LazyPagingItems<Image>,
  val uiVisible: Boolean,
  val tagsSheetTags: List<Image.Tag>?,
  val onAction: (ImageViewerUiAction) -> Unit,
) : UiState
