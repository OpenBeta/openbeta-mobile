package io.openbeta.data.remote.user

import co.touchlab.kermit.CommonWriter
import co.touchlab.kermit.Logger
import com.apollographql.apollo.testing.enqueueTestNetworkError
import com.apollographql.apollo.testing.enqueueTestResponse
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.remote.UserByUsernameQuery
import io.openbeta.data.remote.UserQuery
import io.openbeta.data.remote.testApolloClient
import io.openbeta.data.testfixtures.remote.userByUsernameProfile
import io.openbeta.data.testfixtures.remote.userQueryProfile
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private val userQuery = UserQuery("user")

private val usernameQuery = UserByUsernameQuery("climber")

class UserApolloDataSourceTest {

  private val apolloClient = testApolloClient()
  private val dataSource = UserApolloDataSource(apolloClient)

  @BeforeTest
  fun setUp() {
    Logger.setLogWriters(CommonWriter())
  }

  @Test
  fun userIsFetchedById() = runTest {
    val profile = userQueryProfile(userUuid = "user")
    apolloClient.enqueueTestResponse(userQuery, UserQuery.Data(profile))

    assertEquals(Ok(profile), dataSource.getUserById("user"))
  }

  @Test
  fun missingUserByIdThrows() = runTest {
    apolloClient.enqueueTestResponse(userQuery, UserQuery.Data(getUserPublicProfileByUuid = null))

    assertFailsWith<IllegalArgumentException> {
      dataSource.getUserById("user")
    }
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
  fun missingUserByUsernameThrows() = runTest {
    apolloClient.enqueueTestResponse(usernameQuery, UserByUsernameQuery.Data(getUserPublicPage = null))

    assertFailsWith<IllegalArgumentException> {
      dataSource.getUserByUsername("climber")
    }
  }

  @Test
  fun userByUsernameNetworkFailureReturnsNetworkError() = runTest {
    apolloClient.enqueueTestNetworkError()

    assertEquals(Err(Error.Network), dataSource.getUserByUsername("climber"))
  }
}
