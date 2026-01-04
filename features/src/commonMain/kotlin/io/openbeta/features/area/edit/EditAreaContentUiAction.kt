package io.openbeta.features.area.edit

internal sealed interface EditAreaContentUiAction {

  object CloseClick : EditAreaContentUiAction

  object SaveClick : EditAreaContentUiAction
}
