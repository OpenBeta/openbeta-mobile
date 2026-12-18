package io.openbeta.features.area

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.github.michaelbull.result.fold
import com.github.michaelbull.result.get
import com.github.michaelbull.result.getOr
import com.github.michaelbull.result.onErr
import io.openbeta.data.area.Area
import io.openbeta.data.area.AreaDownloadService
import io.openbeta.data.area.AreaImagePagingSourceFactory
import io.openbeta.data.area.AreaRepository
import io.openbeta.data.bookmark.BookmarkRepository
import io.openbeta.data.climbfilter.ClimbFilterRepository
import io.openbeta.data.climbfilter.filter
import io.openbeta.data.featureflag.FeatureFlagRepository
import io.openbeta.data.media.Image
import io.openbeta.data.media.ImageUploadService
import io.openbeta.data.media.MediaEntityType
import io.openbeta.data.user.UserRepository
import io.openbeta.featureflags.FeatureFlag
import io.openbeta.features.area.AreaUiAction.AddImageClick
import io.openbeta.features.area.AreaUiAction.AreaClick
import io.openbeta.features.area.AreaUiAction.BackClick
import io.openbeta.features.area.AreaUiAction.BookmarkClick
import io.openbeta.features.area.AreaUiAction.ClimbClick
import io.openbeta.features.area.AreaUiAction.DownloadClick
import io.openbeta.features.area.AreaUiAction.DownloadDialogConfirmClick
import io.openbeta.features.area.AreaUiAction.DownloadDialogDismissClick
import io.openbeta.features.area.AreaUiAction.DownloadImagesCheckedChange
import io.openbeta.features.area.AreaUiAction.EditDescriptionClick
import io.openbeta.features.area.AreaUiAction.EditLocationClick
import io.openbeta.features.area.AreaUiAction.FilterClimbsClick
import io.openbeta.features.area.AreaUiAction.HomeClick
import io.openbeta.features.area.AreaUiAction.ImageClick
import io.openbeta.features.area.AreaUiAction.ImageTagClick
import io.openbeta.features.area.AreaUiAction.LocationClick
import io.openbeta.features.area.AreaUiAction.OrganizationClick
import io.openbeta.features.area.AreaUiAction.PathSectionClick
import io.openbeta.features.area.AreaUiAction.RetryClick
import io.openbeta.features.area.AreaUiAction.ShareClick
import io.openbeta.features.area.AreaUiAction.ShowAllImagesClick
import io.openbeta.features.area.AreaUiAction.ViewOnMapClick
import io.openbeta.features.area.edit.EditAreaContentType
import io.openbeta.features.map.MapController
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.area_screen_bookmark_error_message
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_urls_open_beta_area
import org.jetbrains.compose.resources.getString

private const val IMAGE_PAGE_SIZE = 5
private const val IMAGE_INITIAL_LOAD_SIZE = IMAGE_PAGE_SIZE * 2

