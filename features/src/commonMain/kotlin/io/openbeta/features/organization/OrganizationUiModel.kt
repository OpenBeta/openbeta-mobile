package io.openbeta.features.organization

import androidx.compose.runtime.Composable
import com.github.michaelbull.result.onErr
import io.openbeta.features.organization.OrganizationUiAction.DismissRequest
import io.openbeta.features.organization.OrganizationUiAction.FacebookClick
import io.openbeta.features.organization.OrganizationUiAction.InstagramClick
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.ui.common.web.WebLauncher
import io.openbeta.util.common.log.log
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import org.jetbrains.compose.resources.getString

internal class OrganizationUiModel(
  private val navKey: OrganizationNavKey,
  private val navigator: OrganizationNavigator,
  private val webLauncher: WebLauncher,
  private val snackbarManager: SnackbarManager,
) : UiModel<OrganizationUiState> {

  @Composable
  override fun produceState(): OrganizationUiState {
    val scope = retainCoroutineScope()

    return OrganizationUiState(
      name = navKey.name,
      websiteUrl = navKey.websiteUrl,
      description = navKey.description,
      facebookUrl = navKey.facebookUrl,
      instagramUrl = navKey.instagramUrl,
      onAction = { action -> scope.launch { onAction(action) } },
    )
  }

  private suspend fun onAction(action: OrganizationUiAction) {
    log.i { "Ui Action: $action" }

    when (action) {
      DismissRequest -> navigator.goBack()
      FacebookClick -> openUrl(requireNotNull(navKey.facebookUrl))
      InstagramClick -> openUrl(requireNotNull(navKey.instagramUrl))
    }
  }

  private suspend fun openUrl(url: String) {
    webLauncher.openUrl(url)
      .onErr { showErrorSnackbar() }
  }

  private suspend fun showErrorSnackbar() {
    snackbarManager.showSnackbar(getString(Res.string.common_generic_error_message))
  }
}
