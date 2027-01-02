package io.openbeta.features.profile

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import io.openbeta.data.media.Image
import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.climb.ClimbNavKey
import io.openbeta.features.imageviewer.ImageViewerNavKey
import io.openbeta.features.profile.ProfileUiAction.BackClick
import io.openbeta.features.profile.ProfileUiAction.EditProfileClick
import io.openbeta.features.profile.ProfileUiAction.EditProfileImageClick
import io.openbeta.features.profile.ProfileUiAction.ImageClick
import io.openbeta.features.profile.ProfileUiAction.ImageTagClick
import io.openbeta.features.profile.ProfileUiAction.RetryClick
import io.openbeta.features.profile.ProfileUiAction.ShareClick
import io.openbeta.features.profile.ProfileUiAction.ShowAllImagesClick
import io.openbeta.features.profile.ProfileUiAction.SignOutClick
import io.openbeta.features.profile.ProfileUiAction.ViewLogbookClick
import io.openbeta.features.profile.edit.EditProfileNavKey
import io.openbeta.features.testfixtures.FakeAuthenticationService
import io.openbeta.features.testfixtures.FakeFilePickerController
import io.openbeta.features.testfixtures.FakeImageUploadService
import io.openbeta.features.testfixtures.FakeShareLauncher
import io.openbeta.features.testfixtures.FakeUserRepository
import io.openbeta.features.testfixtures.awaitState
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
import kotlinx.io.Buffer
import kotlinx.io.RawSource
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import org.jetbrains.compose.resources.StringResource
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ProfileUiModelTest {

  private val user = user("user")

  private val testDispatcher = UnconfinedTestDispatcher()
  private val userRepository = FakeUserRepository(listOf(user))
  private val authenticationService = FakeAuthenticationService()
  private val snackbarManager = SnackbarManager()
  private val shareLauncher = FakeShareLauncher()
  private val imageUploadService = FakeImageUploadService()
  private val filePickerController = FakeFilePickerController()
  private var goBackCount = 0
  private val imageViewerNavKeys = mutableListOf<ImageViewerNavKey>()
  private val areaNavKeys = mutableListOf<AreaNavKey>()
  private val climbNavKeys = mutableListOf<ClimbNavKey>()
  private val galleryUserIds = mutableListOf<String>()
  private val logbookUserIds = mutableListOf<String>()
  private val editProfileNavKeys = mutableListOf<EditProfileNavKey>()
  private val uiModel = ProfileUiModel(
    navKey = ProfileNavKey(
      userId = "user",
      name = "Nav Key Name",
      username = "nav-key-username",
      profileImage = "https://nav-key-image",
    ),
    navigator = ProfileNavigator(
      onGoBack = { goBackCount++ },
      onGoToImageViewer = { imageViewerNavKeys += it },
      onGoToArea = { areaNavKeys += it },
      onGoToClimb = { climbNavKeys += it },
      onGoToGallery = { galleryUserIds += it },
      onGoToLogbook = { logbookUserIds += it },
      onGoToEditProfile = { editProfileNavKeys += it },
    ),
    userRepository = userRepository,
    authenticationService = authenticationService,
    snackbarManager = snackbarManager,
    shareLauncher = shareLauncher,
    imageUploadService = imageUploadService,
    filePickerController = filePickerController,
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
  fun userIsLoadedAfterLoading() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      assertEquals(ProfileContent.Loading, awaitItem().content)
      assertEquals(
        ProfileContent.Loaded(
          user = user,
          isCurrentUser = false,
        ),
        awaitItem().content,
      )
    }
  }

  @Test
  fun navKeyUserIsShownUntilUserIsLoaded() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      val loadingState = awaitItem()
      assertEquals("Nav Key Name", loadingState.name)
      assertEquals("nav-key-username", loadingState.username)
      assertEquals("https://nav-key-image", loadingState.profileImage)

      val loadedState = awaitState { it.content is ProfileContent.Loaded }
      assertEquals(user.name, loadedState.name)
      assertEquals(user.username, loadedState.username)
      assertEquals(user.profileImage, loadedState.profileImage)
    }
  }

  @Test
  fun signedInUserIsMarkedAsCurrentUser() = runTest(testDispatcher) {
    userRepository.currentlyLoggedInUser.value = user

    uiModel.uiStates().test {
      val content = awaitState { it.content is ProfileContent.Loaded }.content

      assertTrue((content as ProfileContent.Loaded).isCurrentUser)
    }
  }

  @Test
  fun updatedUserIsShown() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitState { it.content is ProfileContent.Loaded }

      val updatedUser = user.copy(profileImage = "https://image")
      userRepository.users.value = listOf(updatedUser)

      awaitState { (it.content as ProfileContent.Loaded).user == updatedUser }
    }
  }

  @Test
  fun editProfileClickGoesToEditProfile() = testLoaded { uiState ->
    uiState.onAction(EditProfileClick)

    assertEquals(
      listOf(
        EditProfileNavKey(
          name = user.name,
          username = user.username,
          bio = user.bio,
        ),
      ),
      editProfileNavKeys,
    )
  }

  @Test
  fun editProfileImageClickUploadsPickedImage() = testLoaded { uiState ->
    val pickedImage = Buffer()
    filePickerController.image = pickedImage

    uiState.onAction(EditProfileImageClick)

    assertEquals(listOf<RawSource>(pickedImage), imageUploadService.profileImageUploads)
  }

  @Test
  fun cancelledImagePickerUploadsNothing() = testLoaded { uiState ->
    uiState.onAction(EditProfileImageClick)

    assertEquals(emptyList(), imageUploadService.profileImageUploads)
  }

  @Test
  fun userImagesAreShown() = testLoaded { uiState ->
    uiState.images.first()

    assertEquals(listOf("user"), userRepository.requestedImageUserIds)
  }

  @Test
  fun networkErrorShowsNetworkError() = runTest(testDispatcher) {
    userRepository.readError = Error.Network

    uiModel.uiStates().test {
      assertEquals(ProfileContent.Loading, awaitItem().content)
      awaitState { it.content == ProfileContent.NetworkError }
    }
  }

  @Test
  fun otherErrorShowsUnknownError() = runTest(testDispatcher) {
    userRepository.readError = Error.HttpError.ServerError

    uiModel.uiStates().test {
      awaitState { it.content == ProfileContent.UnknownError }
    }
  }

  @Test
  fun retryClickReloadsUser() = runTest(testDispatcher) {
    userRepository.readError = Error.Network

    uiModel.uiStates().test {
      val errorState = awaitState { it.content == ProfileContent.NetworkError }

      userRepository.readError = null
      errorState.onAction(RetryClick)

      awaitState { it.content is ProfileContent.Loaded }
    }
  }

  @Test
  fun backClickGoesBack() = testLoaded { uiState ->
    uiState.onAction(BackClick)

    assertEquals(1, goBackCount)
  }

  @Test
  fun shareClickSharesProfileUrl() = testLoaded { uiState ->
    uiState.onAction(ShareClick)

    assertEquals(listOf("https://openbeta.io/u/user"), shareLauncher.sharedContent)
  }

  @Test
  fun shareClickWhileLoadingSharesProfileUrl() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      val loadingState = awaitItem()
      assertEquals(ProfileContent.Loading, loadingState.content)

      loadingState.onAction(ShareClick)

      assertEquals(listOf("https://openbeta.io/u/user"), shareLauncher.sharedContent)
      cancelAndIgnoreRemainingEvents()
    }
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
  fun imageClickGoesToImageViewer() = testLoaded { uiState ->
    uiState.onAction(ImageClick(1))

    assertEquals(
      listOf(
        ImageViewerNavKey(
          id = "user",
          source = "User",
          index = 1,
        ),
      ),
      imageViewerNavKeys,
    )
  }

  @Test
  fun areaImageTagClickGoesToArea() = testLoaded { uiState ->
    uiState.onAction(ImageTagClick(imageTag(Image.Tag.Type.Area)))

    assertEquals(
      listOf(
        AreaNavKey(
          id = "target",
          name = "Target",
          path = listOf("USA", "Colorado"),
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
          path = listOf("USA", "Colorado"),
        ),
      ),
      climbNavKeys,
    )
  }

  @Test
  fun showAllImagesClickGoesToGallery() = testLoaded { uiState ->
    uiState.onAction(ShowAllImagesClick)

    assertEquals(listOf("user"), galleryUserIds)
  }

  @Test
  fun viewLogbookClickGoesToLogbook() = testLoaded { uiState ->
    uiState.onAction(ViewLogbookClick)

    assertEquals(listOf("user"), logbookUserIds)
  }

  @Test
  fun signOutClickSignsOutAndGoesBack() = testLoaded { uiState ->
    uiState.onAction(SignOutClick)

    assertEquals(1, authenticationService.signOutCount)
    assertEquals(1, goBackCount)
  }

  @Test
  fun signOutErrorShowsSnackbar() {
    authenticationService.error = Error.Network

    assertSnackbarAfter(
      action = SignOutClick,
      message = Res.string.common_generic_error_message,
    )
    assertEquals(0, goBackCount)
  }

  private fun testLoaded(block: suspend ReceiveTurbine<ProfileUiState>.(ProfileUiState) -> Unit) =
    runTest(testDispatcher) {
      uiModel.uiStates().test {
        block(awaitState { it.content is ProfileContent.Loaded })
      }
    }

  private fun assertSnackbarAfter(
    action: ProfileUiAction,
    message: StringResource,
  ) = testLoaded { uiState ->
    snackbarManager.snackbarEvents.test {
      uiState.onAction(action)

      assertEquals(SnackbarEvent(message), awaitItem())
    }
  }
}
