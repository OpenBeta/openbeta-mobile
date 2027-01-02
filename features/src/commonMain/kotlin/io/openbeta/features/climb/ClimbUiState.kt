package io.openbeta.features.climb

import androidx.compose.runtime.Immutable
import androidx.paging.PagingData
import io.openbeta.data.climb.Climb
import io.openbeta.data.media.Image
import io.openbeta.data.settings.LengthUnit
import io.openbeta.ui.common.uimodel.UiState
import kotlinx.coroutines.flow.Flow

internal data class ClimbUiState(
  val name: String,
  val path: List<String>,
  val content: ClimbContent,
  val images: Flow<PagingData<Image>>,
  val lengthUnit: LengthUnit,
  val isUserLoggedIn: Boolean,
  val canEdit: Boolean,
  val canEditDetails: Boolean,
  val canAddImage: Boolean,
  val canRate: Boolean,
  val userRating: Int?,
  val ratingDialog: RatingDialogState? = null,
  val onAction: (ClimbUiAction) -> Unit,
) : UiState

internal data class RatingDialogState(val stars: Int?)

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
