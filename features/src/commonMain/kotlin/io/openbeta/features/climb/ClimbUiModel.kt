package io.openbeta.features.climb

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.github.michaelbull.result.fold
import com.github.michaelbull.result.getOr
import com.github.michaelbull.result.onErr
import io.openbeta.data.bookmark.BookmarkRepository
import io.openbeta.data.climb.Climb
import io.openbeta.data.climb.ClimbImagePagingSourceFactory
import io.openbeta.data.climb.ClimbRepository
import io.openbeta.data.featureflag.FeatureFlagRepository
import io.openbeta.data.media.Image
import io.openbeta.data.media.ImageUploadService
import io.openbeta.data.media.MediaEntityType
import io.openbeta.data.settings.SettingsRepository
import io.openbeta.data.user.UserRepository
import io.openbeta.featureflags.FeatureFlag
import io.openbeta.features.climb.ClimbUiAction.AddImageClick
import io.openbeta.features.climb.ClimbUiAction.BackClick
import io.openbeta.features.climb.ClimbUiAction.BookmarkClick
import io.openbeta.features.climb.ClimbUiAction.EditDescriptionClick
import io.openbeta.features.climb.ClimbUiAction.EditLocationClick
import io.openbeta.features.climb.ClimbUiAction.EditProtectionClick
import io.openbeta.features.climb.ClimbUiAction.ImageClick
import io.openbeta.features.climb.ClimbUiAction.LocationClick
import io.openbeta.features.climb.ClimbUiAction.PathSectionClick
import io.openbeta.features.climb.ClimbUiAction.RetryClick
import io.openbeta.features.climb.ClimbUiAction.ShareClick
import io.openbeta.features.climb.ClimbUiAction.ShowAllImagesClick
import io.openbeta.features.climb.ClimbUiAction.TickClick
import io.openbeta.features.climb.ClimbUiAction.ViewTicksClick
import io.openbeta.features.climb.edit.EditClimbContentType
import io.openbeta.file.FilePickerController
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.map.MapLauncher
import io.openbeta.ui.common.share.ShareLauncher
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.collectAsRetainedStateWithLifecycle
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.climb_screen_bookmark_error_message
import openbeta.features.generated.resources.common_generic_error_message

private const val IMAGE_PAGE_SIZE = 5
private const val IMAGE_INITIAL_LOAD_SIZE = IMAGE_PAGE_SIZE * 2
private const val CLIMB_URL = "https://openbeta.io/climbs"

