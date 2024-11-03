package io.openbeta.features.imageviewer

import io.openbeta.data.media.Image

internal interface ImageViewerActionHandler {

  fun onBackClick() = Unit

  fun onTagClick(tag: Image.Tag) = Unit

  fun onUsernameClick(username: String) = Unit

  fun onScreenClick() = Unit
}
