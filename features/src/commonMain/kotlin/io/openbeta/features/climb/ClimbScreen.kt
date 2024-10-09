package io.openbeta.features.climb

import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.constraintlayout.compose.Visibility
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.openbeta.data.climb.Climb
import io.openbeta.features.common.Images
import io.openbeta.features.common.MarkdownView
import io.openbeta.features.common.MetadataCard
import io.openbeta.navigation.Screen
import io.openbeta.ui.common.compose.bold
import io.openbeta.ui.common.compose.clickable
import io.openbeta.ui.common.compose.underline
import io.openbeta.ui.common.compose.url
import io.openbeta.util.common.date.monthYearFormat
import kotlinx.serialization.Serializable
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.climb_screen_description_header
import openbeta.features.generated.resources.climb_screen_description_placeholder
import openbeta.features.generated.resources.climb_screen_location_header
import openbeta.features.generated.resources.climb_screen_protection_header
import openbeta.features.generated.resources.climb_screen_show_all_images_button_label
import openbeta.features.generated.resources.common_bookmark_button_label
import openbeta.features.generated.resources.common_share_button_label
import openbeta.features.generated.resources.common_urls_open_beta
import openbeta.features.generated.resources.common_urls_open_beta_no_scheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private const val MIN_GALLERY_IMAGE = 6

@Serializable
data class ClimbScreen(
  private val id: String,
  private val name: String,
  private val path: ArrayList<String>,
) : Screen {

  @OptIn(ExperimentalMaterial3Api::class)
  @Composable
  override fun Content() {
    val viewModel = koinViewModel<ClimbViewModel> {
      parametersOf(ClimbScreenArgs(id, name, path))
    }
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()

    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

    Scaffold(
      modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
      topBar = {
        TopAppBar(
          onBackClick = viewModel::onBackClick,
          scrollBehavior = scrollBehavior,
        )
      },
    ) { padding ->

      when (val currentViewState = viewState) {
        is ClimbViewState.Content -> Content(
          modifier = Modifier
            .padding(top = padding.calculateTopPadding())
            .verticalScroll(rememberScrollState()),
          climb = currentViewState.climb,
          onPathSectionClick = viewModel::onPathSectionClick,
          onLocationClick = viewModel::onLocationClick,
          onShowAllImagesClick = viewModel::onShowAllImagesClick,
          onBookmarkClick = viewModel::onBookmarkClick,
          onShareClick = viewModel::onShareClick,
          onImageClick = viewModel::onImageClick,
        )

        is ClimbViewState.Loading -> Loading(
          modifier = Modifier.padding(top = padding.calculateTopPadding()),
          viewState = currentViewState,
        )

        ClimbViewState.Idle -> Unit
      }
    }
  }
}

@Composable
internal fun Loading(
  modifier: Modifier = Modifier,
  viewState: ClimbViewState.Loading,
) = ConstraintLayout(
  modifier = modifier.fillMaxSize(),
) {
  val (path, name, loadingIndicator) = createRefs()

  Path(
    modifier = Modifier
      .constrainAs(path) {
        start.linkTo(parent.start)
        top.linkTo(parent.top)
      }
      .padding(horizontal = 16.dp),
    path = viewState.path,
    onPathSectionClick = { },
  )

  Text(
    modifier = Modifier
      .constrainAs(name) {
        start.linkTo(parent.start)
        top.linkTo(path.bottom)
      }
      .padding(horizontal = 16.dp),
    text = viewState.name,
    style = MaterialTheme.typography.headlineMedium,
  )

  CircularProgressIndicator(
    modifier = Modifier.constrainAs(loadingIndicator) {
      top.linkTo(name.bottom)
      start.linkTo(parent.start)
      end.linkTo(parent.end)
      bottom.linkTo(parent.bottom)
    },
  )
}

