package io.openbeta.features.navdrawer

import io.openbeta.data.user.User
import io.openbeta.ui.common.uimodel.UiState

internal data class NavDrawerUiState(
  val user: User?,
  val version: String,
  val showDownloads: Boolean,
  val showFeatureFlags: Boolean,
  val onAction: (NavDrawerUiAction) -> Unit,
) : UiState
