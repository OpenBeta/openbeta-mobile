package io.openbeta.data.user

import io.openbeta.data.media.MEDIA_BASE_URL
import kotlin.test.Test
import kotlin.test.assertEquals

class LocalUserMapperTest {

  @Test
  fun storedUserRoundTrips() {
    val user = User(
      id = "id",
      name = "Climber",
      username = "climber",
      bio = "Bio",
      profileImage = "$MEDIA_BASE_URL/avatar.jpg",
    )

    assertEquals(user, user.toLocalModel().toDomainModel())
  }
}
