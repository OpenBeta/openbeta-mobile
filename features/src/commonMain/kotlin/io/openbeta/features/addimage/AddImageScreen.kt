package io.openbeta.features.addimage

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import coil3.ColorImage
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import coil3.compose.SubcomposeAsyncImage
import io.openbeta.features.addimage.AddImageUiAction.CloseClick
import io.openbeta.features.addimage.AddImageUiAction.DiscardConfirmClick
import io.openbeta.features.addimage.AddImageUiAction.DiscardDismissClick
import io.openbeta.features.addimage.AddImageUiAction.UploadClick
import io.openbeta.features.common.DiscardChangesDialog
import io.openbeta.features.common.ImagePlaceholder
import io.openbeta.features.common.ScrimFadeHeight
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.filled.ArrowUpward
import io.openbeta.features.common.icons.outlined.Close
import io.openbeta.features.common.scrim
import io.openbeta.ui.common.theme.OpenBetaTheme
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.add_image_screen_description_placeholder
import openbeta.features.generated.resources.add_image_screen_upload_button_content_description
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AddImageScreen(uiState: AddImageUiState) {
  NavigationBackHandler(
    state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
    isBackEnabled = uiState.hasChanges,
    onBackCompleted = { uiState.onAction(CloseClick) },
  )

  Content(uiState = uiState)

  if (uiState.showingDiscardDialog) {
    DiscardChangesDialog(
      onConfirm = { uiState.onAction(DiscardConfirmClick) },
      onDismiss = { uiState.onAction(DiscardDismissClick) },
    )
  }
}

@Suppress("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
private fun Content(uiState: AddImageUiState) = Scaffold(
  topBar = { TopAppBar(onCloseClick = { uiState.onAction(CloseClick) }) },
) {
  Box(
    modifier = Modifier.fillMaxSize()
      .background(Color.Black),
  ) {
    uiState.image?.let { image ->
      SubcomposeAsyncImage(
        modifier = Modifier.fillMaxSize(),
        model = image,
        error = { ImagePlaceholder() },
        contentDescription = null,
        contentScale = ContentScale.Fit,
      )
      DescriptionBar(
        modifier = Modifier.align(Alignment.BottomStart),
        descriptionState = uiState.descriptionState,
        uploadEnabled = uiState.hasChanges,
        onUploadClick = { uiState.onAction(UploadClick) },
      )
    }
  }
}

@Composable
private fun TopAppBar(onCloseClick: () -> Unit) = TopAppBar(
  colors = TopAppBarDefaults.topAppBarColors(
    containerColor = Color.Transparent,
    navigationIconContentColor = Color.White,
  ),
  title = { },
  navigationIcon = { CloseButton(onClick = onCloseClick) },
)

@Composable
private fun CloseButton(onClick: () -> Unit) {
  val keyboardController = LocalSoftwareKeyboardController.current
  IconButton(
    onClick = {
      keyboardController?.hide()
      onClick()
    },
  ) {
    Icon(
      imageVector = Icons.Outlined.Close,
      contentDescription = null,
    )
  }
}

@Composable
private fun DescriptionBar(
  descriptionState: TextFieldState,
  uploadEnabled: Boolean,
  onUploadClick: () -> Unit,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier
    .fillMaxWidth()
    .scrim()
    .padding(top = ScrimFadeHeight)
    .navigationBarsPadding()
    .imePadding()
    .padding(
      start = 16.dp,
      end = 16.dp,
      bottom = 16.dp,
    ),
  horizontalArrangement = spacedBy(16.dp),
  verticalAlignment = Alignment.Bottom,
) {
  DescriptionField(
    modifier = Modifier.weight(1f),
    state = descriptionState,
  )
  UploadButton(
    enabled = uploadEnabled,
    onClick = onUploadClick,
  )
}

@Composable
private fun DescriptionField(
  state: TextFieldState,
  modifier: Modifier = Modifier,
) = BasicTextField(
  modifier = modifier,
  state = state,
  textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
  cursorBrush = SolidColor(Color.White),
  keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
  lineLimits = TextFieldLineLimits.MultiLine(maxHeightInLines = 4),
  decorator = { innerTextField ->
    Box(modifier = Modifier.padding(vertical = 12.dp)) {
      if (state.text.isEmpty()) DescriptionPlaceholder()
      innerTextField()
    }
  },
)

@Composable
private fun DescriptionPlaceholder() = Text(
  text = stringResource(Res.string.add_image_screen_description_placeholder),
  style = MaterialTheme.typography.bodyLarge,
  color = Color.White.copy(alpha = 0.7f),
)

@Composable
private fun UploadButton(
  enabled: Boolean,
  onClick: () -> Unit,
) {
  val keyboardController = LocalSoftwareKeyboardController.current
  FilledIconButton(
    onClick = {
      keyboardController?.hide()
      onClick()
    },
    enabled = enabled,
  ) {
    Icon(
      imageVector = Icons.Filled.ArrowUpward,
      contentDescription = stringResource(Res.string.add_image_screen_upload_button_content_description),
    )
  }
}

@Preview
@Composable
private fun AddImageScreenPreview() = AddImagePreview()

@Preview
@Composable
private fun AddImageScreenDescriptionPreview() = AddImagePreview(
  description = "Looking up at the crux from the second belay",
)

@Preview
@Composable
private fun AddImageScreenDiscardPreview() = AddImagePreview(showingDiscardDialog = true)

@OptIn(ExperimentalCoilApi::class)
@Composable
private fun AddImagePreview(
  description: String = "",
  showingDiscardDialog: Boolean = false,
) = OpenBetaTheme {
  val previewHandler = AsyncImagePreviewHandler {
    ColorImage(
      color = Color.LightGray.toArgb(),
      width = 1080,
      height = 2400,
    )
  }

  CompositionLocalProvider(LocalAsyncImagePreviewHandler provides previewHandler) {
    AddImageScreen(
      uiState = AddImageUiState(
        image = ByteArray(0),
        descriptionState = TextFieldState(description),
        hasChanges = true,
        showingDiscardDialog = showingDiscardDialog,
        onAction = {},
      ),
    )
  }
}
