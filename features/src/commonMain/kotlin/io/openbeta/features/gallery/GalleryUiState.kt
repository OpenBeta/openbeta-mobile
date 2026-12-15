package io.openbeta.features.gallery

import androidx.paging.compose.LazyPagingItems
import io.openbeta.data.media.Image
import io.openbeta.ui.common.uimodel.UiState

internal data class GalleryUiState(
  val addImageButtonVisible: Boolean,
  val images: LazyPagingItems<Image>,
  val onAction: (GalleryUiAction) -> Unit,
) : UiState
