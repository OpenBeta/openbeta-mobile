package io.openbeta.features.downloads

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import com.github.michaelbull.result.fold
import com.github.michaelbull.result.onErr
import io.openbeta.data.area.AreaDownloadService
import io.openbeta.data.area.DownloadedArea
import io.openbeta.features.downloads.DownloadsUiAction.AreaClick
import io.openbeta.features.downloads.DownloadsUiAction.BackClick
import io.openbeta.features.downloads.DownloadsUiAction.DeleteClick
import io.openbeta.features.downloads.DownloadsUiAction.DeleteDialogConfirmClick
import io.openbeta.features.downloads.DownloadsUiAction.DeleteDialogDismissClick
import io.openbeta.features.downloads.DownloadsUiAction.RetryClick
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.collectAsRetainedStateWithLifecycle
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.log.log
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import org.jetbrains.compose.resources.getString

internal class DownloadsUiModel(
  private val navigator: DownloadsNavigator,
  private val areaDownloadService: AreaDownloadService,
  private val snackbarManager: SnackbarManager,
) : UiModel<DownloadsUiState> {

  @Composable
  override fun produceState(): DownloadsUiState {
    val scope = retainCoroutineScope()
    var retryCount by retain { mutableIntStateOf(0) }
    var areaPendingDelete by retain { mutableStateOf<DownloadedArea?>(null) }
    val downloadedAreasResult by collectAsRetainedStateWithLifecycle(
      retryCount,
      initialValue = null,
    ) {
      areaDownloadService.downloadedAreas
    }

    val content = downloadedAreasResult?.fold(
      success = { areas ->
        DownloadsContent.Loaded(
          areas = areas,
          areaPendingDelete = areaPendingDelete,
        )
      },
      failure = { DownloadsContent.Error },
    ) ?: DownloadsContent.Loading

    return DownloadsUiState(
      content = content,
      onAction = { action ->
        log.i { "Ui Action: $action" }
        when (action) {
          BackClick -> navigator.goBack()
          is AreaClick -> navigator.goToArea(
            id = action.area.id,
            name = action.area.name,
            path = action.area.path,
          )

          is DeleteClick -> areaPendingDelete = action.area
          DeleteDialogDismissClick -> areaPendingDelete = null
          DeleteDialogConfirmClick -> {
            val area = areaPendingDelete
            areaPendingDelete = null
            if (area != null) {
              scope.launch { removeDownloadedArea(area) }
            }
          }

          RetryClick -> retryCount++
        }
      },
    )
  }

  private suspend fun removeDownloadedArea(area: DownloadedArea) {
    areaDownloadService.removeDownloadedArea(area.id)
      .onErr { snackbarManager.showSnackbar(getString(Res.string.common_generic_error_message)) }
  }
}
