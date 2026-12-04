package io.openbeta.features.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import co.touchlab.kermit.Logger
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import io.openbeta.data.media.Image
import io.openbeta.features.common.ErrorPlaceholder
import io.openbeta.features.common.ImageCarousel
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.automirrored.filled.ArrowBack
import io.openbeta.features.common.icons.automirrored.outlined.Logout
import io.openbeta.features.common.icons.filled.AccountCircle
import io.openbeta.features.common.icons.filled.Share
import io.openbeta.features.common.icons.outlined.Book
import io.openbeta.features.common.icons.rounded.Warning
import io.openbeta.features.common.icons.rounded.WifiOff
import io.openbeta.features.profile.ProfileUiAction.BackClick
import io.openbeta.features.profile.ProfileUiAction.ImageClick
import io.openbeta.features.profile.ProfileUiAction.ImageTagClick
import io.openbeta.features.profile.ProfileUiAction.RetryClick
import io.openbeta.features.profile.ProfileUiAction.ShareClick
import io.openbeta.features.profile.ProfileUiAction.ShowAllImagesClick
import io.openbeta.features.profile.ProfileUiAction.SignOutClick
import io.openbeta.features.profile.ProfileUiAction.ViewLogbookClick
import io.openbeta.navigation.Screen
import kotlinx.serialization.Serializable
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_network_error_message
import openbeta.features.generated.resources.profile_screen_show_all_images_button_label
import openbeta.features.generated.resources.profile_screen_sign_out_button_label
import openbeta.features.generated.resources.profile_screen_view_logbook_button_label
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private const val MIN_GALLERY_IMAGE = 6

@Serializable
data class ProfileScreen(
  val userId: String,
) : Screen {

  @Composable
  override fun Content() {
    val viewModel = koinViewModel<ProfileViewModel> { parametersOf(userId) }
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()
    val images = viewModel.images.collectAsLazyPagingItems()

    ProfileScreenScaffold(
      viewState = viewState,
      images = images,
      onUiAction = viewModel::onUiAction,
    )
  }
}

