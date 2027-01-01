package io.openbeta.features.profile

import androidx.paging.PagingData
import io.openbeta.data.media.Image
import io.openbeta.data.user.User
import io.openbeta.ui.common.uimodel.UiState
import kotlinx.coroutines.flow.Flow

internal data class ProfileUiState(
  val name: String,
  val username: String,
  val profileImage: String?,
  val content: ProfileContent,
  val images: Flow<PagingData<Image>>,
  val onAction: (ProfileUiAction) -> Unit,
) : UiState

internal sealed interface ProfileContent {

  data object Loading : ProfileContent

  data class Loaded(
    val user: User,
    val isCurrentUser: Boolean,
  ) : ProfileContent

  data object NetworkError : ProfileContent

  data object UnknownError : ProfileContent
}
