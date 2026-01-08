package io.openbeta.features.climb.edit

internal sealed interface EditClimbContentUiAction {
  data object CloseClick : EditClimbContentUiAction

  data object SaveClick : EditClimbContentUiAction
}
