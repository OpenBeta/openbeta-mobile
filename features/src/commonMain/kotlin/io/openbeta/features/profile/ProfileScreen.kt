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
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import co.touchlab.kermit.Logger
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import io.openbeta.data.media.Image
import io.openbeta.data.user.User
import io.openbeta.features.common.ErrorPlaceholder
import io.openbeta.features.common.ImageCarousel
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.automirrored.filled.ArrowBack
import io.openbeta.features.common.icons.automirrored.outlined.Logout
import io.openbeta.features.common.icons.filled.AccountCircle
import io.openbeta.features.common.icons.filled.Edit
import io.openbeta.features.common.icons.filled.Share
import io.openbeta.features.common.icons.outlined.Book
import io.openbeta.features.common.icons.rounded.Warning
import io.openbeta.features.common.icons.rounded.WifiOff
import io.openbeta.features.profile.ProfileUiAction.BackClick
import io.openbeta.features.profile.ProfileUiAction.EditProfileClick
import io.openbeta.features.profile.ProfileUiAction.EditProfileImageClick
import io.openbeta.features.profile.ProfileUiAction.ImageClick
import io.openbeta.features.profile.ProfileUiAction.ImageTagClick
import io.openbeta.features.profile.ProfileUiAction.RetryClick
import io.openbeta.features.profile.ProfileUiAction.ShareClick
import io.openbeta.features.profile.ProfileUiAction.ShowAllImagesClick
import io.openbeta.features.profile.ProfileUiAction.SignOutClick
import io.openbeta.features.profile.ProfileUiAction.ViewLogbookClick
import io.openbeta.ui.common.theme.OpenBetaTheme
import kotlinx.coroutines.flow.flowOf
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_network_error_message
import openbeta.features.generated.resources.profile_screen_edit_profile_button_content_description
import openbeta.features.generated.resources.profile_screen_edit_profile_image_button_content_description
import openbeta.features.generated.resources.profile_screen_show_all_images_button_label
import openbeta.features.generated.resources.profile_screen_sign_out_button_label
import openbeta.features.generated.resources.profile_screen_view_logbook_button_label
import org.jetbrains.compose.resources.stringResource

private const val MIN_GALLERY_IMAGE = 6

@Composable
internal fun ProfileScreen(uiState: ProfileUiState) = Scaffold(
  topBar = { TopAppBar(uiState = uiState) },
  modifier = Modifier.fillMaxSize(),
) { paddingValues ->
  val images = uiState.images.collectAsLazyPagingItems()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(paddingValues)
      .padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Header(uiState = uiState)

    when (val content = uiState.content) {
      is ProfileContent.Loading -> Loading()
      is ProfileContent.Loaded -> ProfileScreenContent(
        content = content,
        images = images,
        uiState = uiState,
      )

      is ProfileContent.NetworkError -> NetworkError(uiState = uiState)
      is ProfileContent.UnknownError -> UnknownError(uiState = uiState)
    }
  }
}

@Composable
private fun TopAppBar(uiState: ProfileUiState) = TopAppBar(
  title = { },
  navigationIcon = { BackButton(onClick = { uiState.onAction(BackClick) }) },
  actions = {
    if (uiState.content is ProfileContent.Loaded && uiState.content.isCurrentUser) {
      EditProfileButton(onClick = { uiState.onAction(EditProfileClick) })
    }
    ShareButton(onClick = { uiState.onAction(ShareClick) })
  },
)

@Composable
private fun BackButton(onClick: () -> Unit) = IconButton(
  onClick = onClick,
) {
  Icon(
    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
    contentDescription = null,
  )
}

@Composable
private fun EditProfileButton(onClick: () -> Unit) = IconButton(
  onClick = onClick,
) {
  Icon(
    imageVector = Icons.Filled.Edit,
    contentDescription = stringResource(Res.string.profile_screen_edit_profile_button_content_description),
  )
}

