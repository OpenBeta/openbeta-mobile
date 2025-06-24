package io.openbeta.features.tick

import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.TickStyle

internal interface TickActionHandler {

  fun onStyleChange(style: TickStyle) = Unit

  fun onAttemptTypeChange(type: AttemptType) = Unit

  fun onNotesChange(notes: String) = Unit

  fun onDateClick() = Unit

  fun onDateSelected(date: Long) = Unit

  fun onDatePickerDismiss() = Unit

  fun onCloseClick() = Unit

  fun onSaveClick() = Unit
}