@Composable
internal fun ProfileScreenScaffold(
  viewState: ProfileViewState,
  images: LazyPagingItems<Image>,
  onUiAction: (ProfileUiAction) -> Unit,
) = Scaffold(
  topBar = { TopAppBar(onUiAction = onUiAction) },
  modifier = Modifier.fillMaxSize(),
) { paddingValues ->
  when (viewState) {
    is ProfileViewState.Loading -> Loading()
    is ProfileViewState.Content -> ProfileScreenContent(
      modifier = Modifier.padding(paddingValues),
      viewState = viewState,
      images = images,
      onUiAction = onUiAction,
    )

    is ProfileViewState.NetworkError -> NetworkError(onUiAction = onUiAction)
    is ProfileViewState.UnknownError -> UnknownError(onUiAction = onUiAction)
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBar(onUiAction: (ProfileUiAction) -> Unit) = TopAppBar(
  title = { },
  navigationIcon = { BackButton(onUiAction = onUiAction) },
  actions = { ShareButton(onUiAction = onUiAction) },
)

@Composable
private fun BackButton(onUiAction: (ProfileUiAction) -> Unit) = IconButton(
  onClick = { onUiAction(BackClick) },
) {
  Icon(
    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
    contentDescription = null,
  )
}

@Composable
private fun ShareButton(onUiAction: (ProfileUiAction) -> Unit) {
  IconButton(
    onClick = { onUiAction(ShareClick) },
  ) {
    Icon(
      imageVector = Icons.Filled.Share,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileScreenContent(
  modifier: Modifier = Modifier,
  viewState: ProfileViewState.Content,
  images: LazyPagingItems<Image>,
  onUiAction: (ProfileUiAction) -> Unit,
) = Column(
  modifier = modifier.fillMaxSize()
    .padding(16.dp),
  horizontalAlignment = Alignment.CenterHorizontally,
) {
  ProfileImage(url = viewState.user.profileImage)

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

  if (viewState.user.bio.isNotBlank()) {
    Text(
      modifier = Modifier.padding(top = 16.dp),
      color = MaterialTheme.colorScheme.onSurface,
      text = viewState.user.bio,
      style = MaterialTheme.typography.bodyLarge,
    )
  }

  if (!viewState.isCurrentUser) {
    OutlinedButton(
      onClick = { onUiAction(ViewLogbookClick) },
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 16.dp),
    ) {
      Icon(
        imageVector = Icons.Outlined.Book,
        contentDescription = null,
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(stringResource(Res.string.profile_screen_view_logbook_button_label))
    }
  }

  AnimatedVisibility(
    modifier = Modifier.fillMaxWidth()
      .padding(top = 16.dp),
    enter = fadeIn(),
    exit = fadeOut(),
    visible = images.itemCount > 0,
  ) {
    UserImages(
      modifier = Modifier.fillMaxWidth(),
      images = images,
      onUiAction = onUiAction,
    )
  }

  Spacer(modifier = Modifier.weight(1f))

  if (viewState.isCurrentUser) {
    SignOutButton(onUiAction = onUiAction)
  }
}

@Composable
private fun ProfileImage(
  modifier: Modifier = Modifier,
  url: String?,
) {
  val defaultProfileImagePainter = rememberVectorPainter(Icons.Filled.AccountCircle)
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
    onLoading = { _ -> url?.let { onImageLoading(it) } },
    onSuccess = { _ -> url?.let { onImageLoadingSuccess(it) } },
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
private fun UserImages(
  modifier: Modifier = Modifier,
  images: LazyPagingItems<Image>,
  onUiAction: (ProfileUiAction) -> Unit,
) = Column(modifier = modifier) {
  ImageCarousel(
    modifier = Modifier
      .fillMaxWidth()
      .height(250.dp),
    images = images,
    shouldDisplayTags = true,
    canAddImage = false,
    onImageClick = { index -> onUiAction(ImageClick(index)) },
    onTagClick = { tag -> onUiAction(ImageTagClick(tag)) },
  )

  if (images.itemCount < MIN_GALLERY_IMAGE) return@Column

  Row(
    modifier = Modifier.fillMaxWidth()
      .wrapContentHeight()
      .padding(end = 8.dp),
    horizontalArrangement = Arrangement.End,
  ) {
    TextButton(
      onClick = { onUiAction(ShowAllImagesClick) },
    ) {
      Text(stringResource(Res.string.profile_screen_show_all_images_button_label))
    }
  }
}

@Composable
private fun SignOutButton(onUiAction: (ProfileUiAction) -> Unit) = Button(
  modifier = Modifier.width(280.dp),
  onClick = { onUiAction(SignOutClick) },
) {
  Icon(
    imageVector = Icons.AutoMirrored.Outlined.Logout,
    contentDescription = null,
  )
  Spacer(modifier = Modifier.width(8.dp))
  Text(text = stringResource(Res.string.profile_screen_sign_out_button_label))
}

@Composable
private fun NetworkError(
  modifier: Modifier = Modifier,
  onUiAction: (ProfileUiAction) -> Unit,
) = ErrorPlaceholder(
  modifier = modifier.fillMaxSize(),
  image = Icons.Rounded.WifiOff,
  message = stringResource(Res.string.common_network_error_message),
  showRetry = true,
  onRetryClick = { onUiAction(RetryClick) },
)

@Composable
private fun UnknownError(
  modifier: Modifier = Modifier,
  onUiAction: (ProfileUiAction) -> Unit,
) = ErrorPlaceholder(
  modifier = modifier.fillMaxSize(),
  image = Icons.Rounded.Warning,
  message = stringResource(Res.string.common_generic_error_message),
  showRetry = true,
  onRetryClick = { onUiAction(RetryClick) },
)

private val imageLogger = Logger.withTag("Profile Image")

private fun onImageLoading(url: String) = imageLogger.d { "Loading image $url" }

private fun onImageLoadingSuccess(url: String) = imageLogger.d { "Done loading image $url" }

private fun onImageLoadingError(
  url: String,
  error: Throwable,
) = imageLogger.e(error) { "Error loading image $url" }
