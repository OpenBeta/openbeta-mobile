package io.openbeta.features.common

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.buildAnnotatedString
import io.openbeta.ui.common.compose.color
import io.openbeta.ui.common.compose.url
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_privacy_policy_label
import openbeta.features.generated.resources.common_terms_of_use_label
import openbeta.features.generated.resources.common_urls_privacy_policy
import openbeta.features.generated.resources.common_urls_terms_of_use
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TosAndPrivacyPolicyText(modifier: Modifier = Modifier) {
  val termsOfServiceAndPrivacyPolicyText = buildAnnotatedString {
    color(MaterialTheme.colorScheme.primary) {
      url(stringResource(Res.string.common_urls_terms_of_use)) {
        append(stringResource(Res.string.common_terms_of_use_label))
      }

      append("  •  ")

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
