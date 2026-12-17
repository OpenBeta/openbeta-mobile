package io.openbeta.features.featureflags

import io.openbeta.featureflags.FeatureFlag
import io.openbeta.ui.common.uimodel.UiState

internal data class FeatureFlagsUiState(
  val featureFlags: Map<FeatureFlag, Boolean>,
  val onAction: (FeatureFlagsUiAction) -> Unit,
) : UiState
