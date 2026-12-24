package io.openbeta.features.signin

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode.Companion.RevealLastTyped
import androidx.compose.foundation.text.input.TextObfuscationMode.Companion.Visible
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.TosAndPrivacyPolicyText
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.automirrored.filled.ArrowBack
import io.openbeta.features.common.icons.filled.Visibility
import io.openbeta.features.common.icons.filled.VisibilityOff
import io.openbeta.features.signin.SignInUiAction.BackClick
import io.openbeta.features.signin.SignInUiAction.CreateAccountClick
import io.openbeta.features.signin.SignInUiAction.PasswordVisibilityClick
import io.openbeta.features.signin.SignInUiAction.SignInClick
import io.openbeta.ui.common.theme.OpenBetaTheme
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.openbeta_logo
import openbeta.features.generated.resources.sign_in_screen_create_account_button_label
import openbeta.features.generated.resources.sign_in_screen_email_label
import openbeta.features.generated.resources.sign_in_screen_forbidden_error_message
import openbeta.features.generated.resources.sign_in_screen_header
import openbeta.features.generated.resources.sign_in_screen_password_label
import openbeta.features.generated.resources.sign_in_screen_sign_in_button_label
import openbeta.features.generated.resources.sign_in_screen_subtitle
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun SignInScreen(uiState: SignInUiState) = Scaffold(
  topBar = { TopAppBar(onBackClick = { uiState.onAction(BackClick) }) },
) { paddingValues ->
  Column(
    modifier = Modifier.fillMaxSize()
      .padding(paddingValues)
      .consumeWindowInsets(paddingValues)
      .imePadding()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    horizontalAlignment = CenterHorizontally,
  ) {
    Logo(modifier = Modifier.padding(top = 32.dp))

    Header()

    Subtitle(modifier = Modifier.padding(top = 8.dp))

    EmailField(
      modifier = Modifier.padding(top = 32.dp),
      uiState = uiState,
    )

    PasswordField(
      modifier = Modifier.padding(top = 8.dp),
      uiState = uiState,
    )

    SignInButton(
      modifier = Modifier.padding(top = 32.dp),
      uiState = uiState,
    )

    CreateAccountButton(uiState = uiState)

    Spacer(modifier = Modifier.weight(1f))

    TosAndPrivacyPolicyText(
      modifier = Modifier.align(CenterHorizontally),
    )
  }
}

@Composable
private fun TopAppBar(onBackClick: () -> Unit) = TopAppBar(
  title = { },
  navigationIcon = { BackButton(onBackClick = onBackClick) },
)

@Composable
private fun BackButton(onBackClick: () -> Unit) {
  val keyboardController = LocalSoftwareKeyboardController.current
  IconButton(
    onClick = {
      keyboardController?.hide()
      onBackClick()
    },
  ) {
    Icon(
      imageVector = Icons.AutoMirrored.Filled.ArrowBack,
      contentDescription = null,
    )
  }
}

@Composable
private fun Logo(modifier: Modifier = Modifier) = Image(
  modifier = modifier.size(128.dp),
  imageVector = vectorResource(Res.drawable.openbeta_logo),
  contentDescription = null,
  colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
)

@Composable
private fun Header(modifier: Modifier = Modifier) = Text(
  modifier = modifier,
  text = stringResource(Res.string.sign_in_screen_header),
  style = MaterialTheme.typography.displayMedium,
)

@Composable
private fun Subtitle(modifier: Modifier = Modifier) = Text(
  modifier = modifier,
  text = stringResource(Res.string.sign_in_screen_subtitle),
  style = MaterialTheme.typography.bodyMedium,
)

@Composable
private fun EmailField(
  uiState: SignInUiState,
  modifier: Modifier = Modifier,
) = OutlinedTextField(
  modifier = modifier.width(280.dp)
    .semantics { contentType = ContentType.EmailAddress },
  state = uiState.emailState,
  enabled = !uiState.loading,
  lineLimits = TextFieldLineLimits.SingleLine,
  label = { Text(stringResource(Res.string.sign_in_screen_email_label)) },
  isError = uiState.error != null,
)

