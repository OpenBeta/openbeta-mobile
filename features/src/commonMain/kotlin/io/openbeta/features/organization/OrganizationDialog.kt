package io.openbeta.features.organization

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.openbeta.navigation.Dialog
import io.openbeta.ui.common.compose.underline
import io.openbeta.ui.common.compose.url
import io.openbeta.ui.common.theme.OpenBetaTheme
import kotlinx.serialization.Serializable
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.organization_dialog_facebook_button_title
import openbeta.features.generated.resources.organization_dialog_instagram_button_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Serializable
data class OrganizationDialog(
  private val name: String,
  private val websiteUrl: String?,
  private val description: String?,
  private val facebookUrl: String?,
  private val instagramUrl: String?,
) : Dialog {

  @Composable
  override fun Content() {
    val screenModel = koinViewModel<OrganizationViewModel> {
      parametersOf(
        OrganizationScreenArgs(
          name = name,
          websiteUrl = websiteUrl,
          description = description,
          facebookUrl = facebookUrl,
          instagramUrl = instagramUrl,
        ),
      )
    }
    val viewState by screenModel.viewState.collectAsStateWithLifecycle()

    OrganizationDialogContent(
      viewState = viewState,
      onDismissRequest = screenModel::onDismissRequest,
      onFacebookClick = screenModel::onFacebookClick,
      onInstagramClick = screenModel::onInstagramClick,
    )
  }
}

@Composable
internal fun OrganizationDialogContent(
  viewState: OrganizationViewState,
  onDismissRequest: () -> Unit,
  onFacebookClick: () -> Unit,
  onInstagramClick: () -> Unit,
  modifier: Modifier = Modifier,
) = Dialog(
  onDismissRequest = { onDismissRequest() },
) {
  ElevatedCard(
    modifier = modifier
      .wrapContentHeight()
      .fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(top = 16.dp),
    ) {
      Text(
        modifier = Modifier
          .padding(horizontal = 16.dp),
        text = viewState.name,
        style = MaterialTheme.typography.titleMedium,
      )

      if (!viewState.websiteUrl.isNullOrBlank()) {
        WebsiteText(
          modifier = Modifier
            .padding(horizontal = 16.dp),
          text = viewState.websiteUrl,
        )
      }

      if (!viewState.description.isNullOrBlank()) {
        Text(
          modifier = Modifier
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp)
            .heightIn(max = 200.dp)
            .verticalScroll(rememberScrollState()),
          text = viewState.description,
          style = MaterialTheme.typography.bodyMedium,
        )
      }

      if (!viewState.facebookUrl.isNullOrBlank() || !viewState.instagramUrl.isNullOrBlank()) {
        HorizontalDivider(modifier = Modifier.fillMaxWidth())
      }

      Row(
        verticalAlignment = Alignment.Bottom,
      ) {
        if (!viewState.facebookUrl.isNullOrBlank()) {
          TextButton(
            content = { Text(stringResource(Res.string.organization_dialog_facebook_button_title)) },
            onClick = onFacebookClick,
          )
        }

        if (!viewState.instagramUrl.isNullOrBlank()) {
          TextButton(
            content = { Text(stringResource(Res.string.organization_dialog_instagram_button_title)) },
            onClick = onInstagramClick,
          )
        }
      }
    }
  }
}

@Composable
private fun WebsiteText(
  text: String,
  modifier: Modifier = Modifier,
) {
  val locationString = buildAnnotatedString {
    underline {
      url(text) {
        append(text)
      }
    }
  }
  Text(
    modifier = modifier,
    text = locationString,
    style = MaterialTheme.typography.bodyMedium,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
  )
}

@PreviewLightDark
@Composable
private fun OrganizationDialogPreview() = OpenBetaTheme {
  Surface(
    modifier = Modifier.fillMaxWidth(),
  ) {
    OrganizationDialogContent(
      modifier = Modifier.padding(16.dp),
      viewState = OrganizationViewState(
        name = "Central Arizona Bolt Replacement Program",
        websiteUrl = "https://cabrp.org",
        description = """
            The Central Arizona Bolt Replacement Program (CABRP) is an accredited 501(c)(3) organization. It was created
            to preserve the safety and integrity of fixed protection throughout central Arizona. Since its creation, 
            the CABRP has replaced hundreds of worn and aged lead bolts and anchors. The fixed anchors used to create 
            most of the sport climbs in the US are made of non-stainless steel. As such, they are subject to corrosion 
            that weakens the anchors holding power. The non-stainless steel bolts throughout central Arizona have been 
            exposed to environmental factors since the first day they were placed. All told, there are approximately 
            2,755 total routes throughout central Arizona. Working with the American Safe Climbing Association (ASCA), 
            CABRP is placing stainless steel glue-in bolts and stainless steel expansion anchors specifically designed 
            for the rigors of our sport. CABRP requests that all climbers establishing new routes use modern, stainless 
            steel equipment. CABRP recognizes that this makes establishing a new route more expensive, but it is also 
            the responsible way to protect future climbers and the precious resource that is our rock walls. 
        """.trimIndent(),
        facebookUrl = "https://facebook.com/cabrp",
        instagramUrl = "https://instagram.com/cabrp",
      ),
      onDismissRequest = { },
      onFacebookClick = { },
      onInstagramClick = { },
    )
  }
}

@PreviewLightDark
@Composable
private fun OrganizationDialogMinimalPreview() = OpenBetaTheme {
  Surface(
    modifier = Modifier.fillMaxWidth(),
  ) {
    OrganizationDialogContent(
      modifier = Modifier.padding(16.dp),
      viewState = OrganizationViewState(
        name = "Central Arizona Bolt Replacement Program",
        websiteUrl = "https://cabrp.org",
        description = null,
        facebookUrl = null,
        instagramUrl = null,
      ),
      onDismissRequest = { },
      onFacebookClick = { },
      onInstagramClick = { },
    )
  }
}
