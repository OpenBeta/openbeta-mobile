package io.openbeta.features.about

import io.openbeta.ui.common.uimodel.UiState

internal data class AboutUiState(
  val onAction: (AboutUiAction) -> Unit,
) : UiState
