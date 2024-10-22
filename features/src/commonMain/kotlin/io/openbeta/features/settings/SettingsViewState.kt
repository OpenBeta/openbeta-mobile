package io.openbeta.features.settings

import androidx.compose.runtime.Immutable
import io.openbeta.data.settings.Theme

@Immutable
internal data class SettingsViewState(
  val theme: Theme = Theme.Light,
  val dynamicColorSchemeEnabled: Boolean = false,
)