@Suppress("detekt:LongParameterList")
internal class ClimbUiModel(
  private val navKey: ClimbNavKey,
  private val navigator: ClimbNavigator,
  private val climbRepository: ClimbRepository,
  private val bookmarkRepository: BookmarkRepository,
  private val userRepository: UserRepository,
  private val mapLauncher: MapLauncher,
  private val shareLauncher: ShareLauncher,
  private val snackbarManager: SnackbarManager,
  private val imageUploadService: ImageUploadService,
  private val filePickerController: FilePickerController,
  private val imagePagingSourceFactory: ClimbImagePagingSourceFactory,
  private val featureFlagRepository: FeatureFlagRepository,
  private val settingsRepository: SettingsRepository,
) : UiModel<ClimbUiState> {

  @Suppress("detekt:CyclomaticComplexMethod")
  @Composable
  override fun produceState(): ClimbUiState {
    val scope = retainCoroutineScope()
    val user by userRepository.currentlyLoggedInUser.collectAsStateWithLifecycle()
    val isUserLoggedIn = user != null
    val lengthUnit by settingsRepository.lengthUnit.collectAsStateWithLifecycle()
    val images = images(scope)
    var retryCount by retain { mutableIntStateOf(0) }
    val climbResult by collectAsRetainedStateWithLifecycle(
      retryCount,
      initialValue = null,
    ) {
      climbRepository.getClimb(navKey.id)
    }
    val isBookmarked by collectAsRetainedStateWithLifecycle(initialValue = false) {
      bookmarkRepository.isClimbBookmarked(navKey.id).map { result -> result.getOr(false) }
    }

    val content = climbResult?.fold(
      success = { climb ->
        ClimbContent.Loaded(
          climb = climb,
          isBookmarked = isBookmarked,
        )
      },
      failure = { error -> if (error is Error.Network) ClimbContent.NetworkError else ClimbContent.UnknownError },
    ) ?: ClimbContent.Loading

    val climb = (content as? ClimbContent.Loaded)?.climb
    return ClimbUiState(
      name = climb?.name ?: navKey.name,
      path = climb?.pathTokens ?: navKey.path,
      content = content,
      images = images,
      lengthUnit = lengthUnit,
      isUserLoggedIn = isUserLoggedIn,
      canEdit = isUserLoggedIn,
      canAddImage = isUserLoggedIn,
      onAction = { action ->
        log.i { "Ui Action: $action" }
        when (action) {
          BackClick -> navigator.goBack()
          is PathSectionClick -> if (climb != null) {
            goToArea(
              climb = climb,
              pathSection = action.pathSection,
            )
          }

          LocationClick -> climb?.let { scope.launch { openMap(it) } }
          EditDescriptionClick -> if (climb != null) goToEditDescription(climb)

          EditLocationClick -> if (climb != null) {
            goToEditClimbContent(
              climb = climb,
              type = EditClimbContentType.Location,
            )
          }

          EditProtectionClick -> if (climb != null) {
            goToEditClimbContent(
              climb = climb,
              type = EditClimbContentType.Protection,
            )
          }

          ShowAllImagesClick -> navigator.goToGallery(navKey.id)
          is ImageClick -> navigator.goToImageViewer(
            climbId = navKey.id,
            index = action.index,
          )

          TickClick -> if (climb != null) {
            navigator.goToTick(
              climbId = climb.id,
              climbName = climb.name,
              climbGrade = climb.grade,
              isBoulder = climb.isBoulder,
            )
          }

          ViewTicksClick -> navigator.goToTickList(navKey.id)
          ShareClick -> scope.launch { share() }
          AddImageClick -> scope.launch { addImage() }
          BookmarkClick -> if (climb != null) {
            scope.launch {
              toggleBookmark(
                climb = climb,
                isBookmarked = isBookmarked,
              )
            }
          }

          RetryClick -> retryCount++
        }
      },
    )
  }

  @Composable
  private fun images(scope: CoroutineScope): Flow<PagingData<Image>> = retain {
    val pagingConfig = PagingConfig(
      pageSize = IMAGE_PAGE_SIZE,
      initialLoadSize = IMAGE_INITIAL_LOAD_SIZE,
    )
    Pager(pagingConfig) {
      imagePagingSourceFactory.createPagingSource(climbId = navKey.id)
    }.flow.cachedIn(scope)
  }

  private suspend fun toggleBookmark(
    climb: Climb,
    isBookmarked: Boolean,
  ) {
    if (isBookmarked) {
      bookmarkRepository.removeClimbBookmark(navKey.id)
        .onErr { showErrorSnackbar() }
    } else {
      bookmarkRepository.bookmarkClimb(climb)
        .onErr { snackbarManager.showSnackbar(Res.string.climb_screen_bookmark_error_message) }
    }
  }

  private fun goToArea(
    climb: Climb,
    pathSection: String,
  ) {
    val pathIndex = climb.pathTokens.indexOf(pathSection)
    navigator.goToArea(
      id = climb.ancestorIds[pathIndex],
      name = pathSection,
      path = climb.pathTokens.subList(
        fromIndex = 0,
        toIndex = pathIndex + 1,
      ),
    )
  }

  private fun goToEditDescription(climb: Climb) {
    if (featureFlagRepository.isFlagEnabled(FeatureFlag.PitchEditing)) {
      navigator.goToEditClimbDescription(
        climbId = climb.id,
        description = climb.description.general,
      )
    } else {
      goToEditClimbContent(
        climb = climb,
        type = EditClimbContentType.Description,
      )
    }
  }

  private fun goToEditClimbContent(
    climb: Climb,
    type: EditClimbContentType,
  ) {
    val content = when (type) {
      EditClimbContentType.Description -> climb.description.general
      EditClimbContentType.Location -> climb.description.location
      EditClimbContentType.Protection -> climb.description.protection
    }
    navigator.goToEditClimbContent(
      climbId = navKey.id,
      content = content,
      type = type,
    )
  }

  private suspend fun openMap(climb: Climb) {
    val location = climb.location ?: return
    mapLauncher.openMap(
      location = location,
      name = climb.name,
    ).onErr { showErrorSnackbar() }
  }

  private suspend fun share() {
    shareLauncher.launchShareMenu("$CLIMB_URL/${navKey.id}")
      .onErr { showErrorSnackbar() }
  }

  private suspend fun addImage() {
    filePickerController.pickImage()?.let { source ->
      imageUploadService.uploadImage(
        source = source,
        entityId = navKey.id,
        entityType = MediaEntityType.Climb,
      )
    }
  }

  private suspend fun showErrorSnackbar() {
    snackbarManager.showSnackbar(Res.string.common_generic_error_message)
  }
}
