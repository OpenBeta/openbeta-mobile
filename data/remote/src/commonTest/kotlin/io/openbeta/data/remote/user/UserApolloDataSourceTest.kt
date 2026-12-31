package io.openbeta.data.remote.user

import com.apollographql.apollo.testing.enqueueTestNetworkError
import com.apollographql.apollo.testing.enqueueTestResponse
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.remote.UpdateUserAvatarMutation
import io.openbeta.data.remote.UserByUsernameQuery
import io.openbeta.data.remote.UserQuery
import io.openbeta.data.remote.testApolloClient
import io.openbeta.data.testfixtures.remote.userByUsernameProfile
import io.openbeta.data.testfixtures.remote.userQueryProfile
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

private val userQuery = UserQuery("user")

private val usernameQuery = UserByUsernameQuery("climber")

class UserApolloDataSourceTest {

  private val apolloClient = testApolloClient()
  private val dataSource = UserApolloDataSource(apolloClient)

  @Test
  fun userIsFetchedById() = runTest {
    val profile = userQueryProfile(userUuid = "user")
    apolloClient.enqueueTestResponse(userQuery, UserQuery.Data(profile))

    assertEquals(Ok(profile), dataSource.getUserById("user"))
  }

  @Test
  fun missingUserByIdReturnsNotFound() = runTest {
    apolloClient.enqueueTestResponse(userQuery, UserQuery.Data(getUserPublicProfileByUuid = null))

    assertEquals(
      Err(Error.HttpError.NotFoundError),
      dataSource.getUserById("user"),
    )
  }

  @Test
  fun userByIdNetworkFailureReturnsNetworkError() = runTest {
    apolloClient.enqueueTestNetworkError()

    assertEquals(Err(Error.Network), dataSource.getUserById("user"))
  }

  @Test
  fun userIsFetchedByUsername() = runTest {
    val profile = userByUsernameProfile(username = "climber")
    apolloClient.enqueueTestResponse(
      usernameQuery,
      UserByUsernameQuery.Data(
        UserByUsernameQuery.GetUserPublicPage(
          __typename = "UserPublicPage",
          profile = profile,
        ),
      ),
    )

    assertEquals(Ok(profile), dataSource.getUserByUsername("climber"))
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
  fun profileImageIsUpdated() = runTest {
    apolloClient.enqueueTestResponse(
      UpdateUserAvatarMutation(
        userUuid = "user",
        avatar = "/u/user/image.jpg",
      ),
      UpdateUserAvatarMutation.Data(updateUserProfile = true),
    )

    assertEquals(
      Ok(Unit),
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
}
