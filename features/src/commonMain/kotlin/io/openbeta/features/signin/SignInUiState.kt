package io.openbeta.features.signin

import androidx.compose.foundation.text.input.TextFieldState
import io.openbeta.ui.common.uimodel.UiState

internal data class SignInUiState(
  val emailState: TextFieldState,
  val passwordState: TextFieldState,
  val error: String,
  val showPassword: Boolean,
  val signInButtonEnabled: Boolean,
  val loading: Boolean,
  val onAction: (SignInUiAction) -> Unit,
) : UiState
