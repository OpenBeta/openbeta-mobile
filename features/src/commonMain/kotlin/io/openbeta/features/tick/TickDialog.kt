package io.openbeta.features.tick

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.openbeta.data.climb.Type
import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.TickStyle
import io.openbeta.features.common.DatePickerDialog
import io.openbeta.features.common.MenuTextField
import io.openbeta.navigation.Dialog
import io.openbeta.util.common.date.monthDayYearFormat
import io.openbeta.util.common.date.toLocalDate
import kotlinx.collections.immutable.ImmutableList
import kotlinx.serialization.Serializable
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.tick_dialog_attempt_type_label
import openbeta.features.generated.resources.tick_dialog_date_label
import openbeta.features.generated.resources.tick_dialog_header
import openbeta.features.generated.resources.tick_dialog_notes_label
import openbeta.features.generated.resources.tick_dialog_style_label
import openbeta.features.generated.resources.tick_dialog_submit_button_label
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private val LocalActionHandler = compositionLocalOf<TickActionHandler> {
  object : TickActionHandler {}
}

@Serializable
data class TickDialog(
  val climbId: String,
  val climbName: String,
  val climbGrade: String?,
  val climbType: Type,
) : Dialog {

  @Composable
  override fun Content() {
    val viewModel = koinViewModel<TickViewModel> {
      val args = TickArgs(
        climbId = climbId,
        climbName = climbName,
        climbGrade = climbGrade,
        climbType = climbType,
      )
      parametersOf(args)
    }
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()

    CompositionLocalProvider(LocalActionHandler provides viewModel) {
      Dialog(onDismissRequest = viewModel::onDismiss) {
        TickDialogContent(viewState = viewState)
      }

      if (viewState.showingDatePicker) {
        DatePickerDialog(
          onDateSelected = viewModel::onDateSelected,
          onDismiss = viewModel::onDatePickerDismiss,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TickDialogContent(
  modifier: Modifier = Modifier,
  viewState: TickViewState,
) = ElevatedCard(
  modifier = modifier
    .wrapContentHeight()
    .fillMaxWidth(),
) {
  Column(
    modifier = Modifier.fillMaxWidth()
      .padding(16.dp),
    verticalArrangement = spacedBy(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Header()

    DateField(
      date = viewState.date,
      enabled = !viewState.loading,
    )

    StyleField(
      styles = viewState.styles,
      selectedStyle = viewState.selectedStyle,
      enabled = !viewState.loading,
    )

    AnimatedVisibility(viewState.attemptTypeVisible) {
      AttemptTypeField(
        selectedAttemptType = viewState.attemptType,
        enabled = !viewState.loading,
      )
    }

    NotesField(
      notes = viewState.notes,
      enabled = !viewState.loading,
    )

    SubmitButton(loading = viewState.loading)
  }
}

@Composable
private fun Header() = Text(
  text = stringResource(Res.string.tick_dialog_header),
  style = MaterialTheme.typography.headlineSmall,
)

@Composable
private fun DateField(
  date: Long,
  enabled: Boolean,
) {
  val actionHandler = LocalActionHandler.current
  val focusManager = LocalFocusManager.current
  OutlinedTextField(
    modifier = Modifier.fillMaxWidth()
      .onFocusChanged {
        if (!it.isFocused) return@onFocusChanged

        actionHandler.onDateClick()
        focusManager.clearFocus()
      },
    enabled = enabled,
    label = { Text(stringResource(Res.string.tick_dialog_date_label)) },
    value = date.toLocalDate().monthDayYearFormat(),
    singleLine = true,
    onValueChange = { },
  )
}

@Composable
private fun StyleField(
  styles: ImmutableList<TickStyle>,
  selectedStyle: TickStyle?,
  enabled: Boolean,
) {
  val actionHandler = LocalActionHandler.current
  MenuTextField(
    modifier = Modifier.fillMaxWidth(),
    label = { Text(stringResource(Res.string.tick_dialog_style_label)) },
    enabled = enabled,
    options = styles.map { stringResource(it.displayName) },
    selectedIndex = selectedStyle?.let { styles.indexOf(it) },
    onSelectedIndexChange = { actionHandler.onStyleChange(styles[it]) },
  )
}

@Composable
private fun AttemptTypeField(
  selectedAttemptType: AttemptType?,
  enabled: Boolean,
) {
  val actionHandler = LocalActionHandler.current
  MenuTextField(
    modifier = Modifier.fillMaxWidth(),
    label = { Text(stringResource(Res.string.tick_dialog_attempt_type_label)) },
    enabled = enabled,
    options = AttemptType.entries
      .map { stringResource(it.displayName) },
    selectedIndex = selectedAttemptType?.ordinal,
    onSelectedIndexChange = { actionHandler.onAttemptTypeChange(AttemptType.entries[it]) },
  )
}

@Composable
private fun NotesField(
  notes: String,
  enabled: Boolean,
) {
  val actionHandler = LocalActionHandler.current

  OutlinedTextField(
    modifier = Modifier.fillMaxWidth()
      .height(150.dp),
    enabled = enabled,
    value = notes,
    onValueChange = { actionHandler.onNotesChange(it) },
    label = { Text(stringResource(Res.string.tick_dialog_notes_label)) },
  )
}

@Composable
private fun SubmitButton(loading: Boolean) {
  val keyboardController = LocalSoftwareKeyboardController.current
  val actionHandler = LocalActionHandler.current
  Button(
    modifier = Modifier.fillMaxWidth(),
    onClick = {
      keyboardController?.hide()
      actionHandler.onSaveClick()
    },
  ) {
    if (loading) {
      CircularProgressIndicator(
        strokeWidth = 2.dp,
        color = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.size(ButtonDefaults.IconSize),
      )
    } else {
      Text(stringResource(Res.string.tick_dialog_submit_button_label))
    }
  }
}
