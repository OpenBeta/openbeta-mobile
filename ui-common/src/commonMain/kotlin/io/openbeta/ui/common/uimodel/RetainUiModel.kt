package io.openbeta.ui.common.uimodel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.retain.retain
import org.koin.compose.currentKoinScope
import org.koin.core.parameter.ParametersDefinition

/**
 * Retains a [UiModel] resolved from Koin with the given [parameters].
 *
 * @return the retained [UiModel].
 */
@Composable
inline fun <reified T : UiModel<*>> retainUiModel(noinline parameters: ParametersDefinition? = null): T {
  val scope = currentKoinScope()
  return retain { scope.get<T>(parameters = parameters) }
}
