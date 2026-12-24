package io.openbeta.features.gallery

import androidx.paging.PagingData
import io.openbeta.data.media.Image
import io.openbeta.ui.common.uimodel.UiState
import kotlinx.coroutines.flow.Flow

internal data class GalleryUiState(
  val addImageButtonVisible: Boolean,
  val images: Flow<PagingData<Image>>,
  val onAction: (GalleryUiAction) -> Unit,
) : UiState
