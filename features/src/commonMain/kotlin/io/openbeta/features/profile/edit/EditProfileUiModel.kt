package io.openbeta.features.profile.edit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import io.openbeta.data.user.UserRepository
import io.openbeta.data.user.validateUsername
import io.openbeta.features.profile.edit.EditProfileUiAction.CloseClick
import io.openbeta.features.profile.edit.EditProfileUiAction.DiscardConfirmClick
import io.openbeta.features.profile.edit.EditProfileUiAction.DiscardDismissClick
import io.openbeta.features.profile.edit.EditProfileUiAction.SaveClick
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.error.Error.UsernameError
import io.openbeta.util.common.log.log
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_network_error_message

internal class EditProfileUiModel(
  private val navKey: EditProfileNavKey,
  private val navigator: EditProfileNavigator,
  private val userRepository: UserRepository,
  private val snackbarManager: SnackbarManager,
) : UiModel<EditProfileUiState> {

  @Composable
  override fun produceState(): EditProfileUiState {
    val scope = retainCoroutineScope()
    val form = retain {
      EditProfileForm(
        savedName = navKey.name,
        savedUsername = navKey.username,
        savedBio = navKey.bio,
      )
    }
    var saving by retain { mutableStateOf(false) }
    var showingDiscardDialog by retain { mutableStateOf(false) }

    return EditProfileUiState(
      form = form,
      saving = saving,
      showingDiscardDialog = showingDiscardDialog,
      onAction = { action ->
        log.i { "Ui Action: $action" }

        when (action) {
          CloseClick -> if (form.hasChanges) showingDiscardDialog = true else navigator.goBack()
          DiscardConfirmClick -> {
            showingDiscardDialog = false
            navigator.goBack()
          }

          DiscardDismissClick -> showingDiscardDialog = false
          SaveClick -> {
            val usernameError = form.newUsername?.let { validateUsername(it) }
            when {
              !form.hasChanges -> navigator.goBack()
              usernameError != null -> form.rejectUsername(usernameError)
              else -> scope.launch {
                saving = true
                save(form)
                saving = false
              }
            }
          }
        }
      },
    )
  }

  private suspend fun save(form: EditProfileForm) {
    userRepository.updateProfile(
      name = form.name,
      username = form.newUsername,
      bio = form.bio,
    )
      .onOk { navigator.goBack() }
      .onErr { error ->
        if (error is UsernameError) form.rejectUsername(error) else showErrorSnackbar(error)
      }
  }

  private suspend fun showErrorSnackbar(error: Error) {
    val messageRes = if (error is Error.Network) {
      Res.string.common_network_error_message
    } else {
      Res.string.common_generic_error_message
    }
    snackbarManager.showSnackbar(messageRes)
  }
}
