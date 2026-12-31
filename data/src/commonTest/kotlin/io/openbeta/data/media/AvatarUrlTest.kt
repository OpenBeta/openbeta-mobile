package io.openbeta.data.media

import kotlin.test.Test
import kotlin.test.assertEquals

class AvatarUrlTest {

  @Test
  fun relativeAvatarIsResolvedAgainstMediaBaseUrl() {
    assertEquals("$MEDIA_BASE_URL/u/id/image.jpg", "/u/id/image.jpg".toAvatarUrl())
  }

  @Test
  fun absoluteAvatarIsKept() {
    val url = "https://s.gravatar.com/avatar/image"

    assertEquals(url, url.toAvatarUrl())
  }
}
