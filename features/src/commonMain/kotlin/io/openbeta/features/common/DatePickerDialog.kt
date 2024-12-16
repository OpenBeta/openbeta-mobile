package io.openbeta.features.common

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.openbeta.util.common.date.currentZoneOffsetMillis
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_cancel_button_label
import openbeta.features.generated.resources.common_ok_button_label
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DatePickerDialog(
  initialSelectedDate: Long,
  onDateSelected: (Long) -> Unit,
  onDismiss: () -> Unit,
) {
  val zoneOffset = remember { currentZoneOffsetMillis() }
  val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialSelectedDate + zoneOffset)

  DatePickerDialog(
    onDismissRequest = onDismiss,
    confirmButton = {
      TextButton(
        onClick = {
          datePickerState.selectedDateMillis?.let { onDateSelected(it - zoneOffset) }
          onDismiss()
        },
      ) {
        Text(stringResource(Res.string.common_ok_button_label))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(stringResource(Res.string.common_cancel_button_label))
      }
    },
  ) {
    DatePicker(state = datePickerState)
  }
}
