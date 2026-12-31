package io.openbeta.features.gallery

import app.cash.turbine.test
import io.openbeta.data.media.MediaEntityType
import io.openbeta.features.addimage.AddImageNavKey
import io.openbeta.features.addimage.AddImagePicker
import io.openbeta.features.gallery.GalleryUiAction.AddImageClick
import io.openbeta.features.gallery.GalleryUiAction.BackClick
import io.openbeta.features.gallery.GalleryUiAction.ImageClick
import io.openbeta.features.imageviewer.ImageViewerNavKey
import io.openbeta.features.testfixtures.FakeAreaImagePagingSourceFactory
import io.openbeta.features.testfixtures.FakeClimbImagePagingSourceFactory
import io.openbeta.features.testfixtures.FakeFilePickerController
import io.openbeta.features.testfixtures.FakeUserImagePagingSourceFactory
import io.openbeta.features.testfixtures.FakeUserRepository
import io.openbeta.features.testfixtures.uiStates
import io.openbeta.features.testfixtures.user
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.io.Buffer
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GalleryUiModelTest {

  private val testDispatcher = UnconfinedTestDispatcher()
  private val areaImagePagingSourceFactory = FakeAreaImagePagingSourceFactory()
  private val climbImagePagingSourceFactory = FakeClimbImagePagingSourceFactory()
  private val userImagePagingSourceFactory = FakeUserImagePagingSourceFactory()
  private val userRepository = FakeUserRepository()
  private var goBackCount = 0
  private val filePickerController = FakeFilePickerController()
  private val addImageNavKeys = mutableListOf<AddImageNavKey>()
  private val imageViewerNavKeys = mutableListOf<ImageViewerNavKey>()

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
  fun addImageButtonIsHiddenWhenSignedOut() = runTest(testDispatcher) {
    uiModel(Source.Area).uiStates().test {
      assertFalse(awaitItem().addImageButtonVisible)
    }
  }

  @Test
  fun addImageButtonIsVisibleForAreasAndClimbsWhenSignedIn() = runTest(testDispatcher) {
    userRepository.currentlyLoggedInUser.value = user()

    uiModel(Source.Area).uiStates().test { assertTrue(awaitItem().addImageButtonVisible) }
    uiModel(Source.Climb).uiStates().test { assertTrue(awaitItem().addImageButtonVisible) }
  }

  @Test
  fun addImageButtonIsHiddenForUserImages() = runTest(testDispatcher) {
    userRepository.currentlyLoggedInUser.value = user()

    uiModel(Source.User).uiStates().test {
      assertFalse(awaitItem().addImageButtonVisible)
    }
  }

  @Test
  fun backClickGoesBack() = runTest(testDispatcher) {
    uiModel(Source.Area).uiStates().test {
      awaitItem().onAction(BackClick)

      assertEquals(1, goBackCount)
    }
  }

  @Test
  fun imageClickGoesToImageViewer() = runTest(testDispatcher) {
    Source.entries.forEach { source ->
      uiModel(source).uiStates().test { awaitItem().onAction(ImageClick(1)) }
    }

    assertEquals(
      listOf("Area", "Climb", "User").map { source ->
        ImageViewerNavKey(
          id = "id",
          source = source,
          index = 1,
        )
      },
      imageViewerNavKeys,
    )
  }

  @Test
  fun pickedImageGoesToAddImage() = runTest(testDispatcher) {
    filePickerController.image = Buffer()

    uiModel(Source.Area).uiStates().test { awaitItem().onAction(AddImageClick) }
    uiModel(Source.Climb).uiStates().test { awaitItem().onAction(AddImageClick) }

    assertEquals(
      listOf(MediaEntityType.Area, MediaEntityType.Climb).map { entityType ->
        AddImageNavKey(
          entityId = "id",
          entityType = entityType,
        )
      },
      addImageNavKeys,
    )
  }

  @Test
  fun cancelledImagePickerStaysOnScreen() = runTest(testDispatcher) {
    uiModel(Source.Area).uiStates().test { awaitItem().onAction(AddImageClick) }

    assertEquals(emptyList(), addImageNavKeys)
  }

  private fun uiModel(source: Source) = GalleryUiModel(
    navKey = GalleryNavKey(
      id = "id",
      source = source.name,
    ),
    navigator = GalleryNavigator(
      onGoBack = { goBackCount++ },
      onGoToAddImage = { addImageNavKeys += it },
      onGoToImageViewer = { imageViewerNavKeys += it },
    ),
    userRepository = userRepository,
    areaImagePagingSourceFactory = areaImagePagingSourceFactory,
    climbImagePagingSourceFactory = climbImagePagingSourceFactory,
    userImagePagingSourceFactory = userImagePagingSourceFactory,
    addImagePicker = AddImagePicker(filePickerController),
  )
}
