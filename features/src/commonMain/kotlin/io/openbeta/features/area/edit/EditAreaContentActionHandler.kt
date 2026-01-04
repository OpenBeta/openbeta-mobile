package io.openbeta.features.area.edit

import androidx.compose.ui.text.input.TextFieldValue

internal interface EditAreaContentActionHandler {

  fun onContentChange(content: TextFieldValue) = Unit

  fun onCloseClick() = Unit

  fun onSaveClick() = Unit
}
