package io.openbeta.navigation

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.contains
import androidx.navigation3.runtime.metadata
import androidx.navigation3.scene.OverlayScene
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope

/**
 * Displays entries marked with [bottomSheet] metadata in a modal bottom sheet on top of the previous entries.
 */
class BottomSheetSceneStrategy<T : Any> : SceneStrategy<T> {

  override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
    val entry = entries.lastOrNull()?.takeIf { BottomSheetKey in it.metadata } ?: return null

    val previousEntries = entries.dropLast(1)
    return BottomSheetScene(
      key = entry.contentKey,
      entry = entry,
      previousEntries = previousEntries,
      overlaidEntries = previousEntries,
      onBack = onBack,
    )
  }

  /**
   * Metadata for marking entries to be displayed in a bottom sheet.
   */
  companion object {

    /**
     * @return metadata marking an entry to be displayed in a bottom sheet.
     */
    fun bottomSheet(): Map<String, Any> = metadata { put(key = BottomSheetKey, value = true) }
  }

  private object BottomSheetKey : NavMetadataKey<Boolean>
}

private class BottomSheetScene<T : Any>(
  override val key: Any,
  private val entry: NavEntry<T>,
  override val previousEntries: List<NavEntry<T>>,
  override val overlaidEntries: List<NavEntry<T>>,
  private val onBack: () -> Unit,
) : OverlayScene<T> {

  override val entries: List<NavEntry<T>> = listOf(entry)

  @OptIn(ExperimentalMaterial3Api::class)
  override val content: @Composable () -> Unit = {
    ModalBottomSheet(
      onDismissRequest = onBack,
      dragHandle = null,
    ) {
      entry.Content()
    }
  }
}
