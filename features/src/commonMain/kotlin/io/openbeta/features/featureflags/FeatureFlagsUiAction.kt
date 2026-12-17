package io.openbeta.features.featureflags

import io.openbeta.featureflags.FeatureFlag
import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface FeatureFlagsUiAction : UiAction {
  data object BackClick : FeatureFlagsUiAction

  data class FeatureFlagCheckChange(
    val featureFlag: FeatureFlag,
    val enabled: Boolean,
  ) : FeatureFlagsUiAction
}
