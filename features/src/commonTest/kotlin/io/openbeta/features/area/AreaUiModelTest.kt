package io.openbeta.features.area

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import io.openbeta.data.area.Area
import io.openbeta.data.area.AreaDownloadService
import io.openbeta.data.area.AreaRepository
import io.openbeta.data.area.DownloadedArea
import io.openbeta.data.area.MAX_DOWNLOAD_CLIMB_COUNT
import io.openbeta.data.climb.Type
import io.openbeta.data.climbfilter.ClimbFilter
import io.openbeta.data.map.CragMapArea
import io.openbeta.data.media.Image
import io.openbeta.data.media.MediaEntityType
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
import io.openbeta.features.area.edit.EditAreaContentNavKey
import io.openbeta.features.area.edit.EditAreaContentType
import io.openbeta.features.climb.ClimbNavKey
import io.openbeta.features.imageviewer.ImageViewerNavKey
import io.openbeta.features.map.CragMapSelection
import io.openbeta.features.map.MapController
import io.openbeta.features.map.MapEvent
import io.openbeta.features.organization.OrganizationNavKey
import io.openbeta.features.testfixtures.FakeAreaDownloadService
import io.openbeta.features.testfixtures.FakeAreaDownloadService.DownloadRequest
import io.openbeta.features.testfixtures.FakeAreaImagePagingSourceFactory
import io.openbeta.features.testfixtures.FakeAreaRepository
import io.openbeta.features.testfixtures.FakeBookmarkRepository
import io.openbeta.features.testfixtures.FakeClimbFilterRepository
import io.openbeta.features.testfixtures.FakeFilePickerController
import io.openbeta.features.testfixtures.FakeImageUploadService
import io.openbeta.features.testfixtures.FakeImageUploadService.Upload
import io.openbeta.features.testfixtures.FakeMapLauncher
import io.openbeta.features.testfixtures.FakeShareLauncher
import io.openbeta.features.testfixtures.FakeUserRepository
import io.openbeta.features.testfixtures.area
import io.openbeta.features.testfixtures.awaitState
import io.openbeta.features.testfixtures.climbCount
import io.openbeta.features.testfixtures.imageTag
import io.openbeta.features.testfixtures.uiStates
import io.openbeta.features.testfixtures.user
import io.openbeta.notification.snackbar.SnackbarEvent
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.io.Buffer
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.area_screen_bookmark_error_message
import openbeta.features.generated.resources.common_generic_error_message
import org.jetbrains.compose.resources.StringResource
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AreaUiModelTest {

  private val childArea = Area.Child(
    id = "child",
    name = "Child",
    totalClimbs = 1,
    numberOfChildren = 0,
    leftRightIndex = null,
  )
  private val areaClimb = Area.Climb(
    id = "climb",
    grade = "5.9",
    safety = null,
    name = "Climb",
    types = listOf(Type.SPORT),
    numberOfPitches = 1,
    leftRightIndex = null,
  )
  private val organization = Area.Organization(
    id = "organization",
    name = "Organization",
    website = "https://organization.com",
    description = "Description",
    facebookUrl = "https://facebook.com/organization",
    instagramUrl = "https://instagram.com/organization",
  )
  private val area = area(
    children = listOf(childArea),
    climbs = listOf(areaClimb),
    organizations = listOf(organization),
  )

  private val testDispatcher = UnconfinedTestDispatcher()
  private val areaRepository = FakeAreaRepository(listOf(area))
  private val areaDownloadService = FakeAreaDownloadService()
  private val bookmarkRepository = FakeBookmarkRepository()
  private val climbFilterRepository = FakeClimbFilterRepository()
  private val userRepository = FakeUserRepository()
  private val mapLauncher = FakeMapLauncher()
  private val shareLauncher = FakeShareLauncher()
  private val snackbarManager = SnackbarManager()
  private val mapController = MapController()
  private val imageUploadService = FakeImageUploadService()
  private val filePickerController = FakeFilePickerController()
  private val imagePagingSourceFactory = FakeAreaImagePagingSourceFactory()
  private var goBackCount = 0
  private var goToHomeCount = 0
  private var goToDownloadsCount = 0
  private val areaNavKeys = mutableListOf<AreaNavKey>()
  private val climbNavKeys = mutableListOf<ClimbNavKey>()
  private val organizationNavKeys = mutableListOf<OrganizationNavKey>()
  private val climbFilterIsBoulderingArea = mutableListOf<Boolean>()
  private val galleryIds = mutableListOf<String>()
  private val imageViewerNavKeys = mutableListOf<ImageViewerNavKey>()
  private val editNavKeys = mutableListOf<EditAreaContentNavKey>()
  private val uiModel = uiModel(areaRepository)

  @BeforeTest
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @AfterTest
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun nameAndPathFromNavKeyAreShownUntilAreaIsLoaded() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      val loadingState = awaitItem()
      assertEquals("Name", loadingState.name)
      assertEquals(listOf("Path"), loadingState.path)
      assertEquals(AreaContent.Loading, loadingState.content)

      val loadedState = awaitState { it.content is AreaContent.Loaded }
      assertEquals(area.name, loadedState.name)
      assertEquals(area.path, loadedState.path)
      assertEquals(
        AreaContent.Loaded(
          area = area,
          isBookmarked = false,
        ),
        loadedState.content,
      )
    }
  }

  @Test
  fun networkErrorShowsNetworkError() = runTest(testDispatcher) {
    areaRepository.readError = Error.Network

    uiModel.uiStates().test {
      assertEquals(AreaContent.Loading, awaitItem().content)
      awaitState { it.content == AreaContent.NetworkError }
    }
  }

  @Test
  fun otherErrorShowsUnknownError() = runTest(testDispatcher) {
    areaRepository.readError = Error.HttpError.ServerError

    uiModel.uiStates().test {
      awaitState { it.content == AreaContent.UnknownError }
    }
  }

  @Test
  fun retryClickReloadsArea() = runTest(testDispatcher) {
    areaRepository.readError = Error.Network

    uiModel.uiStates().test {
      val errorState = awaitState { it.content == AreaContent.NetworkError }

      areaRepository.readError = null
      errorState.onAction(RetryClick)

      awaitState { it.content is AreaContent.Loaded }
    }
  }

  @Test
  fun climbsAreFilteredByClimbFilter() = testLoaded { uiState ->
    assertEquals(listOf("climb"), uiState.loadedContent.filteredClimbIds)

    climbFilterRepository.climbFilter.value = ClimbFilter(type = ClimbFilter.Type.TRAD)

    awaitState { it.loadedContent.filteredClimbIds.isEmpty() }
  }

  @Test
  fun editingRequiresSignIn() = testLoaded { uiState ->
    assertFalse(uiState.canEdit)
    assertFalse(uiState.canAddImage)

    userRepository.currentlyLoggedInUser.value = user()

    val signedInState = awaitState { it.canEdit }
    assertTrue(signedInState.canAddImage)
  }

  @Test
  fun areaImagesAreShown() = testLoaded { uiState ->
    uiState.images.first()

    assertEquals(listOf("area"), imagePagingSourceFactory.requestedAreaIds)
  }

  @Test
  fun backClickGoesBack() = testLoaded { uiState ->
    uiState.onAction(BackClick)

    assertEquals(1, goBackCount)
  }

  @Test
  fun pathSectionClickGoesToAncestor() = testLoaded { uiState ->
    uiState.onAction(PathSectionClick("Colorado"))

    assertEquals(
      listOf(
        AreaNavKey(
          id = "colorado",
          name = "Colorado",
          path = listOf("USA", "Colorado"),
        ),
      ),
      areaNavKeys,
    )
  }

  @Test
  fun locationClickOpensMap() = testLoaded { uiState ->
    uiState.onAction(LocationClick)

    assertEquals(listOf(area.location), mapLauncher.openedLocations)
  }

  @Test
  fun openMapErrorShowsSnackbar() {
    mapLauncher.error = Error.AppNotFoundError

    assertSnackbarAfter(
      action = LocationClick,
      message = Res.string.common_generic_error_message,
    )
  }

  @Test
  fun shareClickSharesAreaUrl() = testLoaded { uiState ->
    uiState.onAction(ShareClick)

    assertEquals(listOf("https://openbeta.io/area/area"), shareLauncher.sharedContent)
  }

  @Test
  fun shareErrorShowsSnackbar() {
    shareLauncher.error = Error.AppNotFoundError

    assertSnackbarAfter(
      action = ShareClick,
      message = Res.string.common_generic_error_message,
    )
  }

  @Test
  fun bookmarkClickTogglesBookmark() = testLoaded { uiState ->
    uiState.onAction(BookmarkClick)
    val bookmarkedState = awaitState { it.loadedContent.isBookmarked }

    bookmarkedState.onAction(BookmarkClick)
    awaitState { !it.loadedContent.isBookmarked }
  }

  @Test
  fun bookmarkErrorShowsSnackbar() {
    bookmarkRepository.writeError = Error.DbError.WriteError

    assertSnackbarAfter(
      action = BookmarkClick,
      message = Res.string.area_screen_bookmark_error_message,
    )
  }

  @Test
  fun removeBookmarkErrorShowsSnackbar() = testLoaded { uiState ->
    uiState.onAction(BookmarkClick)
    val bookmarkedState = awaitState { it.loadedContent.isBookmarked }
    bookmarkRepository.writeError = Error.DbError.WriteError

    snackbarManager.snackbarEvents.test {
      bookmarkedState.onAction(BookmarkClick)

      assertEquals(SnackbarEvent(Res.string.common_generic_error_message), awaitItem())
    }
  }

  @Test
  fun showAllImagesClickGoesToGallery() = testLoaded { uiState ->
    uiState.onAction(ShowAllImagesClick)

    assertEquals(listOf("area"), galleryIds)
  }

  @Test
  fun imageClickGoesToImageViewer() = testLoaded { uiState ->
    uiState.onAction(ImageClick(1))

    assertEquals(
      listOf(
        ImageViewerNavKey(
          id = "area",
          source = "Area",
          index = 1,
        ),
      ),
      imageViewerNavKeys,
    )
  }

  @Test
  fun addImageClickUploadsPickedImage() = testLoaded { uiState ->
    val pickedImage = Buffer()
    filePickerController.image = pickedImage

    uiState.onAction(AddImageClick)

    assertEquals(
      listOf(
        Upload(
          source = pickedImage,
          entityId = "area",
          entityType = MediaEntityType.Area,
          description = null,
        ),
      ),
      imageUploadService.uploads,
    )
  }

  @Test
  fun cancelledImagePickerUploadsNothing() = testLoaded { uiState ->
    uiState.onAction(AddImageClick)

    assertEquals(emptyList(), imageUploadService.uploads)
  }

  @Test
  fun areaImageTagClickGoesToArea() = testLoaded { uiState ->
    uiState.onAction(ImageTagClick(imageTag(Image.Tag.Type.Area)))

    assertEquals(
      listOf(
        AreaNavKey(
          id = "target",
          name = "Target",
        ),
      ),
      areaNavKeys,
    )
  }

  @Test
  fun climbImageTagClickGoesToClimb() = testLoaded { uiState ->
    uiState.onAction(ImageTagClick(imageTag(Image.Tag.Type.Climb)))

    assertEquals(
      listOf(
        ClimbNavKey(
          id = "target",
          name = "Target",
        ),
      ),
      climbNavKeys,
    )
  }

  @Test
  fun homeClickGoesToHome() = testLoaded { uiState ->
    uiState.onAction(HomeClick)

    assertEquals(1, goToHomeCount)
  }

  @Test
  fun viewOnMapClickSelectsAreaAndGoesToHome() = testLoaded { uiState ->
    uiState.onAction(ViewOnMapClick)

    assertEquals(
      MapEvent.SelectArea(
        CragMapSelection(
          area = CragMapArea(
            id = area.id,
            name = area.name,
            path = area.path,
            description = area.description,
            climbs = listOf(
              CragMapArea.Climb(
                name = "Climb",
                grade = "5.9",
              ),
            ),
          ),
          location = area.location,
          polygon = emptyList(),
        ),
      ),
      mapController.mapEvents.first(),
    )
    assertEquals(1, goToHomeCount)
  }

  @Test
  fun areaClickGoesToChild() = testLoaded { uiState ->
    uiState.onAction(AreaClick("child"))

    assertEquals(
      listOf(
        AreaNavKey(
          id = "child",
          name = "Child",
          path = area.path + "Child",
        ),
      ),
      areaNavKeys,
    )
  }

  @Test
  fun climbClickGoesToClimb() = testLoaded { uiState ->
    uiState.onAction(ClimbClick("climb"))

    assertEquals(
      listOf(
        ClimbNavKey(
          id = "climb",
          name = "Climb",
          path = area.path,
        ),
      ),
      climbNavKeys,
    )
  }

  @Test
  fun organizationClickGoesToOrganization() = testLoaded { uiState ->
    uiState.onAction(OrganizationClick(organization))

    assertEquals(
      listOf(
        OrganizationNavKey(
          name = organization.name,
          websiteUrl = organization.website,
          description = organization.description,
          facebookUrl = organization.facebookUrl,
          instagramUrl = organization.instagramUrl,
        ),
      ),
      organizationNavKeys,
    )
  }

  @Test
  fun filterClimbsClickGoesToClimbFilter() = testLoaded { uiState ->
    uiState.onAction(FilterClimbsClick)

    assertEquals(listOf(false), climbFilterIsBoulderingArea)
  }

  @Test
  fun editClicksGoToEditAreaContent() = testLoaded { uiState ->
    uiState.onAction(EditDescriptionClick)
    uiState.onAction(EditLocationClick)

    assertEquals(
      listOf(
        EditAreaContentNavKey(
          id = "area",
          content = area.description,
          type = EditAreaContentType.Description,
        ),
        EditAreaContentNavKey(
          id = "area",
          content = area.areaLocation,
          type = EditAreaContentType.Location,
        ),
      ),
      editNavKeys,
    )
  }

  @Test
  fun confirmingDownloadDialogDownloadsArea() = testLoaded { uiState ->
    uiState.onAction(DownloadClick)
    val dialogState = awaitState { it.loadedContent.showDownloadDialog }
    assertTrue(dialogState.loadedContent.downloadImagesChecked)

    dialogState.onAction(DownloadImagesCheckedChange(checked = false))
    awaitState { !it.loadedContent.downloadImagesChecked }.onAction(DownloadDialogConfirmClick)

    awaitState { !it.loadedContent.showDownloadDialog }
    assertEquals(
      listOf(
        DownloadRequest(
          id = "area",
          ancestorIds = area.ancestorIds,
          includeImages = false,
        ),
      ),
      areaDownloadService.downloadRequests,
    )
  }

  @Test
  fun dismissingDownloadDialogDownloadsNothing() = testLoaded { uiState ->
    uiState.onAction(DownloadClick)
    awaitState { it.loadedContent.showDownloadDialog }.onAction(DownloadDialogDismissClick)

    awaitState { !it.loadedContent.showDownloadDialog }
    assertEquals(emptyList(), areaDownloadService.downloadRequests)
  }

  @Test
  fun downloadClickIsIgnoredWhileDownloading() = testLoaded {
    areaDownloadService.downloadingAreaIds.value = setOf("colorado")
    awaitState { it.loadedContent.downloadInProgress }.onAction(DownloadClick)

    expectNoEvents()
    assertEquals(0, goToDownloadsCount)
  }

  @Test
  fun downloadClickGoesToDownloadsWhenAlreadyDownloaded() = runTest(testDispatcher) {
    val downloadedArea = DownloadedArea(
      id = "colorado",
      name = "Colorado",
      path = listOf("USA", "Colorado"),
      ancestorIds = listOf("usa", "colorado"),
      imageByteSum = 0,
      includesImages = true,
      lastUpdated = LocalDate(
        year = 2026,
        month = 12,
        day = 28,
      ),
    )
    val uiModel = uiModel(
      areaRepository = areaRepository,
      areaDownloadService = FakeAreaDownloadService(listOf(downloadedArea)),
    )

    uiModel.uiStates().test {
      awaitState { (it.content as? AreaContent.Loaded)?.isDownloaded == true }.onAction(DownloadClick)

      assertEquals(1, goToDownloadsCount)
    }
  }

  @Test
  fun areaWithTooManyClimbsIsTooLargeToDownload() = runTest(testDispatcher) {
    val largeArea = area(climbCount = climbCount(total = MAX_DOWNLOAD_CLIMB_COUNT + 1))

    uiModel(FakeAreaRepository(listOf(largeArea))).uiStates().test {
      assertTrue(awaitState { it.content is AreaContent.Loaded }.loadedContent.isTooLargeToDownload)
    }
  }

  private val AreaUiState.loadedContent get() = content as AreaContent.Loaded

  private fun testLoaded(block: suspend ReceiveTurbine<AreaUiState>.(AreaUiState) -> Unit) = runTest(testDispatcher) {
    uiModel.uiStates().test {
      block(awaitState { it.content is AreaContent.Loaded })
    }
  }

  private fun assertSnackbarAfter(
    action: AreaUiAction,
    message: StringResource,
  ) = testLoaded { uiState ->
    snackbarManager.snackbarEvents.test {
      uiState.onAction(action)

      assertEquals(SnackbarEvent(message), awaitItem())
    }
  }

  private fun uiModel(
    areaRepository: AreaRepository,
    areaDownloadService: AreaDownloadService = this.areaDownloadService,
  ) = AreaUiModel(
    navKey = AreaNavKey(
      id = "area",
      name = "Name",
      path = listOf("Path"),
    ),
    navigator = AreaNavigator(
      onGoBack = { goBackCount++ },
      onGoToHome = { goToHomeCount++ },
      onGoToArea = { areaNavKeys += it },
      onGoToClimb = { climbNavKeys += it },
      onGoToOrganization = { organizationNavKeys += it },
      onGoToClimbFilter = { climbFilterIsBoulderingArea += it },
      onGoToGallery = { galleryIds += it },
      onGoToImageViewer = { imageViewerNavKeys += it },
      onGoToEditAreaContent = { editNavKeys += it },
      onGoToDownloads = { goToDownloadsCount++ },
    ),
    areaRepository = areaRepository,
    areaDownloadService = areaDownloadService,
    bookmarkRepository = bookmarkRepository,
    climbFilterRepository = climbFilterRepository,
    userRepository = userRepository,
    mapLauncher = mapLauncher,
    shareLauncher = shareLauncher,
    snackbarManager = snackbarManager,
    mapController = mapController,
    imageUploadService = imageUploadService,
    filePickerController = filePickerController,
    imagePagingSourceFactory = imagePagingSourceFactory,
  )
}