@Composable
private fun ShareButton(onClick: () -> Unit) {
  IconButton(
    onClick = onClick,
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

@Composable
private fun Header(
  uiState: ProfileUiState,
  modifier: Modifier = Modifier,
) = Column(
  modifier = modifier,
  horizontalAlignment = Alignment.CenterHorizontally,
) {
  Box {
    ProfileImage(url = uiState.profileImage)

    if (uiState.content is ProfileContent.Loaded && uiState.content.isCurrentUser) {
      EditProfileImageButton(
        modifier = Modifier.align(Alignment.BottomEnd),
        onClick = { uiState.onAction(EditProfileImageClick) },
      )
    }
  }

  Text(
    modifier = Modifier.padding(top = 16.dp),
    text = uiState.name,
    style = MaterialTheme.typography.headlineMedium,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
  )

  Text(
    color = MaterialTheme.colorScheme.onSurface
      .copy(alpha = .5f),
    text = uiState.username,
    style = MaterialTheme.typography.headlineSmall,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
  )
}

@Composable
private fun ProfileScreenContent(
  content: ProfileContent.Loaded,
  images: LazyPagingItems<Image>,
  uiState: ProfileUiState,
  modifier: Modifier = Modifier,
) = Column(
  modifier = modifier.fillMaxSize(),
  horizontalAlignment = Alignment.CenterHorizontally,
) {
  if (content.user.bio.isNotBlank()) {
    Text(
      modifier = Modifier.padding(top = 16.dp),
      color = MaterialTheme.colorScheme.onSurface,
      text = content.user.bio,
      style = MaterialTheme.typography.bodyLarge,
    )
  }

  if (!content.isCurrentUser) {
    OutlinedButton(
      onClick = { uiState.onAction(ViewLogbookClick) },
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
      uiState = uiState,
    )
  }

  Spacer(modifier = Modifier.weight(1f))

  if (content.isCurrentUser) {
    SignOutButton(onClick = { uiState.onAction(SignOutClick) })
  }
}

@Composable
private fun ProfileImage(
  url: String?,
  modifier: Modifier = Modifier,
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
private fun EditProfileImageButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) = FilledIconButton(
  modifier = modifier,
  onClick = onClick,
) {
  Icon(
    imageVector = Icons.Filled.Edit,
    contentDescription = stringResource(Res.string.profile_screen_edit_profile_image_button_content_description),
  )
}

@Composable
private fun UserImages(
  images: LazyPagingItems<Image>,
  uiState: ProfileUiState,
  modifier: Modifier = Modifier,
) = Column(modifier = modifier) {
  ImageCarousel(
    modifier = Modifier
      .fillMaxWidth()
      .height(250.dp),
    images = images,
    shouldDisplayTags = true,
    canAddImage = false,
    onImageClick = { index -> uiState.onAction(ImageClick(index)) },
    onTagClick = { tag -> uiState.onAction(ImageTagClick(tag)) },
  )

  if (images.itemCount < MIN_GALLERY_IMAGE) return@Column

  Row(
    modifier = Modifier.fillMaxWidth()
      .wrapContentHeight()
      .padding(end = 8.dp),
    horizontalArrangement = Arrangement.End,
  ) {
    TextButton(
      onClick = { uiState.onAction(ShowAllImagesClick) },
    ) {
      Text(stringResource(Res.string.profile_screen_show_all_images_button_label))
    }
  }
}

@Composable
private fun SignOutButton(onClick: () -> Unit) = Button(
  modifier = Modifier.width(280.dp),
  onClick = onClick,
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
  uiState: ProfileUiState,
  modifier: Modifier = Modifier,
) = ErrorPlaceholder(
  modifier = modifier.fillMaxSize(),
  image = Icons.Rounded.WifiOff,
  message = stringResource(Res.string.common_network_error_message),
  showRetry = true,
  onRetryClick = { uiState.onAction(RetryClick) },
)

@Composable
private fun UnknownError(
  uiState: ProfileUiState,
  modifier: Modifier = Modifier,
) = ErrorPlaceholder(
  modifier = modifier.fillMaxSize(),
  image = Icons.Rounded.Warning,
  message = stringResource(Res.string.common_generic_error_message),
  showRetry = true,
  onRetryClick = { uiState.onAction(RetryClick) },
)

private val imageLogger = Logger.withTag("Profile Image")

private fun onImageLoading(url: String) = imageLogger.d { "Loading image $url" }

private fun onImageLoadingSuccess(url: String) = imageLogger.d { "Done loading image $url" }

private fun onImageLoadingError(
  url: String,
  error: Throwable,
) = imageLogger.e(error) { "Error loading image $url" }

@PreviewLightDark
@Composable
private fun ProfileScreenCurrentUserPreview() = OpenBetaTheme {
  ProfileScreen(
    uiState = ProfileUiState(
      name = "Madam Honda",
      username = "madamhonda",
      profileImage = null,
      content = ProfileContent.Loaded(
        user = User(
          id = "id",
          name = "Madam Honda",
          username = "madamhonda",
          bio = "Always looking for the next splitter crack.",
          profileImage = null,
        ),
        isCurrentUser = true,
      ),
      images = flowOf(PagingData.empty()),
      onAction = {},
    ),
  )
}

@PreviewLightDark
@Composable
private fun ProfileScreenLoadingPreview() = OpenBetaTheme {
  ProfileScreen(
    uiState = ProfileUiState(
      name = "Madam Honda",
      username = "madamhonda",
      profileImage = null,
      content = ProfileContent.Loading,
      images = flowOf(PagingData.empty()),
      onAction = {},
    ),
  )
}
