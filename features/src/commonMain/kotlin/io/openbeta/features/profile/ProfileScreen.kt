package io.openbeta.features.profile

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.touchlab.kermit.Logger
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import io.openbeta.features.common.ErrorPlaceholder
import io.openbeta.navigation.Screen
import kotlinx.serialization.Serializable
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_network_error_message
import openbeta.features.generated.resources.profile_screen_sign_out_button_label
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private val LocalActionHandler = compositionLocalOf<ProfileActionHandler> { object : ProfileActionHandler {} }

@Serializable
data class ProfileScreen(
  val userId: String? = null,
  val username: String? = null,
) : Screen {

  init {
    check(userId != null || username != null) { "userId and username cannot both be null" }
  }

  @Composable
  override fun Content() {
    val viewModel = koinViewModel<ProfileViewModel> { parametersOf(userId, username) }
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()
    CompositionLocalProvider(LocalActionHandler provides viewModel) {
      ProfileScreenScaffold(viewState)
    }
  }
}

@Composable
internal fun ProfileScreenScaffold(viewState: ProfileViewState) = Scaffold(
  topBar = { TopAppBar() },
  modifier = Modifier.fillMaxSize(),
) { paddingValues ->
  when (viewState) {
    is ProfileViewState.Loading -> Loading()
    is ProfileViewState.Content -> ProfileScreenContent(
      modifier = Modifier.padding(paddingValues),
      viewState = viewState,
    )

    is ProfileViewState.NetworkError -> NetworkError()
    is ProfileViewState.UnknownError -> UnknownError()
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
  val actionHandler = LocalActionHandler.current
  IconButton(
    onClick = { actionHandler.onBackClick() },
  ) {
    Icon(
      imageVector = Icons.AutoMirrored.Default.ArrowBack,
      contentDescription = null,
    )
  }
}

@Composable
private fun Loading(modifier: Modifier = Modifier) = Box(
  modifier = modifier.fillMaxSize(),
  contentAlignment = Alignment.Center,
) {
  CircularProgressIndicator()
}

@Composable
private fun ProfileScreenContent(
  modifier: Modifier = Modifier,
  viewState: ProfileViewState.Content,
) = Column(
  modifier = modifier.fillMaxSize()
    .padding(16.dp),
  horizontalAlignment = Alignment.CenterHorizontally,
) {
  ProfileImage(
    url = viewState.user.profileImage,
  )

  Text(
    modifier = Modifier.padding(top = 16.dp),
    text = viewState.user.name,
    style = MaterialTheme.typography.headlineMedium,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
  )

  Text(
    color = MaterialTheme.colorScheme.onSurface
      .copy(alpha = .5f),
    text = viewState.user.username,
    style = MaterialTheme.typography.headlineSmall,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
  )

  Text(
    modifier = Modifier.padding(top = 16.dp),
    color = MaterialTheme.colorScheme.onSurface,
    text = viewState.user.bio,
    style = MaterialTheme.typography.bodyLarge,
  )

  Spacer(modifier = Modifier.weight(1f))

  if (viewState.isCurrentUser) {
    SignOutButton()
  }
}

@Composable
private fun ProfileImage(
  modifier: Modifier = Modifier,
  url: String?,
) {
  val defaultProfileImagePainter = rememberVectorPainter(Icons.Default.AccountCircle)
  val profileImageRequest = ImageRequest.Builder(LocalPlatformContext.current)
    .data(url)
    .crossfade(true)
    .build()

  AsyncImage(
    modifier = modifier
      .size(150.dp)
      .clip(CircleShape),
    model = profileImageRequest,
    contentScale = ContentScale.Crop,
    onLoading = { url?.let { onImageLoading(it) } },
    onSuccess = { url?.let { onImageLoadingSuccess(it) } },
    onError = { error ->
      url?.let {
        onImageLoadingError(
          url = url,
          error = error.result.throwable,
        )
      }
    },
    contentDescription = null,
    placeholder = defaultProfileImagePainter,
    fallback = defaultProfileImagePainter,
    error = defaultProfileImagePainter,
  )
}

@Composable
private fun SignOutButton() {
  val actionHandler = LocalActionHandler.current
  Button(
    modifier = Modifier.width(280.dp),
    onClick = { actionHandler.onSignOutClick() },
  ) {
    Icon(
      imageVector = Icons.AutoMirrored.Outlined.Logout,
      contentDescription = null,
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text(text = stringResource(Res.string.profile_screen_sign_out_button_label))
  }
}

@Composable
private fun NetworkError(modifier: Modifier = Modifier) {
  val actionHandler = LocalActionHandler.current
  ErrorPlaceholder(
    modifier = modifier.fillMaxSize(),
    image = Icons.Rounded.WifiOff,
    message = stringResource(Res.string.common_network_error_message),
    showRetry = true,
    onRetryClick = { actionHandler.onRetryClick() },
  )
}

@Composable
private fun UnknownError(modifier: Modifier = Modifier) {
  val actionHandler = LocalActionHandler.current
  ErrorPlaceholder(
    modifier = modifier.fillMaxSize(),
    image = Icons.Rounded.Warning,
    message = stringResource(Res.string.common_generic_error_message),
    showRetry = true,
    onRetryClick = { actionHandler.onRetryClick() },
  )
}

private val imageLogger = Logger.withTag("Profile Image")

private fun onImageLoading(url: String) = imageLogger.d { "Loading image $url" }

private fun onImageLoadingSuccess(url: String) = imageLogger.d { "Done loading image $url" }

private fun onImageLoadingError(
  url: String,
  error: Throwable,
) = imageLogger.e(error) { "Error loading image $url" }