@Suppress("detekt:LongParameterList")
internal class AreaUiModel(
  private val navKey: AreaNavKey,
  private val navigator: AreaNavigator,
  private val areaRepository: AreaRepository,
  private val areaDownloadService: AreaDownloadService,
  private val bookmarkRepository: BookmarkRepository,
  private val climbFilterRepository: ClimbFilterRepository,
  private val userRepository: UserRepository,
  private val mapLauncher: MapLauncher,
  private val shareLauncher: ShareLauncher,
  private val snackbarManager: SnackbarManager,
  private val mapController: MapController,
  private val imageUploadService: ImageUploadService,
  private val filePickerController: FilePickerController,
  private val imagePagingSourceFactory: AreaImagePagingSourceFactory,
  private val featureFlagRepository: FeatureFlagRepository,
) : UiModel<AreaUiState> {

  @Suppress("detekt:CyclomaticComplexMethod")
  @Composable
  override fun produceState(): AreaUiState {
    val scope = retainCoroutineScope()
    val user by userRepository.currentlyLoggedInUser.collectAsStateWithLifecycle()
    val isUserLoggedIn = user != null
    val images = images(scope)
    val filter by climbFilterRepository.climbFilter.collectAsStateWithLifecycle()
    var retryCount by retain { mutableIntStateOf(0) }
    val areaResult by collectAsRetainedStateWithLifecycle(
      retryCount,
      initialValue = null,
    ) {
      areaRepository.getArea(navKey.id)
    }
    val isBookmarked by collectAsRetainedStateWithLifecycle(initialValue = false) {
      bookmarkRepository.isAreaBookmarked(navKey.id).map { result -> result.getOr(false) }
    }
    val ancestorIds = areaResult?.get()?.ancestorIds.orEmpty()
    val isDownloaded by collectAsRetainedStateWithLifecycle(
      ancestorIds,
      initialValue = false,
    ) {
      areaDownloadService.isAreaDownloaded(ancestorIds).map { result -> result.getOr(false) }
    }
    val downloadingAreaIds by areaDownloadService.downloadingAreaIds.collectAsStateWithLifecycle()
    val downloadInProgress = ancestorIds.any { id -> id in downloadingAreaIds }
    var showDownloadDialog by retain { mutableStateOf(false) }
    var downloadImagesChecked by retain { mutableStateOf(true) }

    val content = areaResult?.fold(
      success = { area ->
        AreaContent.Loaded(
          area = area,
          filteredClimbIds = area.climbs.filter(filter).map { climb -> climb.id }.toList(),
          isBookmarked = isBookmarked,
          canDownload = featureFlagRepository.isFlagEnabled(FeatureFlag.AreaDownload),
          isDownloaded = isDownloaded,
          downloadInProgress = downloadInProgress,
          showDownloadDialog = showDownloadDialog,
          downloadImagesChecked = downloadImagesChecked,
        )
      },
      failure = { error -> if (error is Error.Network) AreaContent.NetworkError else AreaContent.UnknownError },
    ) ?: AreaContent.Loading

    val area = (content as? AreaContent.Loaded)?.area
    return AreaUiState(
      name = area?.name ?: navKey.name,
      path = area?.path ?: navKey.path,
      content = content,
      images = images,
      canEdit = isUserLoggedIn,
      canAddImage = isUserLoggedIn,
      onAction = { action ->
        log.i { "Ui Action: $action" }
        when (action) {
          BackClick -> navigator.goBack()
          HomeClick -> navigator.goToHome()
          ViewOnMapClick -> area?.let { scope.launch { viewOnMap(it) } }
          is PathSectionClick -> if (area != null) {
            goToAncestor(
              area = area,
              pathSection = action.pathSection,
            )
          }

          LocationClick -> area?.let { scope.launch { openMap(it) } }
          is OrganizationClick -> goToOrganization(action.organization)
          FilterClimbsClick -> area?.let { navigator.goToClimbFilter(it.isBoulderingArea) }
          is ClimbClick -> if (area != null) {
            goToClimb(
              area = area,
              climbId = action.id,
            )
          }

          is AreaClick -> if (area != null) {
            goToChild(
              area = area,
              childId = action.id,
            )
          }

          ShowAllImagesClick -> navigator.goToGallery(navKey.id)
          is ImageClick -> navigator.goToImageViewer(
            areaId = navKey.id,
            index = action.index,
          )

          is ImageTagClick -> goToImageTag(action.tag)
          AddImageClick -> scope.launch { addImage() }
          EditDescriptionClick -> if (area != null) {
            goToEditAreaContent(
              content = area.description,
              type = EditAreaContentType.Description,
            )
          }

          EditLocationClick -> if (area != null) {
            goToEditAreaContent(
              content = area.areaLocation,
              type = EditAreaContentType.Location,
            )
          }

          ShareClick -> scope.launch { share() }
          BookmarkClick -> if (area != null) {
            scope.launch {
              toggleBookmark(
                area = area,
                isBookmarked = isBookmarked,
              )
            }
          }

          DownloadClick -> when {
            downloadInProgress -> Unit
            isDownloaded -> navigator.goToDownloads()
            else -> {
              downloadImagesChecked = true
              showDownloadDialog = true
            }
          }

          DownloadDialogDismissClick -> showDownloadDialog = false
          is DownloadImagesCheckedChange -> downloadImagesChecked = action.checked
          DownloadDialogConfirmClick -> if (area != null) {
            showDownloadDialog = false
            download(
              area = area,
              includeImages = downloadImagesChecked,
            )
          }

          RetryClick -> retryCount++
        }
      },
    )
  }

  @Composable
  private fun images(scope: CoroutineScope): LazyPagingItems<Image> = retain {
    val pagingConfig = PagingConfig(
      pageSize = IMAGE_PAGE_SIZE,
      initialLoadSize = IMAGE_INITIAL_LOAD_SIZE,
    )
    Pager(pagingConfig) {
      imagePagingSourceFactory.createPagingSource(areaId = navKey.id)
    }.flow.cachedIn(scope)
  }.collectAsLazyPagingItems()

  private suspend fun toggleBookmark(
    area: Area,
    isBookmarked: Boolean,
  ) {
    if (isBookmarked) {
      bookmarkRepository.removeAreaBookmark(navKey.id)
        .onErr { showErrorSnackbar() }
    } else {
      bookmarkRepository.bookmarkArea(area)
        .onErr { snackbarManager.showSnackbar(getString(Res.string.area_screen_bookmark_error_message)) }
    }
  }

  private suspend fun viewOnMap(area: Area) {
    mapController.centerOnLocation(area.location)
    navigator.goToHome()
  }

  private fun download(
    area: Area,
    includeImages: Boolean,
  ) {
    areaDownloadService.downloadArea(
      area = area,
      includeImages = includeImages,
    )
  }

  private fun goToAncestor(
    area: Area,
    pathSection: String,
  ) {
    val pathIndex = area.path.indexOf(pathSection)
    navigator.goToArea(
      id = area.ancestorIds[pathIndex],
      name = pathSection,
      path = area.path.subList(
        fromIndex = 0,
        toIndex = pathIndex + 1,
      ),
    )
  }

  private fun goToChild(
    area: Area,
    childId: String,
  ) {
    val child = area.children.first { it.id == childId }
    navigator.goToArea(
      id = childId,
      name = child.name,
      path = area.path + child.name,
    )
  }

  private fun goToClimb(
    area: Area,
    climbId: String,
  ) {
    val climb = area.climbs.first { it.id == climbId }
    navigator.goToClimb(
      id = climbId,
      name = climb.name,
      path = area.path,
    )
  }

  private fun goToOrganization(organization: Area.Organization) {
    navigator.goToOrganization(
      name = organization.name,
      websiteUrl = organization.website,
      description = organization.description,
      facebookUrl = organization.facebookUrl,
      instagramUrl = organization.instagramUrl,
    )
  }

  private fun goToImageTag(tag: Image.Tag) {
    if (tag.type == Image.Tag.Type.Area) {
      navigator.goToArea(
        id = tag.targetId,
        name = tag.name,
        // Tags do not have path data right now
        path = emptyList(),
      )
    } else {
      navigator.goToClimb(
        id = tag.targetId,
        name = tag.name,
        // Tags do not have path data right now
        path = emptyList(),
      )
    }
  }

  private fun goToEditAreaContent(
    content: String,
    type: EditAreaContentType,
  ) {
    navigator.goToEditAreaContent(
      areaId = navKey.id,
      content = content,
      type = type,
    )
  }

  private suspend fun openMap(area: Area) {
    mapLauncher.openMap(
      location = area.location,
      name = area.name,
    ).onErr { showErrorSnackbar() }
  }

  private suspend fun share() {
    val url = getString(
      resource = Res.string.common_urls_open_beta_area,
      formatArgs = arrayOf(navKey.id),
    )
    shareLauncher.launchShareMenu(url)
      .onErr { showErrorSnackbar() }
  }

  private suspend fun addImage() {
    filePickerController.pickImage()?.let { source ->
      imageUploadService.uploadImage(
        source = source,
        entityId = navKey.id,
        entityType = MediaEntityType.Area,
      )
    }
  }

  private suspend fun showErrorSnackbar() {
    snackbarManager.showSnackbar(getString(Res.string.common_generic_error_message))
  }
}
