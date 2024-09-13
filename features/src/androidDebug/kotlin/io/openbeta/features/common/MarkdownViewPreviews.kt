package io.openbeta.features.common

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.openbeta.ui.common.theme.OpenBetaTheme

@PreviewLightDark
@Composable
private fun MarkdownViewPreview() = OpenBetaTheme {
  Surface {
    MarkdownView(
      text =
        """
        # Headline Large
        ## Headline Medium
        ### Headline Small
        
        Here is an example of some body text
        
        - List Item 1
        + List Item 2
        * List Item 3
        
        __Here__ is some **bold** text
        
        _Here_ is some *italics* text
        
        ___Here___ is some ***bold italic*** text
        
        
        [Learn more about Compose](https://developer.android.com/jetpack/compose)
        """.trimIndent(),
    )
  }
}
