package io.openbeta.features.profile

import io.openbeta.data.user.User

internal sealed interface ProfileViewState {

  data object Loading : ProfileViewState

  data class Content(
    val user: User,
    val isCurrentUser: Boolean,
  ) : ProfileViewState

  data object NetworkError : ProfileViewState

  data object UnknownError : ProfileViewState
}
