package io.openbeta.data.remote.user

import com.apollographql.apollo.testing.enqueueTestNetworkError
import com.apollographql.apollo.testing.enqueueTestResponse
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.remote.UpdateUserAvatarMutation
import io.openbeta.data.remote.UserByUsernameQuery
import io.openbeta.data.remote.UserQuery
import io.openbeta.data.remote.fragment.UserFragment
import io.openbeta.data.remote.testApolloClient
import io.openbeta.data.testfixtures.remote.userFragment
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

private val userQuery = UserQuery("user")

private val usernameQuery = UserByUsernameQuery("climber")

private val updateAvatarMutation = UpdateUserAvatarMutation(
  userUuid = "user",
  avatar = "/u/user/image.jpg",
)

class UserApolloDataSourceTest {

  private val apolloClient = testApolloClient()
  private val dataSource = UserApolloDataSource(apolloClient)

  @Test
  fun userIsFetchedById() = runTest {
    val user = userFragment(userUuid = "user")
    apolloClient.enqueueTestResponse(userQuery, userQueryData(user))

    assertEquals(Ok(user), dataSource.getUserById("user"))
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
