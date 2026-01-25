package io.openbeta.features.tick

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.TickStyle
import io.openbeta.features.common.DatePickerDialog
import io.openbeta.features.common.MenuTextField
import io.openbeta.navigation.Screen
import io.openbeta.util.common.date.monthDayYearFormat
import io.openbeta.util.common.date.toLocalDate
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.serialization.Serializable
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_save_button_label
import openbeta.features.generated.resources.tick_dialog_attempt_type_label
import openbeta.features.generated.resources.tick_dialog_date_label
import openbeta.features.generated.resources.tick_dialog_notes_label
import openbeta.features.generated.resources.tick_dialog_style_label
import openbeta.features.generated.resources.tick_dialog_title
import openbeta.features.generated.resources.tick_dialog_title_editing
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private val LocalActionHandler = compositionLocalOf<TickActionHandler> {
  object : TickActionHandler {}
}

@Serializable
data class TickDialog(
  val isEditing: Boolean,
  val tickId: String? = null,
  val date: Long,
  val climbId: String?,
  val climbName: String,
  val climbGrade: String?,
  val isBoulder: Boolean,
  val style: String? = null,
  val attemptType: String? = null,
  val notes: String = "",
) : Screen {

  @Composable
  override fun Content() {
    val viewModel = koinViewModel<TickViewModel> {
      val args = TickArgs(
        tickId = tickId,
        editing = isEditing,
        date = date,
        climbId = climbId,
        climbName = climbName,
        climbGrade = climbGrade,
        style = style?.let { TickStyle.valueOf(it) },
        attemptType = attemptType?.let { AttemptType.valueOf(it) },
        isBoulder = isBoulder,
        notes = notes,
      )
      parametersOf(args)
    }
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()

    CompositionLocalProvider(LocalActionHandler provides viewModel) {
      TickDialogContent(viewState = viewState)

      if (viewState.showingDatePicker) {
        DatePickerDialog(
          initialSelectedDate = date,
          onDateSelected = viewModel::onDateSelected,
          onDismiss = viewModel::onDatePickerDismiss,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TickDialogContent(viewState: TickViewState) = Scaffold(
  modifier = Modifier.fillMaxSize(),
  topBar = {
    TopAppBar(
      editing = viewState.editing,
      loading = viewState.loading,
    )
  },
) { padding ->
  Column(
    modifier = Modifier.fillMaxSize()
      .padding(top = padding.calculateTopPadding())
      .padding(horizontal = 16.dp),
  ) {
    DateField(
      date = viewState.date,
      enabled = !viewState.loading,
    )

    AnimatedVisibility(
      visible = viewState.styleVisible,
      enter = fadeIn() + expandVertically(),
      exit = fadeOut() + shrinkVertically(),
    ) {
      StyleField(
        modifier = Modifier.padding(top = 16.dp),
        styles = (TickStyle.entries - TickStyle.Boulder).toImmutableList(),
        selectedStyle = viewState.selectedStyle,
        enabled = !viewState.loading,
      )
    }

    AnimatedVisibility(
      visible = viewState.attemptTypeVisible,
      enter = fadeIn() + expandVertically(),
      exit = fadeOut() + shrinkVertically(),
    ) {
      AttemptTypeField(
        modifier = Modifier.padding(top = 16.dp),
        attemptTypes = viewState.attemptTypes,
        selectedAttemptType = viewState.attemptType,
        enabled = !viewState.loading,
      )
    }

    NotesField(
      modifier = Modifier.padding(top = 16.dp),
      notes = viewState.notes,
      enabled = !viewState.loading,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBar(
  editing: Boolean,
  loading: Boolean,
) = TopAppBar(
  title = { Text(stringResource(if (editing) Res.string.tick_dialog_title_editing else Res.string.tick_dialog_title)) },
  navigationIcon = { CloseButton() },
  actions = { SaveButton(loading = loading) },
)

@Composable
private fun CloseButton() {
  val keyboardController = LocalSoftwareKeyboardController.current
  val actionHandler = LocalActionHandler.current
  IconButton(
    onClick = {
      keyboardController?.hide()
      actionHandler.onCloseClick()
    },
  ) {
    Icon(
      imageVector = Icons.Outlined.Close,
      contentDescription = null,
    )
  }
}

@Composable
private fun SaveButton(loading: Boolean) {
  val keyboardController = LocalSoftwareKeyboardController.current
  val actionHandler = LocalActionHandler.current
  TextButton(
    onClick = {
      keyboardController?.hide()
      actionHandler.onSaveClick()
    },
    enabled = !loading,
  ) {
    if (loading) {
      CircularProgressIndicator(
        strokeWidth = 2.dp,
        modifier = Modifier.size(ButtonDefaults.IconSize),
      )
    } else {
      Text(stringResource(Res.string.common_save_button_label))
    }
  }
}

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
  modifier: Modifier = Modifier,
  styles: ImmutableList<TickStyle>,
  selectedStyle: TickStyle?,
  enabled: Boolean,
) {
  val actionHandler = LocalActionHandler.current
  MenuTextField(
    modifier = modifier.fillMaxWidth(),
    label = { Text(stringResource(Res.string.tick_dialog_style_label)) },
    enabled = enabled,
    options = styles.map { stringResource(it.displayName) },
    selectedIndex = selectedStyle?.let { styles.indexOf(it) },
    onSelectedIndexChange = { actionHandler.onStyleChange(styles[it]) },
  )
}

@Composable
private fun AttemptTypeField(
  modifier: Modifier = Modifier,
  attemptTypes: ImmutableList<AttemptType>,
  selectedAttemptType: AttemptType?,
  enabled: Boolean,
) {
  val actionHandler = LocalActionHandler.current
  MenuTextField(
    modifier = modifier.fillMaxWidth(),
    label = { Text(stringResource(Res.string.tick_dialog_attempt_type_label)) },
    enabled = enabled,
    options = attemptTypes.map { stringResource(it.displayName) },
    selectedIndex = selectedAttemptType?.let { attemptTypes.indexOf(it) },
    onSelectedIndexChange = { actionHandler.onAttemptTypeChange(AttemptType.entries[it]) },
  )
}

@Composable
private fun NotesField(
  modifier: Modifier = Modifier,
  notes: String,
  enabled: Boolean,
) {
  val actionHandler = LocalActionHandler.current

  OutlinedTextField(
    modifier = modifier.fillMaxWidth()
      .height(250.dp),
    enabled = enabled,
    value = notes,
    onValueChange = { actionHandler.onNotesChange(it) },
    label = { Text(stringResource(Res.string.tick_dialog_notes_label)) },
  )
}
