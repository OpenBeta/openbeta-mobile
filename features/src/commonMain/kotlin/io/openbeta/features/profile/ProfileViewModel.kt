package io.openbeta.features.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import io.openbeta.data.auth.AuthenticationService
import io.openbeta.data.user.User
import io.openbeta.data.user.UserRepository
import io.openbeta.features.profile.ProfileUiAction.BackClick
import io.openbeta.features.profile.ProfileUiAction.RetryClick
import io.openbeta.features.profile.ProfileUiAction.SignOutClick
import io.openbeta.navigation.Navigator
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import org.jetbrains.compose.resources.getString

internal class ProfileViewModel(
  private val userId: String,
  private val userRepository: UserRepository,
  private val authenticationService: AuthenticationService,
  private val navigator: Navigator,
  private val snackbarManager: SnackbarManager,
) : ViewModel() {

  private val _viewState = MutableStateFlow<ProfileViewState>(ProfileViewState.Loading)
  val viewState = _viewState.asStateFlow()

  private val currentUser: User?
    get() = userRepository.currentlyLoggedInUser.value

  val images = userRepository.getUserImagesPaginated(userId)
    .cachedIn(viewModelScope)

  init {
    check(userId.isNotEmpty()) { "User ID cannot be empty" }

    fetchUser()
  }

  private fun fetchUser() = viewModelScope.launch {
    userRepository.getUserWithId(userId)
      .onSuccess(::onFetchUserSuccess)
      .onFailure(::onFetchUserFailure)
  }

  private fun onFetchUserSuccess(user: User) = _viewState.update {
    ProfileViewState.Content(
      user = user,
      // If this is the currently signed-in user profile, we can allow for editing.
      isCurrentUser = currentUser?.id == user.id,
    )
  }

  private fun onFetchUserFailure(error: Error) = _viewState.update {
    if (error is Error.Network) ProfileViewState.NetworkError else ProfileViewState.UnknownError
  }

  fun onUiAction(action: ProfileUiAction) = when (action) {
    BackClick -> onBackClick()
    SignOutClick -> onSignOutClick()
    RetryClick -> onRetryClick()
  }

  private fun onBackClick() = viewModelScope.launch {
    navigator.popBackStack()
  }

  private fun onSignOutClick() = viewModelScope.launch {
    authenticationService.signOut()
      .onSuccess { onSignOutSuccess() }
      .onFailure { onSignOutFailure() }
  }

  private suspend fun onSignOutSuccess() {
    navigator.popBackStack()
  }

  private suspend fun onSignOutFailure() {
    snackbarManager.showSnackbar(getString(Res.string.common_generic_error_message))
  }

  private fun onRetryClick() {
    _viewState.update { ProfileViewState.Loading }
    fetchUser()
  }
}
