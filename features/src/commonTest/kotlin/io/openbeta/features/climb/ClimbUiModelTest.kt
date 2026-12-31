package io.openbeta.features.climb

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import io.openbeta.data.media.MediaEntityType
import io.openbeta.data.settings.LengthUnit
import io.openbeta.featureflags.FeatureFlag
import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.climb.ClimbUiAction.AddImageClick
import io.openbeta.features.climb.ClimbUiAction.BackClick
import io.openbeta.features.climb.ClimbUiAction.BookmarkClick
import io.openbeta.features.climb.ClimbUiAction.EditClick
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
import io.openbeta.features.climb.edit.EditClimbContentNavKey
import io.openbeta.features.climb.edit.EditClimbContentType
import io.openbeta.features.imageviewer.ImageViewerNavKey
import io.openbeta.features.testfixtures.FakeBookmarkRepository
import io.openbeta.features.testfixtures.FakeClimbImagePagingSourceFactory
import io.openbeta.features.testfixtures.FakeClimbRepository
import io.openbeta.features.testfixtures.FakeFeatureFlagRepository
import io.openbeta.features.testfixtures.FakeFilePickerController
import io.openbeta.features.testfixtures.FakeImageUploadService
import io.openbeta.features.testfixtures.FakeImageUploadService.Upload
import io.openbeta.features.testfixtures.FakeMapLauncher
import io.openbeta.features.testfixtures.FakeSettingsRepository
import io.openbeta.features.testfixtures.FakeShareLauncher
import io.openbeta.features.testfixtures.FakeUserRepository
import io.openbeta.features.testfixtures.awaitState
import io.openbeta.features.testfixtures.climb
import io.openbeta.features.testfixtures.uiStates
import io.openbeta.features.testfixtures.user
import io.openbeta.features.tick.TickNavKey
import io.openbeta.notification.snackbar.SnackbarEvent
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.io.Buffer
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.climb_screen_bookmark_error_message
import openbeta.features.generated.resources.common_generic_error_message
import org.jetbrains.compose.resources.StringResource
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ClimbUiModelTest {

  private val climb = climb()

  private val testDispatcher = UnconfinedTestDispatcher()
  private val climbRepository = FakeClimbRepository(listOf(climb))
  private val bookmarkRepository = FakeBookmarkRepository()
  private val userRepository = FakeUserRepository()
  private val mapLauncher = FakeMapLauncher()
  private val shareLauncher = FakeShareLauncher()
  private val snackbarManager = SnackbarManager()
  private val imageUploadService = FakeImageUploadService()
  private val filePickerController = FakeFilePickerController()
  private val imagePagingSourceFactory = FakeClimbImagePagingSourceFactory()
  private val settingsRepository = FakeSettingsRepository()
  private val featureFlagRepository = FakeFeatureFlagRepository()
  private var goBackCount = 0
  private val tickNavKeys = mutableListOf<TickNavKey>()
  private val tickListClimbIds = mutableListOf<String>()
  private val areaNavKeys = mutableListOf<AreaNavKey>()
  private val galleryIds = mutableListOf<String>()
  private val imageViewerNavKeys = mutableListOf<ImageViewerNavKey>()
  private val editClimbIds = mutableListOf<String>()
  private val editNavKeys = mutableListOf<EditClimbContentNavKey>()
  private val editDescriptionClimbIds = mutableListOf<String>()
  private val uiModel = ClimbUiModel(
    navKey = ClimbNavKey(
      id = "climb",
      name = "Name",
      path = listOf("Path"),
    ),
    navigator = ClimbNavigator(
      onGoBack = { goBackCount++ },
      onGoToTick = { tickNavKeys += it },
      onGoToTickList = { tickListClimbIds += it },
      onGoToArea = { areaNavKeys += it },
      onGoToGallery = { galleryIds += it },
      onGoToImageViewer = { imageViewerNavKeys += it },
      onGoToEditClimb = { editClimbIds += it },
      onGoToEditClimbContent = { editNavKeys += it },
      onGoToEditClimbDescription = { editDescriptionClimbIds += it },
    ),
    climbRepository = climbRepository,
    bookmarkRepository = bookmarkRepository,
    userRepository = userRepository,
    mapLauncher = mapLauncher,
    shareLauncher = shareLauncher,
    snackbarManager = snackbarManager,
    imageUploadService = imageUploadService,
    filePickerController = filePickerController,
    imagePagingSourceFactory = imagePagingSourceFactory,
    settingsRepository = settingsRepository,
    featureFlagRepository = featureFlagRepository,
  )

  @BeforeTest
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @AfterTest
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun nameAndPathFromNavKeyAreShownUntilClimbIsLoaded() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      val loadingState = awaitItem()
      assertEquals("Name", loadingState.name)
      assertEquals(listOf("Path"), loadingState.path)
      assertEquals(ClimbContent.Loading, loadingState.content)

      val loadedState = awaitState { it.content is ClimbContent.Loaded }
      assertEquals(climb.name, loadedState.name)
      assertEquals(climb.pathTokens, loadedState.path)
      assertEquals(climb, loadedState.loadedContent.climb)
    }
  }

  @Test
  fun networkErrorShowsNetworkError() = runTest(testDispatcher) {
    climbRepository.readError = Error.Network

    uiModel.uiStates().test {
      assertEquals(ClimbContent.Loading, awaitItem().content)
      awaitState { it.content == ClimbContent.NetworkError }
    }
  }

  @Test
  fun otherErrorShowsUnknownError() = runTest(testDispatcher) {
    climbRepository.readError = Error.HttpError.ServerError

    uiModel.uiStates().test {
      awaitState { it.content == ClimbContent.UnknownError }
    }
  }

  @Test
  fun retryClickReloadsClimb() = runTest(testDispatcher) {
    climbRepository.readError = Error.Network

    uiModel.uiStates().test {
      val errorState = awaitState { it.content == ClimbContent.NetworkError }

      climbRepository.readError = null
      errorState.onAction(RetryClick)

      awaitState { it.content is ClimbContent.Loaded }
    }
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
  fun editingDetailsRequiresSignInAndFlag() = testLoaded { uiState ->
    assertFalse(uiState.canEditDetails)

    userRepository.currentlyLoggedInUser.value = user()
    assertFalse(awaitState { it.canEdit }.canEditDetails)

    featureFlagRepository.enable(FeatureFlag.ClimbEditing)
    awaitState { it.canEditDetails }

    userRepository.currentlyLoggedInUser.value = null
    awaitState { !it.canEditDetails }
  }

  @Test
  fun lengthUnitFollowsSettings() = testLoaded { uiState ->
    assertEquals(LengthUnit.Metric, uiState.lengthUnit)

    settingsRepository.lengthUnit.value = LengthUnit.Imperial

    awaitState { it.lengthUnit == LengthUnit.Imperial }
  }

  @Test
  fun climbImagesAreShown() = testLoaded { uiState ->
    uiState.images.first()

    assertEquals(listOf("climb"), imagePagingSourceFactory.requestedClimbIds)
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

    assertEquals(listOf(climb.location), mapLauncher.openedLocations)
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
  fun shareClickSharesClimbUrl() = testLoaded { uiState ->
    uiState.onAction(ShareClick)

    assertEquals(listOf("https://openbeta.io/climbs/climb"), shareLauncher.sharedContent)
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
      message = Res.string.climb_screen_bookmark_error_message,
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

    assertEquals(listOf("climb"), galleryIds)
  }

  @Test
  fun imageClickGoesToImageViewer() = testLoaded { uiState ->
    uiState.onAction(ImageClick(1))

    assertEquals(
      listOf(
        ImageViewerNavKey(
          id = "climb",
          source = "Climb",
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
          entityId = "climb",
          entityType = MediaEntityType.Climb,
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
  fun editClickGoesToEditClimb() = testLoaded { uiState ->
    uiState.onAction(EditClick)

    assertEquals(listOf("climb"), editClimbIds)
  }

  @Test
  fun editClicksGoToEditClimbContent() = testLoaded { uiState ->
    uiState.onAction(EditLocationClick)
    uiState.onAction(EditProtectionClick)

    assertEquals(
      listOf(
        EditClimbContentNavKey(
          id = "climb",
          content = climb.description.location,
          type = EditClimbContentType.Location,
        ),
        EditClimbContentNavKey(
          id = "climb",
          content = climb.description.protection,
          type = EditClimbContentType.Protection,
        ),
      ),
      editNavKeys,
    )
  }

  @Test
  fun editDescriptionClickGoesToEditClimbDescription() = testLoaded { uiState ->
    uiState.onAction(EditDescriptionClick)

    assertEquals(listOf("climb"), editDescriptionClimbIds)
    assertEquals(emptyList(), editNavKeys)
  }

  @Test
  fun tickClickGoesToNewTick() = testLoaded { uiState ->
    uiState.onAction(TickClick)

    val tickNavKey = tickNavKeys.single()
    assertEquals(
      TickNavKey(
        isEditing = false,
        date = tickNavKey.date,
        climbId = "climb",
        climbName = climb.name,
        climbGrade = climb.grade,
        isBoulder = false,
      ),
      tickNavKey,
    )
  }

  @Test
  fun viewTicksClickGoesToTickList() = testLoaded { uiState ->
    uiState.onAction(ViewTicksClick)

    assertEquals(listOf("climb"), tickListClimbIds)
  }

  private val ClimbUiState.loadedContent get() = content as ClimbContent.Loaded

  private fun testLoaded(block: suspend ReceiveTurbine<ClimbUiState>.(ClimbUiState) -> Unit) = runTest(testDispatcher) {
    uiModel.uiStates().test {
      block(awaitState { it.content is ClimbContent.Loaded })
    }
  }

  private fun assertSnackbarAfter(
    action: ClimbUiAction,
    message: StringResource,
  ) = testLoaded { uiState ->
    snackbarManager.snackbarEvents.test {
      uiState.onAction(action)

      assertEquals(SnackbarEvent(message), awaitItem())
    }
  }
}
