package io.openbeta.features.signin

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode.Companion.RevealLastTyped
import androidx.compose.foundation.text.input.TextObfuscationMode.Companion.Visible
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.openbeta.features.common.TosAndPrivacyPolicyText
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.automirrored.filled.ArrowBack
import io.openbeta.features.common.icons.filled.Visibility
import io.openbeta.features.common.icons.filled.VisibilityOff
import io.openbeta.features.signin.SignInUiAction.BackClick
import io.openbeta.features.signin.SignInUiAction.CreateAccountClick
import io.openbeta.features.signin.SignInUiAction.PasswordVisibilityClick
import io.openbeta.features.signin.SignInUiAction.SignInClick
import io.openbeta.navigation.Screen
import io.openbeta.ui.common.theme.OpenBetaTheme
import kotlinx.serialization.Serializable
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
import org.koin.compose.viewmodel.koinViewModel

@Serializable
data object SignInScreen : Screen {

  @Composable
  override fun Content() {
    val viewModel = koinViewModel<SignInViewModel>()
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()

    SignInScreenContent(
      viewState = viewState,
      emailState = viewModel.emailState,
      passwordState = viewModel.passwordState,
      onUiAction = viewModel::onUiAction,
    )
  }
}

@Composable
internal fun SignInScreenContent(
  viewState: SignInViewState,
  emailState: TextFieldState,
  passwordState: TextFieldState,
  onUiAction: (SignInUiAction) -> Unit,
) = Scaffold(
  topBar = { TopAppBar(onUiAction = onUiAction) },
) { paddingValues ->
  Column(
    modifier = Modifier.padding(paddingValues)
      .padding(16.dp)
      .fillMaxSize(),
    horizontalAlignment = CenterHorizontally,
  ) {
    Logo(modifier = Modifier.padding(top = 32.dp))

    Header()

    Subtitle(modifier = Modifier.padding(top = 8.dp))

    EmailField(
      modifier = Modifier.padding(top = 32.dp),
      viewState = viewState,
      emailState = emailState,
    )

    PasswordField(
      modifier = Modifier.padding(top = 8.dp),
      viewState = viewState,
      passwordState = passwordState,
      onUiAction = onUiAction,
    )

    SignInButton(
      modifier = Modifier.padding(top = 32.dp),
      viewState = viewState,
      onUiAction = onUiAction,
    )

    CreateAccountButton(onUiAction = onUiAction)

    Spacer(modifier = Modifier.weight(1f))

    TosAndPrivacyPolicyText(
      modifier = Modifier.align(CenterHorizontally),
    )
  }
}

@Composable
private fun TopAppBar(onUiAction: (SignInUiAction) -> Unit) = TopAppBar(
  title = { },
  navigationIcon = { BackButton(onUiAction = onUiAction) },
)

@Composable
private fun BackButton(onUiAction: (SignInUiAction) -> Unit) {
  val keyboardController = LocalSoftwareKeyboardController.current
  IconButton(
    onClick = {
      keyboardController?.hide()
      onUiAction(BackClick)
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
  emailState: TextFieldState,
  viewState: SignInViewState,
  modifier: Modifier = Modifier,
) = OutlinedTextField(
  modifier = modifier.width(280.dp)
    .semantics { contentType = ContentType.EmailAddress },
  state = emailState,
  enabled = !viewState.loading,
  lineLimits = TextFieldLineLimits.SingleLine,
  label = { Text(stringResource(Res.string.sign_in_screen_email_label)) },
  isError = viewState.error.isNotEmpty(),
)

@Composable
private fun PasswordField(
  passwordState: TextFieldState,
  viewState: SignInViewState,
  onUiAction: (SignInUiAction) -> Unit,
  modifier: Modifier = Modifier,
) = OutlinedSecureTextField(
  modifier = modifier.width(280.dp)
    .semantics { contentType = ContentType.Password },
  state = passwordState,
  enabled = !viewState.loading,
  label = { Text(stringResource(Res.string.sign_in_screen_password_label)) },
  trailingIcon = { PasswordVisibilityButton(showPassword = viewState.showPassword, onUiAction = onUiAction) },
  textObfuscationMode = if (viewState.showPassword) Visible else RevealLastTyped,
  supportingText = { Text(viewState.error) },
  isError = viewState.error.isNotEmpty(),
)

@Composable
private fun PasswordVisibilityButton(
  showPassword: Boolean,
  onUiAction: (SignInUiAction) -> Unit,
) {
  IconButton(
    onClick = { onUiAction(PasswordVisibilityClick) },
  ) {
    Icon(
      imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Default.Visibility,
      contentDescription = null,
    )
  }
}

@Composable
private fun SignInButton(
  viewState: SignInViewState,
  onUiAction: (SignInUiAction) -> Unit,
  modifier: Modifier = Modifier,
) {
  Button(
    modifier = modifier.width(280.dp),
    enabled = viewState.signInButtonEnabled,
    onClick = {
      if (!viewState.loading) {
        onUiAction(SignInClick)
      }
    },
  ) {
    if (viewState.loading) {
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
private fun CreateAccountButton(onUiAction: (SignInUiAction) -> Unit) {
  TextButton(
    onClick = { onUiAction(CreateAccountClick) },
  ) {
    Text(stringResource(Res.string.sign_in_screen_create_account_button_label))
  }
}

@PreviewLightDark
@Composable
private fun SignInScreenPreview() = OpenBetaTheme {
  val emailState = TextFieldState()
  val passwordState = TextFieldState()
  SignInScreenContent(
    emailState = emailState,
    passwordState = passwordState,
    viewState = SignInViewState(),
    onUiAction = {},
  )
}

@PreviewLightDark
@Composable
private fun SignInScreenWithEmailAndPasswordPreview() = OpenBetaTheme {
  SignInScreenContent(
    emailState = TextFieldState("123@gmail.com"),
    passwordState = TextFieldState("password"),
    viewState = SignInViewState(
      signInButtonEnabled = true,
    ),
    onUiAction = {},
  )
}

@PreviewLightDark
@Composable
private fun SignInScreenWithVisiblePasswordPreview() = OpenBetaTheme {
  SignInScreenContent(
    emailState = TextFieldState("123@gmail.com"),
    passwordState = TextFieldState("password"),
    viewState = SignInViewState(
      showPassword = true,
      signInButtonEnabled = true,
    ),
    onUiAction = {},
  )
}

@PreviewLightDark
@Composable
private fun SignInScreenSigningInPreview() = OpenBetaTheme {
  SignInScreenContent(
    emailState = TextFieldState("123@gmail.com"),
    passwordState = TextFieldState("password"),
    viewState = SignInViewState(
      showPassword = true,
      signInButtonEnabled = false,
      loading = true,
    ),
    onUiAction = {},
  )
}

@PreviewLightDark
@Composable
private fun SignInScreenErrorPreview() = OpenBetaTheme {
  SignInScreenContent(
    emailState = TextFieldState("123@gmail.com"),
    passwordState = TextFieldState("password"),
    viewState = SignInViewState(
      showPassword = true,
      signInButtonEnabled = true,
      loading = false,
      error = stringResource(Res.string.sign_in_screen_forbidden_error_message),
    ),
    onUiAction = {},
  )
}
