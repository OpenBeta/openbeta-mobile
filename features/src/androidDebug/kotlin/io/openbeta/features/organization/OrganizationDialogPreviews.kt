package io.openbeta.features.organization

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.openbeta.ui.common.theme.OpenBetaTheme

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
