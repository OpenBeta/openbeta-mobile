package io.openbeta.features.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import io.openbeta.data.auth.AuthenticationService
import io.openbeta.data.media.Image
import io.openbeta.data.user.User
import io.openbeta.data.user.UserRepository
import io.openbeta.features.area.AreaScreen
import io.openbeta.features.climb.ClimbScreen
import io.openbeta.features.gallery.GalleryScreen
import io.openbeta.features.imageviewer.ImageViewerScreen
import io.openbeta.features.logbook.LogbookScreen
import io.openbeta.features.profile.ProfileUiAction.BackClick
import io.openbeta.features.profile.ProfileUiAction.ImageClick
import io.openbeta.features.profile.ProfileUiAction.ImageTagClick
import io.openbeta.features.profile.ProfileUiAction.RetryClick
import io.openbeta.features.profile.ProfileUiAction.ShareClick
import io.openbeta.features.profile.ProfileUiAction.ShowAllImagesClick
import io.openbeta.features.profile.ProfileUiAction.SignOutClick
import io.openbeta.features.profile.ProfileUiAction.ViewLogbookClick
import io.openbeta.navigation.Navigator
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.share.ShareLauncher
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_urls_open_beta_user
import org.jetbrains.compose.resources.getString
import io.openbeta.features.gallery.Source as GallerySource
import io.openbeta.features.imageviewer.Source as ImageViewerSource

internal class ProfileViewModel(
  private val userId: String,
  private val userRepository: UserRepository,
  private val authenticationService: AuthenticationService,
  private val navigator: Navigator,
  private val snackbarManager: SnackbarManager,
  private val shareLauncher: ShareLauncher,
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

  fun onUiAction(action: ProfileUiAction) {
    log.i { "Ui Action: $action" }
    when (action) {
      BackClick -> onBackClick()
      ShareClick -> onShareClick()
      is ImageClick -> onImageClick(action.index)
      is ImageTagClick -> onImageTagClick(action.tag)
      ShowAllImagesClick -> onShowAllImagesClick()
      ViewLogbookClick -> onViewLogbookClick()
      SignOutClick -> onSignOutClick()
      RetryClick -> onRetryClick()
    }
  }

  private fun onBackClick() = viewModelScope.launch {
    navigator.popBackStack()
  }

  private fun onShareClick() {
    val user = (viewState.value as? ProfileViewState.Content)?.user ?: return
    viewModelScope.launch {
      val url = getString(
        resource = Res.string.common_urls_open_beta_user,
        formatArgs = arrayOf(user.id),
      )
      shareLauncher.launchShareMenu(url)
        .onFailure { showErrorSnackbar() }
    }
  }

  private fun showErrorSnackbar() = viewModelScope.launch {
    snackbarManager.showSnackbar(getString(Res.string.common_generic_error_message))
  }

  private fun onImageClick(index: Int) {
    val user = (viewState.value as? ProfileViewState.Content)?.user ?: return
    val screen = ImageViewerScreen(
      id = user.id,
      source = ImageViewerSource.User.name,
      index = index,
    )
    viewModelScope.launch { navigator.navigate(screen) }
  }

  private fun onImageTagClick(tag: Image.Tag) {
    val screen = if (tag.type == Image.Tag.Type.Area) {
      AreaScreen(
        id = tag.targetId,
        name = tag.name,
        // Tags do not have path data right now
        path = emptyList(),
      )
    } else {
      ClimbScreen(
        id = tag.targetId,
        name = tag.name,
        // Tags do not have path data right now
        path = emptyList(),
      )
    }
    viewModelScope.launch { navigator.navigate(screen) }
  }

  private fun onViewLogbookClick() {
    val user = (viewState.value as? ProfileViewState.Content)?.user ?: return
    val logbookScreen = LogbookScreen(userId = user.id)
    viewModelScope.launch { navigator.navigate(logbookScreen) }
  }

  private fun onShowAllImagesClick() {
    val user = (viewState.value as? ProfileViewState.Content)?.user ?: return
    val galleryScreen = GalleryScreen(
      id = user.id,
      source = GallerySource.User.name,
    )
    viewModelScope.launch { navigator.navigate(galleryScreen) }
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
