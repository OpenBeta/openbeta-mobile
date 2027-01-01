package io.openbeta.features.imageviewer

import app.cash.turbine.test
import io.openbeta.data.media.Image
import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.climb.ClimbNavKey
import io.openbeta.features.imageviewer.ImageViewerUiAction.BackClick
import io.openbeta.features.imageviewer.ImageViewerUiAction.ScreenClick
import io.openbeta.features.imageviewer.ImageViewerUiAction.TagClick
import io.openbeta.features.imageviewer.ImageViewerUiAction.UsernameClick
import io.openbeta.features.profile.ProfileNavKey
import io.openbeta.features.testfixtures.FakeAreaImagePagingSourceFactory
import io.openbeta.features.testfixtures.FakeClimbImagePagingSourceFactory
import io.openbeta.features.testfixtures.FakeUserImagePagingSourceFactory
import io.openbeta.features.testfixtures.imageTag
import io.openbeta.features.testfixtures.uiStates
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ImageViewerUiModelTest {

  private val testDispatcher = UnconfinedTestDispatcher()
  private val areaImagePagingSourceFactory = FakeAreaImagePagingSourceFactory()
  private val climbImagePagingSourceFactory = FakeClimbImagePagingSourceFactory()
  private val userImagePagingSourceFactory = FakeUserImagePagingSourceFactory()
  private var goBackCount = 0
  private val areaNavKeys = mutableListOf<AreaNavKey>()
  private val climbNavKeys = mutableListOf<ClimbNavKey>()
  private val profileNavKeys = mutableListOf<ProfileNavKey>()

  @BeforeTest
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @AfterTest
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun areaImagesAreShown() = runTest(testDispatcher) {
    uiModel(Source.Area).uiStates().test {
      awaitItem().images.first()

      assertEquals(listOf("id"), areaImagePagingSourceFactory.requestedAreaIds)
    }
  }

  @Test
  fun climbImagesAreShown() = runTest(testDispatcher) {
    uiModel(Source.Climb).uiStates().test {
      awaitItem().images.first()

      assertEquals(listOf("id"), climbImagePagingSourceFactory.requestedClimbIds)
    }
  }

  @Test
  fun userImagesAreShown() = runTest(testDispatcher) {
    uiModel(Source.User).uiStates().test {
      awaitItem().images.first()

      assertEquals(listOf("id"), userImagePagingSourceFactory.requestedUserIds)
    }
  }

  @Test
  fun indexFromNavKeyIsShown() = runTest(testDispatcher) {
    uiModel().uiStates().test {
      assertEquals(2, awaitItem().index)
    }
  }

  @Test
  fun screenClickTogglesUi() = runTest(testDispatcher) {
    uiModel().uiStates().test {
      val uiState = awaitItem()
      assertFalse(uiState.uiVisible)

      uiState.onAction(ScreenClick)
      val visibleState = awaitItem()
      assertTrue(visibleState.uiVisible)

      visibleState.onAction(ScreenClick)
      assertFalse(awaitItem().uiVisible)
    }
  }

  @Test
  fun backClickGoesBack() = runTest(testDispatcher) {
    uiModel().uiStates().test {
      awaitItem().onAction(BackClick)

      assertEquals(1, goBackCount)
    }
  }

  @Test
  fun areaTagClickGoesToArea() = runTest(testDispatcher) {
    uiModel().uiStates().test {
      awaitItem().onAction(TagClick(imageTag(Image.Tag.Type.Area)))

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
  }

  @Test
  fun climbTagClickGoesToClimb() = runTest(testDispatcher) {
    uiModel().uiStates().test {
      awaitItem().onAction(TagClick(imageTag(Image.Tag.Type.Climb)))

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
  }

  @Test
  fun usernameClickGoesToProfile() = runTest(testDispatcher) {
    val image = Image(
      id = "image",
      url = "https://image",
      mediumUrl = "https://image/medium",
      userId = "user",
      userDisplayName = "User",
      username = "username",
      userAvatar = "https://avatar",
      description = null,
      tags = emptyList(),
    )

    uiModel().uiStates().test {
      awaitItem().onAction(UsernameClick(image))

      assertEquals(
        listOf(
          ProfileNavKey(
            userId = "user",
            name = "User",
            username = "username",
            profileImage = "https://avatar",
          ),
        ),
        profileNavKeys,
      )
    }
  }

  private fun uiModel(source: Source = Source.Area) = ImageViewerUiModel(
    navKey = ImageViewerNavKey(
      id = "id",
      source = source.name,
      index = 2,
    ),
    navigator = ImageViewerNavigator(
      onGoBack = { goBackCount++ },
      onGoToArea = { areaNavKeys += it },
      onGoToClimb = { climbNavKeys += it },
      onGoToProfile = { profileNavKeys += it },
    ),
    areaImagePagingSourceFactory = areaImagePagingSourceFactory,
    climbImagePagingSourceFactory = climbImagePagingSourceFactory,
    userImagePagingSourceFactory = userImagePagingSourceFactory,
  )
}
