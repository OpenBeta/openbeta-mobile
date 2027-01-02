package io.openbeta.features.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.github.michaelbull.result.fold
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import io.openbeta.data.auth.AuthenticationService
import io.openbeta.data.media.Image
import io.openbeta.data.media.ImageUploadService
import io.openbeta.data.user.UserRepository
import io.openbeta.features.profile.ProfileUiAction.BackClick
import io.openbeta.features.profile.ProfileUiAction.EditProfileClick
import io.openbeta.features.profile.ProfileUiAction.EditProfileImageClick
import io.openbeta.features.profile.ProfileUiAction.ImageClick
import io.openbeta.features.profile.ProfileUiAction.ImageTagClick
import io.openbeta.features.profile.ProfileUiAction.RetryClick
import io.openbeta.features.profile.ProfileUiAction.ShareClick
import io.openbeta.features.profile.ProfileUiAction.ShowAllImagesClick
import io.openbeta.features.profile.ProfileUiAction.SignOutClick
import io.openbeta.features.profile.ProfileUiAction.ViewLogbookClick
import io.openbeta.file.FilePickerController
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.share.ShareLauncher
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.collectAsRetainedStateWithLifecycle
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import io.openbeta.features.imageviewer.Source as ImageViewerSource

private const val USER_URL = "https://openbeta.io/u"

@Suppress("detekt:LongParameterList")
internal class ProfileUiModel(
  private val navKey: ProfileNavKey,
  private val navigator: ProfileNavigator,
  private val userRepository: UserRepository,
  private val authenticationService: AuthenticationService,
  private val snackbarManager: SnackbarManager,
  private val shareLauncher: ShareLauncher,
  private val imageUploadService: ImageUploadService,
  private val filePickerController: FilePickerController,
) : UiModel<ProfileUiState> {

  init {
    check(navKey.userId.isNotEmpty()) { "User ID cannot be empty" }
  }

  @Suppress("detekt:CyclomaticComplexMethod")
  @Composable
  override fun produceState(): ProfileUiState {
    val scope = retainCoroutineScope()
    val currentUser by userRepository.currentlyLoggedInUser.collectAsStateWithLifecycle()
    var retryCount by retain { mutableIntStateOf(0) }
    val userResult by collectAsRetainedStateWithLifecycle(
      retryCount,
      initialValue = null,
    ) {
      userRepository.getUserWithId(navKey.userId)
    }

    val content = userResult?.fold(
      success = { user ->
        ProfileContent.Loaded(
          user = user,
          isCurrentUser = currentUser?.id == user.id,
        )
      },
      failure = { error -> if (error is Error.Network) ProfileContent.NetworkError else ProfileContent.UnknownError },
    ) ?: ProfileContent.Loading

    val user = (content as? ProfileContent.Loaded)?.user
    return ProfileUiState(
      name = user?.name ?: navKey.name,
      username = user?.username ?: navKey.username,
      profileImage = if (user != null) user.profileImage else navKey.profileImage,
      content = content,
      images = images(scope),
      onAction = { action ->
        log.i { "Ui Action: $action" }
        when (action) {
          BackClick -> navigator.goBack()
          ShareClick -> scope.launch { share() }
          EditProfileClick -> if (user != null) {
            navigator.goToEditProfile(
              name = user.name,
              username = user.username,
              bio = user.bio,
            )
          }

          EditProfileImageClick -> scope.launch { editProfileImage() }
          is ImageClick -> if (user != null) {
            navigator.goToImageViewer(
              id = user.id,
              source = ImageViewerSource.User.name,
              index = action.index,
            )
          }

          is ImageTagClick -> goToImageTag(action.tag)
          ShowAllImagesClick -> user?.let { navigator.goToGallery(it.id) }
          ViewLogbookClick -> user?.let { navigator.goToLogbook(it.id) }
          SignOutClick -> scope.launch { signOut() }
          RetryClick -> retryCount++
        }
      },
    )
  }

  @Composable
  private fun images(scope: CoroutineScope): Flow<PagingData<Image>> = retain {
    userRepository.getUserImagesPaginated(navKey.userId)
      .cachedIn(scope)
  }

  private suspend fun editProfileImage() {
    filePickerController.pickImage()?.let { source -> imageUploadService.uploadProfileImage(source) }
  }

  private suspend fun share() {
    shareLauncher.launchShareMenu("$USER_URL/${navKey.userId}")
      .onErr { showErrorSnackbar() }
  }

  private fun goToImageTag(tag: Image.Tag) {
    if (tag.type == Image.Tag.Type.Area) {
      navigator.goToArea(
        id = tag.targetId,
        name = tag.name,
        path = tag.path,
      )
    } else {
      navigator.goToClimb(
        id = tag.targetId,
        name = tag.name,
        path = tag.path,
      )
    }
  }

  private suspend fun signOut() {
    authenticationService.signOut()
      .onOk { navigator.goBack() }
      .onErr { showErrorSnackbar() }
  }

  private suspend fun showErrorSnackbar() {
    snackbarManager.showSnackbar(Res.string.common_generic_error_message)
  }
}
