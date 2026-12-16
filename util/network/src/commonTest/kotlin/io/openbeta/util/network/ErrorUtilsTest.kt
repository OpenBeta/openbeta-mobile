package io.openbeta.util.network

import com.apollographql.apollo.exception.ApolloHttpException
import com.apollographql.apollo.exception.ApolloNetworkException
import com.apollographql.apollo.exception.DefaultApolloException
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.error.Error.HttpError
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class ErrorUtilsTest {

  @Test
  fun serverStatusCodesMapToServerError() {
    listOf(500, 502, 503).forEach { assertEquals(HttpError.ServerError, it.toHttpError()) }
  }

  @Test
  fun clientStatusCodesMapToMatchingError() {
    assertEquals(HttpError.NotFoundError, 404.toHttpError())
    assertEquals(HttpError.ForbiddenError, 403.toHttpError())
  }

  @Test
  fun otherStatusCodesMapToUnknownError() {
    listOf(400, 401, 429, 504).forEach { assertEquals(HttpError.UnknownError, it.toHttpError()) }
  }

  @Test
  fun apolloNetworkExceptionMapsToNetworkError() {
    assertEquals(Error.Network, ApolloNetworkException("offline").toApiError())
  }

  @Test
  fun apolloHttpExceptionMapsByStatusCode() {
    val exception = ApolloHttpException(statusCode = 403, headers = emptyList(), body = null, message = "forbidden")

    assertEquals(HttpError.ForbiddenError, exception.toApiError())
  }

  @Test
  fun otherApolloExceptionMapsToUnknownError() {
    assertEquals(HttpError.UnknownError, DefaultApolloException("parse").toApiError())
  }

  @Test
  fun ioExceptionMapsToNetworkError() {
    assertEquals(Error.Network, IOException("timeout").toApiError())
  }

  @Test
  fun illegalArgumentExceptionMapsToNotFoundError() {
    assertEquals(HttpError.NotFoundError, IllegalArgumentException("missing").toApiError())
  }

  @Test
  fun unknownExceptionIsRethrown() {
    val exception = IllegalStateException("bug")

    assertSame(exception, assertFailsWith<IllegalStateException> { exception.toApiError() })
  }
}
