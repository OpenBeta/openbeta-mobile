package io.openbeta.features.common

import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_editor_edit_tab_label
import openbeta.features.generated.resources.common_editor_preview_tab_label
import org.jetbrains.compose.resources.StringResource

internal enum class EditorTab(val label: StringResource) {
  Edit(Res.string.common_editor_edit_tab_label),
  Preview(Res.string.common_editor_preview_tab_label),
}
