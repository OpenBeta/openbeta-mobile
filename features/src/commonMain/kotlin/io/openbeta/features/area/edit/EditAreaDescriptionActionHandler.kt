package io.openbeta.features.area.edit

import androidx.compose.ui.text.input.TextFieldValue

internal interface EditAreaDescriptionActionHandler {

  fun onDescriptionChange(description: TextFieldValue) = Unit

  fun onCloseClick() = Unit

  fun onSaveClick() = Unit
}