@Composable
private fun PasswordField(
  uiState: SignInUiState,
  modifier: Modifier = Modifier,
) = OutlinedSecureTextField(
  modifier = modifier.width(280.dp)
    .semantics { contentType = ContentType.Password },
  state = uiState.passwordState,
  enabled = !uiState.loading,
  label = { Text(stringResource(Res.string.sign_in_screen_password_label)) },
  trailingIcon = { PasswordVisibilityButton(uiState = uiState) },
  textObfuscationMode = if (uiState.showPassword) Visible else RevealLastTyped,
  supportingText = { Text(uiState.error?.let { stringResource(it) }.orEmpty()) },
  isError = uiState.error != null,
)

@Composable
private fun PasswordVisibilityButton(uiState: SignInUiState) {
  IconButton(
    onClick = { uiState.onAction(PasswordVisibilityClick) },
  ) {
    Icon(
      imageVector = if (uiState.showPassword) Icons.Filled.VisibilityOff else Icons.Default.Visibility,
      contentDescription = null,
    )
  }
}

@Composable
private fun SignInButton(
  uiState: SignInUiState,
  modifier: Modifier = Modifier,
) {
  Button(
    modifier = modifier.width(280.dp),
    enabled = uiState.signInButtonEnabled,
    onClick = {
      if (!uiState.loading) {
        uiState.onAction(SignInClick)
      }
    },
  ) {
    if (uiState.loading) {
      CircularProgressIndicator(
        strokeWidth = 2.dp,
        color = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.size(ButtonDefaults.IconSize),
      )
    } else {
      Text(stringResource(Res.string.sign_in_screen_sign_in_button_label))
    }
  }
}

@Composable
private fun CreateAccountButton(uiState: SignInUiState) {
  TextButton(
    onClick = { uiState.onAction(CreateAccountClick) },
  ) {
    Text(stringResource(Res.string.sign_in_screen_create_account_button_label))
  }
}

@PreviewLightDark
@Composable
private fun SignInScreenPreview() = OpenBetaTheme {
  SignInScreen(
    uiState = SignInUiState(
      emailState = TextFieldState(),
      passwordState = TextFieldState(),
      error = null,
      showPassword = false,
      signInButtonEnabled = false,
      loading = false,
      onAction = {},
    ),
  )
}

@PreviewLightDark
@Composable
private fun SignInScreenWithEmailAndPasswordPreview() = OpenBetaTheme {
  SignInScreen(
    uiState = SignInUiState(
      emailState = TextFieldState("123@gmail.com"),
      passwordState = TextFieldState("password"),
      error = null,
      showPassword = false,
      signInButtonEnabled = true,
      loading = false,
      onAction = {},
    ),
  )
}

@PreviewLightDark
@Composable
private fun SignInScreenWithVisiblePasswordPreview() = OpenBetaTheme {
  SignInScreen(
    uiState = SignInUiState(
      emailState = TextFieldState("123@gmail.com"),
      passwordState = TextFieldState("password"),
      error = null,
      showPassword = true,
      signInButtonEnabled = true,
      loading = false,
      onAction = {},
    ),
  )
}

@PreviewLightDark
@Composable
private fun SignInScreenSigningInPreview() = OpenBetaTheme {
  SignInScreen(
    uiState = SignInUiState(
      emailState = TextFieldState("123@gmail.com"),
      passwordState = TextFieldState("password"),
      error = null,
      showPassword = true,
      signInButtonEnabled = false,
      loading = true,
      onAction = {},
    ),
  )
}

@PreviewLightDark
@Composable
private fun SignInScreenErrorPreview() = OpenBetaTheme {
  SignInScreen(
    uiState = SignInUiState(
      emailState = TextFieldState("123@gmail.com"),
      passwordState = TextFieldState("password"),
      error = Res.string.sign_in_screen_forbidden_error_message,
      showPassword = true,
      signInButtonEnabled = true,
      loading = false,
      onAction = {},
    ),
  )
}
