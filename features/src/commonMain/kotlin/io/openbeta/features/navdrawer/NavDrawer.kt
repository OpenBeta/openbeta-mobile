package io.openbeta.features.navdrawer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import io.openbeta.data.user.User
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.automirrored.outlined.Login
import io.openbeta.features.common.icons.filled.AccountCircle
import io.openbeta.features.common.icons.filled.Download
import io.openbeta.features.common.icons.outlined.Book
import io.openbeta.features.common.icons.outlined.Bookmarks
import io.openbeta.features.common.icons.outlined.Flag
import io.openbeta.features.common.icons.outlined.Forum
import io.openbeta.features.common.icons.outlined.Info
import io.openbeta.features.common.icons.outlined.Person
import io.openbeta.features.common.icons.outlined.Settings
import io.openbeta.features.navdrawer.NavDrawerUiAction.AboutClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.BookmarksClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.DownloadsClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.FeatureFlagsClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.FeedbackClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.ForumsClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.LogBookClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.ProfileClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.RateAppClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.SettingsClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.SignInClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.VersionClick
import io.openbeta.ui.common.compose.color
import io.openbeta.ui.common.theme.OpenBetaTheme
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_app_title
import openbeta.features.generated.resources.nav_drawer_about_button_label
import openbeta.features.generated.resources.nav_drawer_bookmarks_button_label
import openbeta.features.generated.resources.nav_drawer_downloads_button_label
import openbeta.features.generated.resources.nav_drawer_feature_flags_button_label
import openbeta.features.generated.resources.nav_drawer_feedback_button_label
import openbeta.features.generated.resources.nav_drawer_forums_button_label
import openbeta.features.generated.resources.nav_drawer_log_book_button_label
import openbeta.features.generated.resources.nav_drawer_profile_button_label
import openbeta.features.generated.resources.nav_drawer_rate_app_button_label
import openbeta.features.generated.resources.nav_drawer_settings_button_label
import openbeta.features.generated.resources.nav_drawer_sign_in_button_label
import openbeta.features.generated.resources.nav_drawer_version_label
import openbeta.features.generated.resources.openbeta_logo
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun NavDrawer(uiState: NavDrawerUiState) = ModalDrawerSheet {
  if (uiState.user == null) {
    Header(modifier = Modifier.padding(16.dp))
  } else {
    UserHeader(
      modifier = Modifier
        .fillMaxWidth()
        .clickable(
          role = Role.Button,
          onClick = { uiState.onAction(ProfileClick) },
        )
        .padding(16.dp),
      user = uiState.user,
    )
  }

  HorizontalDivider(
    modifier = Modifier
      .padding(vertical = 16.dp),
  )

  if (uiState.user != null) {
    ProfileDrawerItem(
      onClick = { uiState.onAction(ProfileClick) },
    )

    LogBookDrawerItem(
      onClick = { uiState.onAction(LogBookClick) },
    )
  }

  BookmarksDrawerItem(
    onClick = { uiState.onAction(BookmarksClick) },
  )

  DownloadsDrawerItem(
    onClick = { uiState.onAction(DownloadsClick) },
  )

  ForumsDrawerItem(
    onClick = { uiState.onAction(ForumsClick) },
  )

  SettingsDrawerItem(
    onClick = { uiState.onAction(SettingsClick) },
  )

  AboutDrawerItem(
    onClick = { uiState.onAction(AboutClick) },
  )

  AnimatedVisibility(uiState.showFeatureFlags) {
    FeatureFlagsDrawerItem(
      onClick = { uiState.onAction(FeatureFlagsClick) },
    )
  }

  if (uiState.user == null) {
    SignInButton(
      modifier = Modifier.padding(
        top = 16.dp,
        start = 16.dp,
        end = 16.dp,
      ).fillMaxWidth(),
      onClick = { uiState.onAction(SignInClick) },
    )
  }

  Spacer(modifier = Modifier.weight(1f))

  VersionText(
    modifier = Modifier.padding(bottom = 8.dp)
      .align(CenterHorizontally),
    version = uiState.version,
    onClick = { uiState.onAction(VersionClick) },
  )

  RateAndFeedbackRow(
    modifier = Modifier.align(CenterHorizontally)
      .padding(bottom = 8.dp),
    onUiAction = uiState.onAction,
  )
}

@Composable
private fun Header(modifier: Modifier = Modifier) = Row(
  modifier = modifier,
  verticalAlignment = CenterVertically,
  horizontalArrangement = spacedBy(16.dp),
) {
  Image(
    modifier = Modifier.size(64.dp),
    imageVector = vectorResource(Res.drawable.openbeta_logo),
    contentDescription = null,
    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
  )
  Text(
    text = stringResource(Res.string.common_app_title),
    style = MaterialTheme.typography.headlineMedium,
  )
}

