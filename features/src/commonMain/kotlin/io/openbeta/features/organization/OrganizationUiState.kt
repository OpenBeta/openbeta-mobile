package io.openbeta.features.organization

import io.openbeta.ui.common.uimodel.UiState

internal data class OrganizationUiState(
  val name: String,
  val websiteUrl: String?,
  val description: String?,
  val facebookUrl: String?,
  val instagramUrl: String?,
  val onAction: (OrganizationUiAction) -> Unit,
) : UiState
