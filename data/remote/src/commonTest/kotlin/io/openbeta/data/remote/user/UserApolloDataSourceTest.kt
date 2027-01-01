package io.openbeta.data.remote.user

import app.cash.turbine.test
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.testing.enqueueTestNetworkError
import com.apollographql.apollo.testing.enqueueTestResponse
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.get
import io.openbeta.data.remote.UpdateUserAvatarMutation
import io.openbeta.data.remote.UpdateUserProfileMutation
import io.openbeta.data.remote.UserByUsernameQuery
import io.openbeta.data.remote.UserQuery
import io.openbeta.data.remote.fragment.UserFragment
import io.openbeta.data.remote.testApolloClient
import io.openbeta.data.testfixtures.remote.userFragment
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import com.apollographql.apollo.api.Error as GraphQLError

private val userQuery = UserQuery("user")

private val usernameQuery = UserByUsernameQuery("climber")

private val updateAvatarMutation = UpdateUserAvatarMutation(
  userUuid = "user",
  avatar = "/u/user/image.jpg",
)

private val updateProfileMutation = UpdateUserProfileMutation(
  userUuid = "user",
  displayName = "New Name",
  bio = "New bio",
  username = Optional.present("new-username"),
)

class UserApolloDataSourceTest {

  private val apolloClient = testApolloClient()
  private val dataSource = UserApolloDataSource(apolloClient)

  @Test
  fun userIsFetchedById() = runTest {
    val user = userFragment(userUuid = "user")
    apolloClient.enqueueTestResponse(userQuery, userQueryData(user))

    assertEquals(Ok(user), dataSource.fetchUserById("user"))
  }

  @Test
  fun missingUserByIdReturnsNotFound() = runTest {
    apolloClient.enqueueTestResponse(userQuery, UserQuery.Data(getUserPublicProfileByUuid = null))

    assertEquals(
      Err(Error.HttpError.NotFoundError),
      dataSource.fetchUserById("user"),
    )
  }

  @Test
  fun userByIdNetworkFailureReturnsNetworkError() = runTest {
    apolloClient.enqueueTestNetworkError()

    assertEquals(Err(Error.Network), dataSource.fetchUserById("user"))
  }

  @Test
  fun watchedUserEmitsAgainWhenProfileImageIsUpdated() = runTest {
    apolloClient.enqueueTestResponse(
      userQuery,
      userQueryData(
        userFragment(
          userUuid = "user",
          avatar = "/u/user/old.jpg",
        ),
      ),
    )

    dataSource.getUserById("user").test {
      assertEquals("/u/user/old.jpg", awaitItem().get()?.avatar)

      apolloClient.enqueueTestResponse(
        updateAvatarMutation,
        updateAvatarData(
          userFragment(
            userUuid = "user",
            avatar = "/u/user/image.jpg",
          ),
        ),
      )
      dataSource.updateProfileImage(
        id = "user",
        path = "/u/user/image.jpg",
      )

      assertEquals("/u/user/image.jpg", awaitItem().get()?.avatar)
      cancelAndIgnoreRemainingEvents()
    }
  }

  @Test
  fun watchedUserNetworkFailureEmitsNetworkError() = runTest {
    apolloClient.enqueueTestNetworkError()

    dataSource.getUserById("user").test {
      assertEquals(Err(Error.Network), awaitItem())
      cancelAndIgnoreRemainingEvents()
    }
  }

  @Test
  fun userIsFetchedByUsername() = runTest {
    val user = userFragment(
      userUuid = "user",
      username = "climber",
    )
    apolloClient.enqueueTestResponse(
      usernameQuery,
      UserByUsernameQuery.Data(
        UserByUsernameQuery.GetUserPublicPage(
          __typename = "UserPublicPage",
          profile = UserByUsernameQuery.Profile(
            __typename = "UserPublicProfile",
            userUuid = "user",
            userFragment = user,
          ),
        ),
      ),
    )

    assertEquals(Ok(user), dataSource.getUserByUsername("climber"))
  }

  @Test
  fun missingUserByUsernameReturnsNotFound() = runTest {
    apolloClient.enqueueTestResponse(usernameQuery, UserByUsernameQuery.Data(getUserPublicPage = null))

    assertEquals(
      Err(Error.HttpError.NotFoundError),
      dataSource.getUserByUsername("climber"),
    )
  }

  @Test
  fun userByUsernameNetworkFailureReturnsNetworkError() = runTest {
    apolloClient.enqueueTestNetworkError()

    assertEquals(Err(Error.Network), dataSource.getUserByUsername("climber"))
  }