@Composable
private fun UserHeader(
  user: User,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier,
  verticalAlignment = CenterVertically,
  horizontalArrangement = spacedBy(16.dp),
) {
  val defaultProfileImagePainter = rememberVectorPainter(Icons.Filled.AccountCircle)
  val profileImageRequest = ImageRequest.Builder(LocalPlatformContext.current)
    .data(user.profileImage)
    .crossfade(true)
    .build()
  AsyncImage(
    modifier = Modifier.size(64.dp)
      .clip(CircleShape),
    model = profileImageRequest,
    contentScale = ContentScale.Crop,
    contentDescription = null,
    placeholder = defaultProfileImagePainter,
    fallback = defaultProfileImagePainter,
    error = defaultProfileImagePainter,
  )
  Column {
    Text(
      text = user.name,
      style = MaterialTheme.typography.titleLarge,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Text(
      color = MaterialTheme.colorScheme.onSurface
        .copy(alpha = .5f),
      text = user.username,
      style = MaterialTheme.typography.titleMedium,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun ProfileDrawerItem(
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) = NavigationDrawerItem(
  modifier = modifier,
  icon = {
    Icon(
      imageVector = Icons.Outlined.Person,
      contentDescription = null,
    )
  },
  label = {
    Text(text = stringResource(Res.string.nav_drawer_profile_button_label))
  },
  selected = false,
  onClick = { onClick() },
)

@Composable
private fun LogBookDrawerItem(
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) = NavigationDrawerItem(
  modifier = modifier,
  icon = {
    Icon(
      imageVector = Icons.Outlined.Book,
      contentDescription = null,
    )
  },
  label = {
    Text(text = stringResource(Res.string.nav_drawer_log_book_button_label))
  },
  selected = false,
  onClick = { onClick() },
)

@Composable
private fun BookmarksDrawerItem(
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) = NavigationDrawerItem(
  modifier = modifier,
  icon = {
    Icon(
      imageVector = Icons.Outlined.Bookmarks,
      contentDescription = null,
    )
  },
  label = {
    Text(text = stringResource(Res.string.nav_drawer_bookmarks_button_label))
  },
  selected = false,
  onClick = { onClick() },
)

@Composable
private fun DownloadsDrawerItem(
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) = NavigationDrawerItem(
  modifier = modifier,
  icon = {
    Icon(
      imageVector = Icons.Filled.Download,
      contentDescription = null,
    )
  },
  label = {
    Text(text = stringResource(Res.string.nav_drawer_downloads_button_label))
  },
  selected = false,
  onClick = { onClick() },
)

@Composable
private fun ForumsDrawerItem(
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) = NavigationDrawerItem(
  modifier = modifier,
  icon = {
    Icon(
      imageVector = Icons.Outlined.Forum,
      contentDescription = null,
    )
  },
  label = {
    Text(text = stringResource(Res.string.nav_drawer_forums_button_label))
  },
  selected = false,
  onClick = { onClick() },
)

@Composable
private fun SettingsDrawerItem(
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) = NavigationDrawerItem(
  modifier = modifier,
  icon = {
    Icon(
      imageVector = Icons.Outlined.Settings,
      contentDescription = null,
    )
  },
  label = {
    Text(text = stringResource(Res.string.nav_drawer_settings_button_label))
  },
  selected = false,
  onClick = { onClick() },
)

@Composable
private fun AboutDrawerItem(
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) = NavigationDrawerItem(
  modifier = modifier,
  icon = {
    Icon(
      imageVector = Icons.Outlined.Info,
      contentDescription = null,
    )
  },
  label = {
    Text(text = stringResource(Res.string.nav_drawer_about_button_label))
  },
  selected = false,
  onClick = { onClick() },
)

@Composable
private fun FeatureFlagsDrawerItem(
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) = NavigationDrawerItem(
  modifier = modifier,
  icon = {
    Icon(
      imageVector = Icons.Outlined.Flag,
      contentDescription = null,
    )
  },
  label = {
    Text(text = stringResource(Res.string.nav_drawer_feature_flags_button_label))
  },
  selected = false,
  onClick = { onClick() },
)

@Composable
private fun SignInButton(
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) = Button(
  modifier = modifier,
  onClick = { onClick() },
) {
  Icon(
    imageVector = Icons.AutoMirrored.Outlined.Login,
    contentDescription = null,
  )
  Spacer(modifier = Modifier.width(8.dp))
  Text(
    modifier = Modifier.align(CenterVertically),
    text = stringResource(Res.string.nav_drawer_sign_in_button_label),
  )
}

@Composable
private fun VersionText(
  version: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) = Text(
  modifier = modifier
    .clip(CircleShape)
    .clickable(onClick = onClick)
    .padding(horizontal = 12.dp, vertical = 4.dp),
  text = stringResource(
    resource = Res.string.nav_drawer_version_label,
    formatArgs = arrayOf(version),
  ),
  maxLines = 1,
  color = MaterialTheme.colorScheme.onSurface.copy(alpha = .5f),
  style = MaterialTheme.typography.labelSmall,
)

@Composable
private fun RateAndFeedbackRow(
  modifier: Modifier = Modifier,
  onUiAction: (NavDrawerUiAction) -> Unit,
) = Row(
  modifier = modifier,
  verticalAlignment = CenterVertically,
) {
  TextButton(
    onClick = { onUiAction(RateAppClick) },
  ) {
    Text(stringResource(Res.string.nav_drawer_rate_app_button_label))
  }
  Text(
    text = " • ",
    style = MaterialTheme.typography.titleSmall,
    color = MaterialTheme.colorScheme.primary,
  )
  TextButton(
    onClick = { onUiAction(FeedbackClick) },
  ) {
    Text(stringResource(Res.string.nav_drawer_feedback_button_label))
  }
}

@PreviewLightDark
@Composable
private fun SearchScreenNavDrawerPreview() = OpenBetaTheme {
  NavDrawer(
    uiState = NavDrawerUiState(
      user = null,
      version = "1.0.0",
      showFeatureFlags = false,
      onAction = {},
    ),
  )
}

@PreviewLightDark
@Composable
private fun AuthenticatedNavDrawerPreview() = OpenBetaTheme {
  NavDrawer(
    uiState = NavDrawerUiState(
      user = User(
        id = "",
        name = "Madam Honda",
        username = "madam.honda@gmail.com",
        bio = "",
        profileImage = "",
      ),
      version = "1.0.0",
      showFeatureFlags = false,
      onAction = {},
    ),
  )
}