@Composable
internal fun Content(
  modifier: Modifier = Modifier,
  climb: Climb,
  onPathSectionClick: (String) -> Unit,
  onLocationClick: () -> Unit,
  onShowAllImagesClick: () -> Unit,
  onBookmarkClick: () -> Unit,
  onShareClick: () -> Unit,
  onImageClick: (Int) -> Unit,
) = ConstraintLayout(
  modifier = modifier.fillMaxWidth(),
) {
  val (
    path,
    name,
    image,
    metadataCard,
    showAllImages,
    climbInfoCard,
    buttonRow,
    description,
    location,
    protection,
  ) = createRefs()

  Path(
    modifier = Modifier
      .constrainAs(path) {
        start.linkTo(parent.start)
        top.linkTo(parent.top)
      }
      .padding(horizontal = 16.dp),
    path = climb.pathTokens,
    onPathSectionClick = onPathSectionClick,
  )

  Text(
    modifier = Modifier
      .constrainAs(name) {
        start.linkTo(parent.start)
        top.linkTo(path.bottom)
      }
      .padding(horizontal = 16.dp),
    text = climb.name,
    style = MaterialTheme.typography.headlineMedium,
  )

  Images(
    modifier = Modifier
      .constrainAs(image) {
        top.linkTo(
          anchor = name.bottom,
          margin = 16.dp,
        )
        start.linkTo(parent.start)
        end.linkTo(parent.end)
        width = Dimension.fillToConstraints
      }
      .heightIn(
        min = 250.dp,
        max = 250.dp,
      )
      .padding(horizontal = 8.dp),
    urls = climb.media,
    onImageClick = { onImageClick(it) },
  )

  TextButton(
    modifier = Modifier
      .constrainAs(showAllImages) {
        top.linkTo(image.bottom)
        end.linkTo(parent.end)

        visibility = if (climb.media.size >= MIN_GALLERY_IMAGE) Visibility.Visible else Visibility.Gone
      }
      .padding(
        end = 8.dp,
      ),
    onClick = { onShowAllImagesClick() },
  ) {
    Text(
      text = stringResource(Res.string.climb_screen_show_all_images_button_label),
    )
  }

  MetadataCard(
    modifier = Modifier
      .constrainAs(metadataCard) {
        top.linkTo(
          anchor = image.bottom,
          margin = 16.dp,
        )
        start.linkTo(parent.start)

        visibility = if (climb.hasMetadata) Visibility.Visible else Visibility.Gone
      }
      .padding(start = 16.dp)
      .wrapContentWidth(),
    location = climb.location,
    createdAt = climb.metadata.createdAt?.monthYearFormat(),
    updatedAt = climb.metadata.updatedAt?.monthYearFormat(),
    onLocationClick = onLocationClick,
    firstAscent = climb.fa,
  )

  ClimbInfoCard(
    modifier = Modifier
      .constrainAs(climbInfoCard) {
        top.linkTo(
          anchor = image.bottom,
          margin = 16.dp,
        )
        end.linkTo(
          anchor = parent.end,
        )
      }
      .padding(end = 16.dp),
    grade = climb.grade,
    type = climb.types,
    height = climb.length,
    pitches = if (climb.pitches.isNotEmpty()) climb.pitches.size else 1,
  )

  ButtonRow(
    modifier = Modifier.constrainAs(buttonRow) {
      top.linkTo(metadataCard.bottom)
      start.linkTo(parent.start)
    },
    onBookmarkClick = { onBookmarkClick() },
    onShareClick = { onShareClick() },
  )

  Description(
    modifier = Modifier
      .constrainAs(description) {
        top.linkTo(
          anchor = buttonRow.bottom,
          margin = 8.dp,
        )
        start.linkTo(parent.start)
        end.linkTo(parent.end)

        width = Dimension.fillToConstraints
      }
      .padding(horizontal = 16.dp),
    text = climb.description.general,
  )

  Location(
    modifier = Modifier
      .constrainAs(location) {
        top.linkTo(
          anchor = description.bottom,
          margin = 8.dp,
        )
        start.linkTo(parent.start)
        end.linkTo(parent.end)

        width = Dimension.fillToConstraints
        visibility = if (climb.description.location.isNotBlank()) Visibility.Visible else Visibility.Gone
      }
      .padding(horizontal = 16.dp),
    text = climb.description.location,
  )

  Protection(
    modifier = Modifier
      .constrainAs(protection) {
        top.linkTo(
          anchor = location.bottom,
          margin = 8.dp,
        )
        start.linkTo(parent.start)
        end.linkTo(parent.end)

        width = Dimension.fillToConstraints
        visibility = if (climb.description.protection.isNotBlank()) Visibility.Visible else Visibility.Gone
      }
      .padding(horizontal = 16.dp),
    text = climb.description.protection,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBar(
  onBackClick: () -> Unit,
  scrollBehavior: TopAppBarScrollBehavior,
) = TopAppBar(
  title = { },
  navigationIcon = {
    NavigationButton(
      onClick = onBackClick,
    )
  },
  scrollBehavior = scrollBehavior,
)

@Composable
private fun NavigationButton(onClick: () -> Unit) = IconButton(
  onClick = onClick,
) {
  Icon(
    imageVector = Icons.AutoMirrored.Default.ArrowBack,
    contentDescription = null,
  )
}

@Composable
private fun Path(
  modifier: Modifier = Modifier,
  path: List<String>,
  onPathSectionClick: (String) -> Unit,
) {
  val pathString = buildAnnotatedString {
    path.dropLast(1).forEach {
      clickable(
        tag = it,
        onClick = { onPathSectionClick(it) },
      ) {
        append(it)
      }
      append(" / ")
    }
    bold {
      clickable(
        tag = path.last(),
        onClick = { onPathSectionClick(path.last()) },
      ) {
        append(path.last())
      }
    }
  }
  Text(
    modifier = modifier,
    text = pathString,
    style = MaterialTheme.typography.bodyLarge,
  )
}

@Composable
private fun ButtonRow(
  modifier: Modifier,
  onBookmarkClick: () -> Unit,
  onShareClick: () -> Unit,
) = LazyRow(
  modifier = modifier.padding(
    top = 8.dp,
  ),
  contentPadding = PaddingValues(
    horizontal = 16.dp,
  ),
  horizontalArrangement = spacedBy(8.dp),
) {
  item {
    BookmarkButton(
      onClick = { onBookmarkClick() },
    )
  }
  item {
    ShareButton(
      onClick = { onShareClick() },
    )
  }
}

@Composable
private fun BookmarkButton(onClick: () -> Unit) = AssistChip(
  onClick = { onClick() },
  leadingIcon = {
    Icon(
      imageVector = Icons.Default.BookmarkBorder,
      contentDescription = null,
    )
  },
  label = { Text(stringResource(Res.string.common_bookmark_button_label)) },
)

@Composable
private fun ShareButton(onClick: () -> Unit) = AssistChip(
  onClick = { onClick() },
  leadingIcon = {
    Icon(
      imageVector = Icons.Default.Share,
      contentDescription = null,
    )
  },
  label = { Text(stringResource(Res.string.common_share_button_label)) },
)

@Composable
private fun Description(
  modifier: Modifier = Modifier,
  text: String,
) = Column(
  modifier = modifier,
) {
  DescriptionHeader()

  if (text.isNotBlank()) {
    MarkdownView(text)
  } else {
    DescriptionPlaceholder()
  }
}

@Composable
private fun Location(
  modifier: Modifier = Modifier,
  text: String,
) = Column(
  modifier = modifier,
) {
  LocationHeader()

  if (text.isNotBlank()) {
    MarkdownView(text)
  } else {
    DescriptionPlaceholder()
  }
}

@Composable
private fun Protection(
  modifier: Modifier = Modifier,
  text: String,
) = Column(
  modifier = modifier,
) {
  ProtectionHeader()

  if (text.isNotBlank()) {
    MarkdownView(text)
  } else {
    DescriptionPlaceholder()
  }
}

@Composable
private fun DescriptionHeader() = Text(
  text = stringResource(Res.string.climb_screen_description_header),
  style = MaterialTheme.typography.titleLarge,
)

@Composable
private fun LocationHeader() = Text(
  text = stringResource(Res.string.climb_screen_location_header),
  style = MaterialTheme.typography.titleLarge,
)

@Composable
private fun ProtectionHeader() = Text(
  text = stringResource(Res.string.climb_screen_protection_header),
  style = MaterialTheme.typography.titleLarge,
)

@Composable
private fun DescriptionPlaceholder() {
  val descriptionString = buildAnnotatedString {
    append(stringResource(Res.string.climb_screen_description_placeholder))

    append(" ")

    val openBetaUrl = stringResource(Res.string.common_urls_open_beta)
    val openBetaUrlNoScheme = stringResource(Res.string.common_urls_open_beta_no_scheme)
    underline {
      url(openBetaUrl) {
        append(openBetaUrlNoScheme)
      }
      append("!")
    }
  }
  Text(
    text = descriptionString,
    style = MaterialTheme.typography.bodyLarge,
  )
}