  @Test
  fun updateProfileImageReturnsUpdatedUser() = runTest {
    val user = userFragment(
      userUuid = "user",
      avatar = "/u/user/image.jpg",
    )
    apolloClient.enqueueTestResponse(updateAvatarMutation, updateAvatarData(user))

    assertEquals(
      Ok(user),
      dataSource.updateProfileImage(
        id = "user",
        path = "/u/user/image.jpg",
      ),
    )
  }

  @Test
  fun updateProfileImageOfMissingUserReturnsNotFound() = runTest {
    apolloClient.enqueueTestResponse(updateAvatarMutation, UpdateUserAvatarMutation.Data(updateUser = null))

    assertEquals(
      Err(Error.HttpError.NotFoundError),
      dataSource.updateProfileImage(
        id = "user",
        path = "/u/user/image.jpg",
      ),
    )
  }

  @Test
  fun updateProfileImageNetworkFailureReturnsNetworkError() = runTest {
    apolloClient.enqueueTestNetworkError()

    assertEquals(
      Err(Error.Network),
      dataSource.updateProfileImage(
        id = "user",
        path = "/u/user/image.jpg",
      ),
    )
  }

  @Test
  fun updateProfileReturnsUpdatedUser() = runTest {
    val user = userFragment(
      userUuid = "user",
      username = "new-username",
      displayName = "New Name",
      bio = "New bio",
    )
    apolloClient.enqueueTestResponse(updateProfileMutation, updateProfileData(user))

    assertEquals(Ok(user), updateProfile())
  }

  @Test
  fun updateProfileWithoutUsernameOmitsUsername() = runTest {
    val user = userFragment(
      userUuid = "user",
      displayName = "New Name",
      bio = "New bio",
    )
    apolloClient.enqueueTestResponse(
      updateProfileMutation.copy(username = Optional.Absent),
      updateProfileData(user),
    )

    assertEquals(Ok(user), updateProfile(username = null))
  }

  @Test
  fun updateProfileWithTakenUsernameReturnsTaken() = assertUpdateProfileError(
    extensions = mapOf("code" to "USERNAME_TAKEN"),
    expected = Error.UsernameError.Taken,
  )

  @Test
  fun updateProfileWithRecentlyChangedUsernameReturnsDaysToWait() = assertUpdateProfileError(
    extensions = mapOf(
      "code" to "USERNAME_CHANGED_TOO_RECENTLY",
      "daysToWait" to 12,
    ),
    expected = Error.UsernameError.ChangedTooRecently(daysToWait = 12),
  )

  @Test
  fun updateProfileWithInvalidUsernameReturnsInvalidFormat() = assertUpdateProfileError(
    extensions = mapOf("code" to "USERNAME_INVALID"),
    expected = Error.UsernameError.InvalidFormat,
  )

  @Test
  fun updateProfileWithOtherErrorReturnsUnknownError() = assertUpdateProfileError(
    extensions = mapOf("code" to "FORBIDDEN"),
    expected = Error.HttpError.UnknownError,
  )

  @Test
  fun updateProfileNetworkFailureReturnsNetworkError() = runTest {
    apolloClient.enqueueTestNetworkError()

    assertEquals(Err(Error.Network), updateProfile())
  }

  private fun assertUpdateProfileError(
    extensions: Map<String, Any?>,
    expected: Error,
  ) = runTest {
    apolloClient.enqueueTestResponse(
      operation = updateProfileMutation,
      data = null,
      errors = listOf(GraphQLError.Builder("Error").extensions(extensions).build()),
    )

    assertEquals(Err(expected), updateProfile())
  }

  private suspend fun updateProfile(username: String? = "new-username") = dataSource.updateProfile(
    id = "user",
    name = "New Name",
    username = username,
    bio = "New bio",
  )

  private fun updateProfileData(user: UserFragment) = UpdateUserProfileMutation.Data(
    UpdateUserProfileMutation.UpdateUser(
      __typename = "UserPublicProfile",
      userUuid = user.userUuid,
      userFragment = user,
    ),
  )

  private fun userQueryData(user: UserFragment) = UserQuery.Data(
    UserQuery.GetUserPublicProfileByUuid(
      __typename = "UserPublicProfile",
      userUuid = user.userUuid,
      userFragment = user,
    ),
  )

  private fun updateAvatarData(user: UserFragment) = UpdateUserAvatarMutation.Data(
    UpdateUserAvatarMutation.UpdateUser(
      __typename = "UserPublicProfile",
      userUuid = user.userUuid,
      userFragment = user,
    ),
  )
}
