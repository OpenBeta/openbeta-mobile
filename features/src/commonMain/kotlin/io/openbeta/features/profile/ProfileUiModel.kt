package io.openbeta.features.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.cachedIn
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.github.michaelbull.result.fold
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import io.openbeta.data.auth.AuthenticationService
import io.openbeta.data.media.Image
import io.openbeta.data.user.User
import io.openbeta.data.user.UserRepository
import io.openbeta.features.profile.ProfileUiAction.BackClick
import io.openbeta.features.profile.ProfileUiAction.ImageClick
import io.openbeta.features.profile.ProfileUiAction.ImageTagClick
import io.openbeta.features.profile.ProfileUiAction.RetryClick
import io.openbeta.features.profile.ProfileUiAction.ShareClick
import io.openbeta.features.profile.ProfileUiAction.ShowAllImagesClick
import io.openbeta.features.profile.ProfileUiAction.SignOutClick
import io.openbeta.features.profile.ProfileUiAction.ViewLogbookClick
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.share.ShareLauncher
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.collectAsRetainedStateWithLifecycle
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_urls_open_beta_user
import org.jetbrains.compose.resources.getString
import io.openbeta.features.imageviewer.Source as ImageViewerSource

internal class ProfileUiModel(
  private val navKey: ProfileNavKey,
  private val navigator: ProfileNavigator,
  private val userRepository: UserRepository,
  private val authenticationService: AuthenticationService,
  private val snackbarManager: SnackbarManager,
  private val shareLauncher: ShareLauncher,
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
      flow<ErrorOr<User>?> { emit(userRepository.getUserWithId(navKey.userId)) }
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
      content = content,
      images = images(scope),
      onAction = { action ->
        log.i { "Ui Action: $action" }
        when (action) {
          BackClick -> navigator.goBack()
          ShareClick -> user?.let { scope.launch { share(it) } }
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
  private fun images(scope: CoroutineScope): LazyPagingItems<Image> = retain {
    userRepository.getUserImagesPaginated(navKey.userId)
      .cachedIn(scope)
  }.collectAsLazyPagingItems()

  private suspend fun share(user: User) {
    val url = getString(
      resource = Res.string.common_urls_open_beta_user,
      formatArgs = arrayOf(user.id),
    )
    shareLauncher.launchShareMenu(url)
      .onErr { showErrorSnackbar() }
  }

  private fun goToImageTag(tag: Image.Tag) {
    if (tag.type == Image.Tag.Type.Area) {
      navigator.goToArea(
        id = tag.targetId,
        name = tag.name,
        // Tags do not have path data right now
        path = emptyList(),
      )
    } else {
      navigator.goToClimb(
        id = tag.targetId,
        name = tag.name,
        // Tags do not have path data right now
        path = emptyList(),
      )
    }
  }

  private suspend fun signOut() {
    authenticationService.signOut()
      .onOk { navigator.goBack() }
      .onErr { showErrorSnackbar() }
  }

  private suspend fun showErrorSnackbar() {
    snackbarManager.showSnackbar(getString(Res.string.common_generic_error_message))
  }
}
