package io.openbeta.features.search

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import io.openbeta.ui.common.compose.color
import io.openbeta.ui.common.compose.url
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_app_title
import openbeta.features.generated.resources.common_privacy_policy_label
import openbeta.features.generated.resources.common_terms_of_use_label
import openbeta.features.generated.resources.common_urls_privacy_policy
import openbeta.features.generated.resources.common_urls_terms_of_use
import openbeta.features.generated.resources.nav_drawer_about_button_label
import openbeta.features.generated.resources.nav_drawer_bookmarks_button_label
import openbeta.features.generated.resources.nav_drawer_log_book_button_label
import openbeta.features.generated.resources.nav_drawer_profile_button_label
import openbeta.features.generated.resources.nav_drawer_settings_button_label
import openbeta.features.generated.resources.nav_drawer_sign_in_button_label
import openbeta.features.generated.resources.openbeta_logo
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

private val LocalActionHandler = compositionLocalOf<SearchScreenNavDrawerActionHandler> {
  object : SearchScreenNavDrawerActionHandler {}
}

@Composable
internal fun SearchScreenNavDrawer(actionHandler: SearchScreenNavDrawerActionHandler) =
  CompositionLocalProvider(LocalActionHandler provides actionHandler) {
    SearchScreenNavDrawerContent()
  }

@Composable
private fun SearchScreenNavDrawerContent() = ModalDrawerSheet {
  val actionHandler = LocalActionHandler.current
  Header(
    modifier = Modifier.padding(16.dp),
  )

  HorizontalDivider(
    modifier = Modifier
      .padding(vertical = 16.dp),
  )

  ProfileDrawerItem(
    onClick = { },
  )

  LogBookDrawerItem(
    onClick = { },
  )

  BookmarksDrawerItem(
    onClick = { },
  )

  SettingsDrawerItem(
    onClick = { actionHandler.onSettingsClicked() },
  )

  AboutDrawerItem(
    onClick = { },
  )

  SignInButton(
    modifier = Modifier.padding(horizontal = 16.dp)
      .padding(top = 16.dp)
      .fillMaxWidth(),
    onClick = { },
  )

  Spacer(modifier = Modifier.weight(1f))

  PrivacyPolicyAndTermsOfServiceText(
    modifier = Modifier.align(CenterHorizontally),
  )
}

@Composable
private fun Header(modifier: Modifier = Modifier) = Row(
  modifier = modifier,
  verticalAlignment = CenterVertically,
  horizontalArrangement = spacedBy(16.dp),
) {
  Image(
    vectorResource(Res.drawable.openbeta_logo),
    contentDescription = null,
  )
  Text(
    text = stringResource(Res.string.common_app_title),
    style = MaterialTheme.typography.headlineMedium,
  )
}

@Composable
private fun ProfileDrawerItem(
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
private fun SignInButton(
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) = FilledTonalButton(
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
private fun PrivacyPolicyAndTermsOfServiceText(modifier: Modifier = Modifier) {
  val termsOfServiceAndPrivacyPolicyText = buildAnnotatedString {
    color(MaterialTheme.colorScheme.primary) {
      url(stringResource(Res.string.common_urls_terms_of_use)) {
        append(stringResource(Res.string.common_terms_of_use_label))
      }

      append(" • ")

      url(stringResource(Res.string.common_urls_privacy_policy)) {
        append(stringResource(Res.string.common_privacy_policy_label))
      }
    }
  }
  Text(
    modifier = modifier,
    text = termsOfServiceAndPrivacyPolicyText,
    style = MaterialTheme.typography.titleSmall,
  )
}
