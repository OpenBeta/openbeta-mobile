package io.openbeta.features.about

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.openbeta.features.about.AboutUiAction.BackClick
import io.openbeta.features.about.AboutUiAction.DiscordClick
import io.openbeta.features.about.AboutUiAction.DonateClick
import io.openbeta.features.about.AboutUiAction.GithubClick
import io.openbeta.features.about.AboutUiAction.InstagramClick
import io.openbeta.features.common.TosAndPrivacyPolicyText
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.automirrored.filled.ArrowBack
import io.openbeta.navigation.Screen
import io.openbeta.ui.common.compose.underline
import io.openbeta.ui.common.compose.url
import io.openbeta.ui.common.theme.OpenBetaTheme
import kotlinx.serialization.Serializable
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.about_screen_body
import openbeta.features.generated.resources.about_screen_donate_button_label
import openbeta.features.generated.resources.about_screen_donate_header
import openbeta.features.generated.resources.about_screen_donate_message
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

@Serializable
data object AboutScreen : Screen {

  @Composable
  override fun Content() {
    val viewModel = koinViewModel<AboutViewModel>()

    AboutScreenScaffold(onUiAction = viewModel::onUiAction)
  }
}

@Composable
internal fun AboutScreenScaffold(onUiAction: (AboutUiAction) -> Unit) {
  val scrollState = rememberScrollState()
  val topAppBarState = rememberTopAppBarState()
  val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(
    state = topAppBarState,
    canScroll = {
      topAppBarState.collapsedFraction > 0 ||
        scrollState.canScrollBackward ||
        scrollState.canScrollForward
    },
  )
  Scaffold(
    modifier = Modifier
      .fillMaxSize()
      .nestedScroll(scrollBehavior.nestedScrollConnection),
    topBar = {
      TopAppBar(
        scrollBehavior = scrollBehavior,
        onUiAction = onUiAction,
      )
    },
  ) { paddingValues ->
    AboutScreenContent(
      modifier = Modifier
        .padding(paddingValues)
        .fillMaxSize(),
      scrollState = scrollState,
      onUiAction = onUiAction,
    )
  }
}

@Composable
private fun TopAppBar(
  scrollBehavior: TopAppBarScrollBehavior,
  onUiAction: (AboutUiAction) -> Unit,
) = TopAppBar(
  title = { Text(stringResource(Res.string.about_screen_title)) },
  navigationIcon = { BackButton(onUiAction = onUiAction) },
  scrollBehavior = scrollBehavior,
)

@Composable
private fun BackButton(onUiAction: (AboutUiAction) -> Unit) {
  IconButton(
    onClick = { onUiAction(BackClick) },
  ) {
    Icon(
      imageVector = Icons.AutoMirrored.Filled.ArrowBack,
      contentDescription = null,
    )
  }
}

@Composable
private fun AboutScreenContent(
  scrollState: ScrollState,
  onUiAction: (AboutUiAction) -> Unit,
  modifier: Modifier = Modifier,
) = Column(
  modifier = modifier
    .padding(horizontal = 16.dp)
    .verticalScroll(scrollState),
) {
  Body()

  GetInvolvedHeader(modifier = Modifier.padding(top = 16.dp))
  GetInvolvedBody()

  SocialButtonRow(onUiAction = onUiAction)

  DonateHeader(
    modifier = Modifier.padding(top = 16.dp),
  )
  DonateBody()
  DonateButton(
    modifier = Modifier.align(CenterHorizontally)
      .padding(top = 16.dp),
    onUiAction = onUiAction,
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
private fun SocialButtonRow(
  modifier: Modifier = Modifier,
  onUiAction: (AboutUiAction) -> Unit,
) = Row(
  modifier = modifier,
) {
  InstagramButton(onUiAction = onUiAction)
  DiscordButton(onUiAction = onUiAction)
  GithubButton(onUiAction = onUiAction)
}

@Composable
private fun InstagramButton(onUiAction: (AboutUiAction) -> Unit) {
  IconButton(
    onClick = { onUiAction(InstagramClick) },
  ) {
    Icon(
      modifier = Modifier.size(24.dp),
      painter = painterResource(Res.drawable.ic_instagram),
      contentDescription = null,
    )
  }
}

@Composable
private fun DiscordButton(onUiAction: (AboutUiAction) -> Unit) {
  IconButton(
    onClick = { onUiAction(DiscordClick) },
  ) {
    Icon(
      modifier = Modifier.size(24.dp),
      painter = painterResource(Res.drawable.ic_discord),
      contentDescription = null,
    )
  }
}

@Composable
private fun GithubButton(onUiAction: (AboutUiAction) -> Unit) {
  IconButton(
    onClick = { onUiAction(GithubClick) },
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
private fun DonateButton(
  modifier: Modifier = Modifier,
  onUiAction: (AboutUiAction) -> Unit,
) {
  FilledTonalButton(
    modifier = modifier.width(280.dp),
    onClick = { onUiAction(DonateClick) },
  ) {
    Text(stringResource(Res.string.about_screen_donate_button_label))
  }
}

@PreviewLightDark
@Composable
private fun AboutScreenPreview() = OpenBetaTheme {
  AboutScreenScaffold(onUiAction = {})
}
