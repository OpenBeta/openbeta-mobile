package io.openbeta.features.about

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.TosAndPrivacyPolicyText
import io.openbeta.navigation.Screen
import io.openbeta.ui.common.compose.underline
import io.openbeta.ui.common.compose.url
import kotlinx.serialization.Serializable
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.about_screen_body
import openbeta.features.generated.resources.about_screen_donate_button_label
import openbeta.features.generated.resources.about_screen_donate_header
import openbeta.features.generated.resources.about_screen_donate_message
import openbeta.features.generated.resources.about_screen_follow_us_header
import openbeta.features.generated.resources.about_screen_follow_us_message
import openbeta.features.generated.resources.about_screen_get_involved_header
import openbeta.features.generated.resources.about_screen_get_involved_message
import openbeta.features.generated.resources.about_screen_title
import openbeta.features.generated.resources.common_learn_more_button_label
import openbeta.features.generated.resources.common_urls_open_beta_get_involved
import openbeta.features.generated.resources.ic_discord
import openbeta.features.generated.resources.ic_github
import openbeta.features.generated.resources.ic_instagram
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val LocalActionHandler = compositionLocalOf<AboutActionHandler> { object : AboutActionHandler {} }

@Serializable
class AboutScreen : Screen {

  @Composable
  override fun Content() {
    val viewModel = koinViewModel<AboutViewModel>()

    CompositionLocalProvider(LocalActionHandler provides viewModel) {
      AboutScreenScaffold()
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AboutScreenScaffold() {
  val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
  Scaffold(
    modifier = Modifier
      .fillMaxSize()
      .nestedScroll(scrollBehavior.nestedScrollConnection),
    topBar = {
      TopAppBar(
        scrollBehavior = scrollBehavior,
      )
    },
  ) { paddingValues ->
    AboutScreenContent(
      modifier = Modifier
        .fillMaxSize()
        .padding(top = paddingValues.calculateTopPadding()),
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBar(scrollBehavior: TopAppBarScrollBehavior) = TopAppBar(
  title = { Text(stringResource(Res.string.about_screen_title)) },
  navigationIcon = { BackButton() },
  scrollBehavior = scrollBehavior,
)

@Composable
private fun BackButton() {
  val actionHandler = LocalActionHandler.current
  IconButton(
    onClick = { actionHandler.onBackClick() },
  ) {
    Icon(
      imageVector = Icons.AutoMirrored.Filled.ArrowBack,
      contentDescription = null,
    )
  }
}

@Composable
private fun AboutScreenContent(modifier: Modifier = Modifier) = Column(
  modifier = modifier
    .padding(horizontal = 16.dp)
    .navigationBarsPadding()
    .verticalScroll(rememberScrollState()),
) {
  Body()

  FollowUsHeader(
    modifier = Modifier.padding(top = 16.dp),
  )
  FollowUsBody()
  FollowUsButtonRow(
    modifier = Modifier.padding(top = 8.dp),
  )

  GetInvolvedHeader(
    modifier = Modifier.padding(top = 16.dp),
  )
  GetInvolvedBody()

  DonateHeader(
    modifier = Modifier.padding(top = 16.dp),
  )
  DonateBody()
  DonateButton(
    modifier = Modifier.align(CenterHorizontally)
      .padding(top = 16.dp),
  )

  Spacer(modifier = Modifier.weight(1f))

  TosAndPrivacyPolicyText(
    modifier = Modifier.align(CenterHorizontally)
      .padding(bottom = 16.dp),
  )
}

@Composable
private fun Body() = Text(
  modifier = Modifier.fillMaxWidth(),
  text = stringResource(Res.string.about_screen_body),
  style = MaterialTheme.typography.bodyMedium,
)

@Composable
private fun FollowUsHeader(modifier: Modifier = Modifier) = Text(
  modifier = modifier,
  text = stringResource(Res.string.about_screen_follow_us_header),
  style = MaterialTheme.typography.titleLarge,
)

@Composable
private fun FollowUsBody() = Text(
  modifier = Modifier.fillMaxWidth(),
  text = stringResource(Res.string.about_screen_follow_us_message),
  style = MaterialTheme.typography.bodyMedium,
)

@Composable
private fun FollowUsButtonRow(modifier: Modifier = Modifier) = Row(
  modifier = modifier,
) {
  InstagramButton()
  DiscordButton()
  GithubButton()
}

@Composable
private fun InstagramButton() {
  val actionHandler = LocalActionHandler.current
  IconButton(
    onClick = { actionHandler.onInstagramClick() },
  ) {
    Icon(
      modifier = Modifier.size(24.dp),
      painter = painterResource(Res.drawable.ic_instagram),
      contentDescription = null,
    )
  }
}

@Composable
private fun DiscordButton() {
  val actionHandler = LocalActionHandler.current
  IconButton(
    onClick = { actionHandler.onDiscordClick() },
  ) {
    Icon(
      modifier = Modifier.size(24.dp),
      painter = painterResource(Res.drawable.ic_discord),
      contentDescription = null,
    )
  }
}

@Composable
private fun GithubButton() {
  val actionHandler = LocalActionHandler.current
  IconButton(
    onClick = { actionHandler.onGithubClick() },
  ) {
    Icon(
      modifier = Modifier.size(24.dp),
      painter = painterResource(Res.drawable.ic_github),
      contentDescription = null,
    )
  }
}

@Composable
private fun GetInvolvedHeader(modifier: Modifier = Modifier) = Text(
  modifier = modifier,
  text = stringResource(Res.string.about_screen_get_involved_header),
  style = MaterialTheme.typography.titleLarge,
)

@Composable
private fun GetInvolvedBody() {
  val getInvolvedMessage = buildAnnotatedString {
    append(stringResource(Res.string.about_screen_get_involved_message))
    append(" ")
    underline {
      url(stringResource(Res.string.common_urls_open_beta_get_involved)) {
        append(stringResource(Res.string.common_learn_more_button_label))
      }
    }
  }
  Text(
    modifier = Modifier.fillMaxWidth(),
    text = getInvolvedMessage,
    style = MaterialTheme.typography.bodyMedium,
  )
}

@Composable
private fun DonateHeader(modifier: Modifier = Modifier) = Text(
  modifier = modifier,
  text = stringResource(Res.string.about_screen_donate_header),
  style = MaterialTheme.typography.titleLarge,
)

@Composable
private fun DonateBody() = Text(
  modifier = Modifier.fillMaxWidth(),
  text = stringResource(Res.string.about_screen_donate_message),
  style = MaterialTheme.typography.bodyMedium,
)

@Composable
private fun DonateButton(modifier: Modifier = Modifier) {
  val actionHandler = LocalActionHandler.current
  FilledTonalButton(
    modifier = modifier.width(280.dp),
    onClick = { actionHandler.onDonateClick() },
  ) {
    Text(stringResource(Res.string.about_screen_donate_button_label))
  }
}
