package io.openbeta.features.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType.Companion.PrimaryNotEditable
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

@Composable
internal fun MenuTextField(
  label: @Composable (() -> Unit),
  options: List<String>,
  selectedIndex: Int?,
  onSelectedIndexChange: (Int) -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  var expanded by remember { mutableStateOf(false) }

  ExposedDropdownMenuBox(
    modifier = modifier,
    expanded = expanded,
    onExpandedChange = { expanded = it },
  ) {
    OutlinedTextField(
      modifier = Modifier.fillMaxWidth()
        .menuAnchor(PrimaryNotEditable),
      value = selectedIndex?.let { options[it] }.orEmpty(),
      onValueChange = { },
      readOnly = true,
      enabled = enabled,
      label = label,
      trailingIcon = {
        ExposedDropdownMenuDefaults.TrailingIcon(
          expanded = expanded,
        )
      },
      singleLine = true,
    )
    ExposedDropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
    ) {
      options.forEach { option ->
        DropdownMenuItem(
          onClick = {
            expanded = false
            onSelectedIndexChange(options.indexOf(option))
          },
          text = { Text(option) },
        )
      }
    }
  }
}
