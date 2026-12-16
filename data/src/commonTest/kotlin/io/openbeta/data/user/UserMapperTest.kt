package io.openbeta.data.user

import io.openbeta.data.media.MEDIA_BASE_URL
import io.openbeta.data.testfixtures.remote.userByUsernameProfile
import io.openbeta.data.testfixtures.remote.userQueryProfile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import io.openbeta.data.local.user.User as LocalUser

class UserMapperTest {

  @Test
  fun mapsUserProfile() {
    val user = userQueryProfile(
      userUuid = "id",
      username = "climber",
      displayName = "Climber",
      bio = "Bio",
      avatar = "/avatar.jpg",
    ).toDomainModel()

    assertEquals(
      User(
        id = "id",
        name = "Climber",
        username = "climber",
        bio = "Bio",
        profileImage = "$MEDIA_BASE_URL/avatar.jpg",
      ),
      user,
    )
  }

  @Test
  fun mapsUsernameProfile() {
    val user = userByUsernameProfile(
      userUuid = "id",
      username = "climber",
      displayName = "Climber",
      bio = "Bio",
      avatar = "/avatar.jpg",
    ).toDomainModel()

    assertEquals(
      User(
        id = "id",
        name = "Climber",
        username = "climber",
        bio = "Bio",
        profileImage = "$MEDIA_BASE_URL/avatar.jpg",
      ),
      user,
    )
  }

  @Test
  fun missingProfileFieldsMapToDefaults() {
    val user = userQueryProfile(
      displayName = null,
      bio = null,
      avatar = null,
    ).toDomainModel()

    assertEquals("", user.name)
    assertEquals("", user.bio)
    assertNull(user.profileImage)
  }

  @Test
  fun mapsUserToLocalModel() {
    val user = User(
      id = "id",
      name = "Climber",
      username = "climber",
      bio = "Bio",
      profileImage = "image",
    )

    assertEquals(
      LocalUser(
        id = "id",
        name = "Climber",
        username = "climber",
        bio = "Bio",
        profileImage = "image",
      ),
      user.toLocalModel(),
    )
  }
}
