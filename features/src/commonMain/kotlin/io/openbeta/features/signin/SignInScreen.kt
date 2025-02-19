package io.openbeta.features.signin

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.openbeta.features.common.TosAndPrivacyPolicyText
import io.openbeta.navigation.Screen
import kotlinx.serialization.Serializable
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.openbeta_logo
import openbeta.features.generated.resources.sign_in_screen_create_account_button_label
import openbeta.features.generated.resources.sign_in_screen_email_label
import openbeta.features.generated.resources.sign_in_screen_header
import openbeta.features.generated.resources.sign_in_screen_password_label
import openbeta.features.generated.resources.sign_in_screen_sign_in_button_label
import openbeta.features.generated.resources.sign_in_screen_subtitle
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel

private val LocalActionHandler = compositionLocalOf<SignInActionHandler> { object : SignInActionHandler {} }

@Serializable
class SignInScreen : Screen {

  @Composable
  override fun Content() {
    val viewModel = koinViewModel<SignInViewModel>()
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()

    CompositionLocalProvider(LocalActionHandler provides viewModel) {
      SignInScreenContent(viewState = viewState)
    }
  }
}

@Composable
internal fun SignInScreenContent(viewState: SignInViewState) = Scaffold(
  topBar = { TopAppBar() },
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
    )

    PasswordField(
      modifier = Modifier.padding(top = 8.dp),
      viewState = viewState,
    )

    SignInButton(
      modifier = Modifier.padding(top = 32.dp),
      viewState = viewState,
    )

    CreateAccountButton()

    Spacer(modifier = Modifier.weight(1f))

    TosAndPrivacyPolicyText(
      modifier = Modifier.align(CenterHorizontally),
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBar() = TopAppBar(
  title = { },
  navigationIcon = { BackButton() },
)

@Composable
private fun BackButton() {
  val keyboardController = LocalSoftwareKeyboardController.current
  val actionHandler = LocalActionHandler.current
  IconButton(
    onClick = {
      keyboardController?.hide()
      actionHandler.onBackClick()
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

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun EmailField(
  modifier: Modifier = Modifier,
  viewState: SignInViewState,
) {
  val actionHandler = LocalActionHandler.current
  OutlinedTextField(
    modifier = modifier.width(280.dp)
      .semantics { contentType = ContentType.EmailAddress },
    value = viewState.email,
    onValueChange = { actionHandler.onEmailChange(it) },
    enabled = !viewState.loading,
    label = { Text(stringResource(Res.string.sign_in_screen_email_label)) },
    isError = viewState.error.isNotEmpty(),
    keyboardOptions = KeyboardOptions(
      keyboardType = KeyboardType.Email,
      autoCorrectEnabled = true,
      imeAction = ImeAction.Next,
    ),
    singleLine = true,
  )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun PasswordField(
  modifier: Modifier = Modifier,
  viewState: SignInViewState,
) {
  val actionHandler = LocalActionHandler.current
  val visualTransformation = if (viewState.showPassword) VisualTransformation.None else PasswordVisualTransformation()
  OutlinedTextField(
    modifier = modifier.width(280.dp)
      .semantics { contentType = ContentType.Password },
    value = viewState.password,
    onValueChange = { actionHandler.onPasswordChange(it) },
    enabled = !viewState.loading,
    label = { Text(stringResource(Res.string.sign_in_screen_password_label)) },
    trailingIcon = { PasswordVisibilityButton(showPassword = viewState.showPassword) },
    supportingText = { Text(viewState.error) },
    isError = viewState.error.isNotEmpty(),
    visualTransformation = visualTransformation,
    keyboardActions = KeyboardActions(
      onDone = { actionHandler.onSignInClick() },
    ),
    keyboardOptions = KeyboardOptions(
      keyboardType = KeyboardType.Password,
      autoCorrectEnabled = false,
      imeAction = ImeAction.Done,
    ),
    singleLine = true,
  )
}

@Composable
private fun PasswordVisibilityButton(showPassword: Boolean) {
  val actionHandler = LocalActionHandler.current
  IconButton(
    onClick = { actionHandler.onPasswordVisibilityClick() },
  ) {
    Icon(
      imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
      contentDescription = null,
    )
  }
}

@Composable
private fun SignInButton(
  modifier: Modifier = Modifier,
  viewState: SignInViewState,
) {
  val actionHandler = LocalActionHandler.current
  Button(
    modifier = modifier.width(280.dp),
    enabled = viewState.signInButtonEnabled,
    onClick = {
      if (!viewState.loading) {
        actionHandler.onSignInClick()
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
private fun CreateAccountButton() {
  val actionHandler = LocalActionHandler.current
  TextButton(
    onClick = { actionHandler.onCreateAccountClick() },
  ) {
    Text(stringResource(Res.string.sign_in_screen_create_account_button_label))
  }
}
