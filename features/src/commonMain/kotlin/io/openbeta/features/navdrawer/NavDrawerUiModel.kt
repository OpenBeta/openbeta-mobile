package io.openbeta.features.navdrawer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.michaelbull.result.onErr
import io.openbeta.data.featureflag.FeatureFlagRepository
import io.openbeta.data.user.UserRepository
import io.openbeta.featureflags.FeatureFlag
import io.openbeta.features.navdrawer.NavDrawerUiAction.AboutClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.BookmarksClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.DownloadsClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.FeatureFlagsClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.FeedbackClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.ForumsClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.LogBookClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.ProfileClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.RateAppClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.SettingsClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.SignInClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.VersionClick
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.appstore.AppStoreLauncher
import io.openbeta.ui.common.email.EmailLauncher
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.ui.common.web.WebLauncher
import io.openbeta.util.common.log.log
import io.openbeta.util.common.version.VersionProvider
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_feedback_email
import openbeta.features.generated.resources.common_feedback_email_subject
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_urls_open_beta_forums
import org.jetbrains.compose.resources.getString

private const val FEATURE_FLAGS_VERSION_CLICK_COUNT = 7

@Suppress("detekt:LongParameterList")
internal class NavDrawerUiModel(
  private val navigator: NavDrawerNavigator,
  private val userRepository: UserRepository,
  private val webLauncher: WebLauncher,
  private val appStoreLauncher: AppStoreLauncher,
  private val emailLauncher: EmailLauncher,
  private val snackbarManager: SnackbarManager,
  private val versionProvider: VersionProvider,
  private val featureFlagRepository: FeatureFlagRepository,
) : UiModel<NavDrawerUiState> {

  @Composable
  override fun produceState(): NavDrawerUiState {
    val scope = retainCoroutineScope()
    val user by userRepository.currentlyLoggedInUser.collectAsStateWithLifecycle()
    val featureFlagsUnlocked by featureFlagRepository.featureFlagsUnlocked.collectAsStateWithLifecycle()
    var versionClickCount by retain { mutableIntStateOf(0) }

    return NavDrawerUiState(
      user = user,
      version = versionProvider.version,
      showDownloads = featureFlagRepository.isFlagEnabled(FeatureFlag.AreaDownload),
      showFeatureFlags = featureFlagsUnlocked,
      onAction = { action ->
        log.i { "Ui Action: $action" }
        when (action) {
          AboutClick -> navigator.goToAbout()
          BookmarksClick -> navigator.goToBookmarks()
          DownloadsClick -> navigator.goToDownloads()
          FeedbackClick -> scope.launch { openFeedbackEmail() }
          ForumsClick -> scope.launch { openForums() }
          LogBookClick -> navigator.goToLogbook(checkNotNull(user).id)
          ProfileClick -> navigator.goToProfile(checkNotNull(user).id)
          RateAppClick -> scope.launch { appStoreLauncher.launchAppStore() }
          SettingsClick -> navigator.goToSettings()
          SignInClick -> navigator.goToSignIn()
          VersionClick -> {
            versionClickCount++
            if (versionClickCount == FEATURE_FLAGS_VERSION_CLICK_COUNT) {
              versionClickCount = 0
              scope.launch { unlockFeatureFlags() }
            }
          }

          FeatureFlagsClick -> navigator.goToFeatureFlags()
        }
      },
    )
  }

  private suspend fun openForums() {
    val forumsUrl = getString(Res.string.common_urls_open_beta_forums)
    webLauncher.openUrl(forumsUrl)
      .onErr { showErrorSnackbar() }
  }

  private suspend fun openFeedbackEmail() {
    emailLauncher.launchEmailClient(
      recipient = getString(Res.string.common_feedback_email),
      subject = getString(Res.string.common_feedback_email_subject),
    ).onErr { showErrorSnackbar() }
  }

  private suspend fun unlockFeatureFlags() {
    featureFlagRepository.unlockFeatureFlags()
      .onErr {
        log.e { "Failed to unlock feature flags" }
        showErrorSnackbar()
      }
  }

  private suspend fun showErrorSnackbar() {
    snackbarManager.showSnackbar(getString(Res.string.common_generic_error_message))
  }
}
