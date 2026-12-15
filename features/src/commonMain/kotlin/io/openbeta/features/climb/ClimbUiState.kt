package io.openbeta.features.climb

import androidx.compose.runtime.Immutable
import androidx.paging.compose.LazyPagingItems
import io.openbeta.data.climb.Climb
import io.openbeta.data.media.Image
import io.openbeta.ui.common.uimodel.UiState

internal data class ClimbUiState(
  val name: String,
  val path: List<String>,
  val content: ClimbContent,
  val images: LazyPagingItems<Image>,
  val isUserLoggedIn: Boolean,
  val canEdit: Boolean,
  val canAddImage: Boolean,
  val onAction: (ClimbUiAction) -> Unit,
) : UiState

internal sealed interface ClimbContent {

  data object Loading : ClimbContent

  @Immutable
  data class Loaded(
    val climb: Climb,
    val isBookmarked: Boolean,
  ) : ClimbContent

  data object NetworkError : ClimbContent

  data object UnknownError : ClimbContent
}
