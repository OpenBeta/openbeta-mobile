package io.openbeta.features.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import io.openbeta.navigation.Screen
import io.openbeta.ui.common.compose.underline
import io.openbeta.ui.common.compose.url
import kotlinx.serialization.Serializable
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.about_screen_contact_description
import openbeta.features.generated.resources.about_screen_contact_header
import openbeta.features.generated.resources.about_screen_discord_handle
import openbeta.features.generated.resources.about_screen_discord_url
import openbeta.features.generated.resources.about_screen_github_handle
import openbeta.features.generated.resources.about_screen_github_url
import openbeta.features.generated.resources.about_screen_info_description
import openbeta.features.generated.resources.about_screen_info_header
import openbeta.features.generated.resources.about_screen_instagram_handle
import openbeta.features.generated.resources.about_screen_instagram_url
import openbeta.features.generated.resources.about_screen_rate_description
import openbeta.features.generated.resources.about_screen_rate_googleplay_short
import openbeta.features.generated.resources.about_screen_rate_googleplay_url
import openbeta.features.generated.resources.discord_logo
import openbeta.features.generated.resources.github_logo
import openbeta.features.generated.resources.instagram_glyph_gradient
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val LocalActionHandler =
  compositionLocalOf<AboutActionHandler> { object : AboutActionHandler {} }

@Serializable
class AboutScreen : Screen {

  @Composable
  override fun Content() {
    val viewModel = koinViewModel<AboutViewModel>()
    CompositionLocalProvider(LocalActionHandler provides viewModel) {
      AboutScreenContent()
    }
  }
}

// Display Content
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AboutScreenContent() {
  val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
  Scaffold(
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    topBar = {
      TopAppBar(
        scrollBehavior = scrollBehavior,
      )
    },
  ) { paddingValues ->
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(
          top = paddingValues.calculateTopPadding(),
          start = 16.dp,
          end = 16.dp,
        )
        .navigationBarsPadding()
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // About OpenBeta
      Info()

      // Contact OpenBeta
      Contact()

      // Rate OpenBeta
      Rate()
    }
  }
}

// All String Resources should be shared between Android and iOS
// Add TopAppBar and Back Button
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBar(scrollBehavior: TopAppBarScrollBehavior) = TopAppBar(
  title = { Text(text = "About") },
  navigationIcon = { BackButton() },
  scrollBehavior = scrollBehavior,
)

@Composable
private fun BackButton() {
  val actionHandler = LocalActionHandler.current
  IconButton(
    onClick = { actionHandler.onBackClicked() },
  ) {
    Icon(
      imageVector = Icons.AutoMirrored.Filled.ArrowBack,
      contentDescription = null,
    )
  }
}

@Composable
private fun Info(modifier: Modifier = Modifier) {
  Column(
    modifier = modifier
      .fillMaxWidth(),
  ) {
    Text(
      text = stringResource(Res.string.about_screen_info_header),
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.primary,
    )
    Text(
      text = stringResource(Res.string.about_screen_info_description),
      style = MaterialTheme.typography.bodyLarge,
    )
  }
}

@Composable
private fun Contact(modifier: Modifier = Modifier) {
  Column(
    modifier = modifier
      .fillMaxWidth(),
  ) {
    Text(
      text = stringResource(Res.string.about_screen_contact_header),
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.primary,
    )
    Text(
      text = stringResource(Res.string.about_screen_contact_description),
      style = MaterialTheme.typography.bodyLarge,
    )
    SocialMediaContactList()
  }
}

data class SocialMediaContact(
  val url: String,
  val handle: String,
  val icon: Painter,
)

@Composable
fun SocialMediaContactItem(contact: SocialMediaContact) {
  Row(
    modifier = Modifier
      .fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      painter = contact.icon,
      contentDescription = contact.url,
      modifier = Modifier
        .size(48.dp)
        .padding(8.dp),
    )

    Text(
      text = buildAnnotatedString {
        underline {
          url(
            contact.url,
          ) {
            append(contact.handle)
          }
        }
      },
      style = MaterialTheme.typography.bodyLarge,
      modifier = Modifier
        .weight(1f)
        .padding(start = 16.dp),
    )
  }
}

@Composable
fun SocialMediaContactList() {
  val contacts = listOf(
    SocialMediaContact(
      url = stringResource(Res.string.about_screen_github_url),
      handle = stringResource(Res.string.about_screen_github_handle),
      icon = painterResource(Res.drawable.github_logo),
    ),
    SocialMediaContact(
      url = stringResource(Res.string.about_screen_instagram_url),
      handle = stringResource(Res.string.about_screen_instagram_handle),
      icon = painterResource(Res.drawable.instagram_glyph_gradient),
    ),
    SocialMediaContact(
      url = stringResource(Res.string.about_screen_discord_url),
      handle = stringResource(Res.string.about_screen_discord_handle),
      icon = painterResource(Res.drawable.discord_logo),
    ),
  )
  //  Display contact list
  Column(
    modifier = Modifier.fillMaxSize(),
  ) {
    contacts.forEach { contact ->
      SocialMediaContactItem(contact = contact)
    }
  }
}

@Composable
private fun Rate(modifier: Modifier = Modifier) {
  val rateDescription = buildAnnotatedString {
    append(stringResource(Res.string.about_screen_rate_description))
    append(" ")

    val googlePlayUrl = stringResource(Res.string.about_screen_rate_googleplay_url)
    val googlePlayName = stringResource(Res.string.about_screen_rate_googleplay_short)
    underline {
      url(googlePlayUrl) {
        append(googlePlayName)
      }
      append("!")
    }
  }

  Column(
    modifier = modifier.fillMaxWidth(),
  ) {
    Text(
      text = "Feedback",
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.primary,
    )
    Text(
      text = rateDescription,
      style = MaterialTheme.typography.bodyLarge,
    )
  }
}
