package io.openbeta.features.featureflags

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.michaelbull.result.onErr
import io.openbeta.data.featureflag.FeatureFlagRepository
import io.openbeta.featureflags.FeatureFlag
import io.openbeta.features.featureflags.FeatureFlagsUiAction.BackClick
import io.openbeta.features.featureflags.FeatureFlagsUiAction.FeatureFlagCheckChange
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.log.log
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import org.jetbrains.compose.resources.getString

internal class FeatureFlagsUiModel(
  private val navigator: FeatureFlagsNavigator,
  private val featureFlagRepository: FeatureFlagRepository,
  private val snackbarManager: SnackbarManager,
) : UiModel<FeatureFlagsUiState> {

  @Composable
  override fun produceState(): FeatureFlagsUiState {
    val scope = retainCoroutineScope()
    val featureFlags by featureFlagRepository.featureFlags.collectAsStateWithLifecycle()

    return FeatureFlagsUiState(
      featureFlags = featureFlags,
      onAction = { action ->
        log.i { "Ui Action: $action" }
        when (action) {
          BackClick -> navigator.goBack()
          is FeatureFlagCheckChange -> scope.launch {
            if (action.enabled) {
              enable(action.featureFlag)
            } else {
              disable(action.featureFlag)
            }
          }
        }
      },
    )
  }

  private suspend fun enable(featureFlag: FeatureFlag) {
    featureFlagRepository.enable(featureFlag)
      .onErr {
        log.e { "Failed to enable feature flag $featureFlag" }
        showErrorSnackbar()
      }
  }

  private suspend fun disable(featureFlag: FeatureFlag) {
    featureFlagRepository.disable(featureFlag)
      .onErr {
        log.e { "Failed to disable feature flag $featureFlag" }
        showErrorSnackbar()
      }
  }

  private suspend fun showErrorSnackbar() {
    snackbarManager.showSnackbar(getString(Res.string.common_generic_error_message))
  }
}
