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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.RopedAttemptTypes
import io.openbeta.data.tick.TickStyle
import io.openbeta.features.common.DatePickerDialog
import io.openbeta.features.common.MenuTextField
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.outlined.Close
import io.openbeta.features.tick.TickUiAction.AttemptTypeChange
import io.openbeta.features.tick.TickUiAction.CloseClick
import io.openbeta.features.tick.TickUiAction.DateClick
import io.openbeta.features.tick.TickUiAction.NotesChange
import io.openbeta.features.tick.TickUiAction.SaveClick
import io.openbeta.features.tick.TickUiAction.StyleChange
import io.openbeta.navigation.Screen
import io.openbeta.ui.common.theme.OpenBetaTheme
import io.openbeta.util.common.date.monthDayYearFormat
import io.openbeta.util.common.date.toLocalDate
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

    TickDialogContent(
      viewState = viewState,
      onUiAction = viewModel::onUiAction,
    )

    if (viewState.showingDatePicker) {
      DatePickerDialog(
        initialSelectedDate = date,
        onDateSelected = viewModel::onDateSelected,
        onDismiss = viewModel::onDatePickerDismiss,
      )
    }
  }
}

@Composable
internal fun TickDialogContent(
  viewState: TickViewState,
  onUiAction: (TickUiAction) -> Unit,
) = Scaffold(
  modifier = Modifier.fillMaxSize(),
  topBar = {
    TopAppBar(
      editing = viewState.editing,
      loading = viewState.loading,
      onUiAction = onUiAction,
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
      onUiAction = onUiAction,
    )

    AnimatedVisibility(
      visible = viewState.styleVisible,
      enter = fadeIn() + expandVertically(),
      exit = fadeOut() + shrinkVertically(),
    ) {
      StyleField(
        modifier = Modifier.padding(top = 16.dp),
        styles = (TickStyle.entries - TickStyle.Boulder).toList(),
        selectedStyle = viewState.selectedStyle,
        enabled = !viewState.loading,
        onUiAction = onUiAction,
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
        onUiAction = onUiAction,
      )
    }

    NotesField(
      modifier = Modifier.padding(top = 16.dp),
      notes = viewState.notes,
      enabled = !viewState.loading,
      onUiAction = onUiAction,
    )
  }
}

@Composable
private fun TopAppBar(
  editing: Boolean,
  loading: Boolean,
  onUiAction: (TickUiAction) -> Unit,
) = TopAppBar(
  title = { Text(stringResource(if (editing) Res.string.tick_dialog_title_editing else Res.string.tick_dialog_title)) },
  navigationIcon = { CloseButton(onUiAction = onUiAction) },
  actions = { SaveButton(loading = loading, onUiAction = onUiAction) },
)

@Composable
private fun CloseButton(onUiAction: (TickUiAction) -> Unit) {
  val keyboardController = LocalSoftwareKeyboardController.current
  IconButton(
    onClick = {
      keyboardController?.hide()
      onUiAction(CloseClick)
    },
  ) {
    Icon(
      imageVector = Icons.Outlined.Close,
      contentDescription = null,
    )
  }
}

@Composable
private fun SaveButton(
  loading: Boolean,
  onUiAction: (TickUiAction) -> Unit,
) {
  val keyboardController = LocalSoftwareKeyboardController.current
  TextButton(
    onClick = {
      keyboardController?.hide()
      onUiAction(SaveClick)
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
  onUiAction: (TickUiAction) -> Unit,
) {
  val focusManager = LocalFocusManager.current
  OutlinedTextField(
    modifier = Modifier.fillMaxWidth()
      .onFocusChanged { focusState ->
        if (!focusState.isFocused) return@onFocusChanged

        onUiAction(DateClick)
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
  styles: List<TickStyle>,
  selectedStyle: TickStyle?,
  enabled: Boolean,
  onUiAction: (TickUiAction) -> Unit,
  modifier: Modifier = Modifier,
) {
  MenuTextField(
    modifier = modifier.fillMaxWidth(),
    label = { Text(stringResource(Res.string.tick_dialog_style_label)) },
    enabled = enabled,
    options = styles.map { stringResource(it.displayName) },
    selectedIndex = selectedStyle?.let { styles.indexOf(it) },
    onSelectedIndexChange = { onUiAction(StyleChange(styles[it])) },
  )
}

@Composable
private fun AttemptTypeField(
  attemptTypes: List<AttemptType>,
  selectedAttemptType: AttemptType?,
  enabled: Boolean,
  onUiAction: (TickUiAction) -> Unit,
  modifier: Modifier = Modifier,
) {
  MenuTextField(
    modifier = modifier.fillMaxWidth(),
    label = { Text(stringResource(Res.string.tick_dialog_attempt_type_label)) },
    enabled = enabled,
    options = attemptTypes.map { stringResource(it.displayName) },
    selectedIndex = selectedAttemptType?.let { attemptTypes.indexOf(it) },
    onSelectedIndexChange = { onUiAction(AttemptTypeChange(attemptTypes[it])) },
  )
}

@Composable
private fun NotesField(
  notes: String,
  enabled: Boolean,
  onUiAction: (TickUiAction) -> Unit,
  modifier: Modifier = Modifier,
) {
  OutlinedTextField(
    modifier = modifier.fillMaxWidth()
      .height(250.dp),
    enabled = enabled,
    value = notes,
    onValueChange = { onUiAction(NotesChange(it)) },
    label = { Text(stringResource(Res.string.tick_dialog_notes_label)) },
  )
}

@PreviewLightDark
@Composable
private fun TickDialogEmptyPreview() = OpenBetaTheme {
  Surface(modifier = Modifier.fillMaxSize()) {
    TickDialogContent(
      viewState = TickViewState(
        editing = false,
        date = 0L,
        attemptTypeVisible = true,
        attemptTypes = RopedAttemptTypes.toList(),
      ),
      onUiAction = {},
    )
  }
}

@PreviewLightDark
@Composable
private fun TickDialogPreview() = OpenBetaTheme {
  Surface(modifier = Modifier.fillMaxSize()) {
    TickDialogContent(
      viewState = TickViewState(
        editing = false,
        date = 0L,
        selectedStyle = TickStyle.Lead,
        styleVisible = true,
        attemptTypeVisible = true,
        attemptTypes = RopedAttemptTypes.toList(),
        attemptType = AttemptType.FellHung,
        notes = "Redpoint attempt, fell at the third bolt.",
      ),
      onUiAction = {},
    )
  }
}

@PreviewLightDark
@Composable
private fun TickDialogLoadingPreview() = OpenBetaTheme {
  Surface(modifier = Modifier.fillMaxSize()) {
    TickDialogContent(
      viewState = TickViewState(
        editing = false,
        date = 0L,
        attemptTypes = RopedAttemptTypes.toList(),
        selectedStyle = TickStyle.Lead,
        styleVisible = true,
        attemptTypeVisible = true,
        attemptType = AttemptType.FellHung,
        notes = "Redpoint attempt, fell at the third bolt.",
        loading = true,
      ),
      onUiAction = {},
    )
  }
}
