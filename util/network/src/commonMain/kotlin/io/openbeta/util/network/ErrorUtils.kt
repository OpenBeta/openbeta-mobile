package io.openbeta.util.network

import com.apollographql.apollo.exception.ApolloException
import com.apollographql.apollo.exception.ApolloHttpException
import com.apollographql.apollo.exception.ApolloNetworkException
import io.ktor.client.plugins.ResponseException
import io.ktor.http.HttpStatusCode.Companion.BadGateway
import io.ktor.http.HttpStatusCode.Companion.Forbidden
import io.ktor.http.HttpStatusCode.Companion.InternalServerError
import io.ktor.http.HttpStatusCode.Companion.NotFound
import io.ktor.http.HttpStatusCode.Companion.ServiceUnavailable
import io.ktor.util.network.UnresolvedAddressException
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.error.Error.HttpError
import kotlinx.io.IOException

/**
 * @return the [Error] for an exception thrown while making a network request.
 *
 * @throws Throwable this exception if it is not a known network exception.
 */
fun Throwable.toApiError(): Error = when (this) {
  is ApolloNetworkException -> Error.Network
  is ApolloHttpException -> toHttpError()
  is ApolloException -> HttpError.UnknownError
  is ResponseException -> toHttpError()
  is UnresolvedAddressException,
  is IOException,
  -> Error.Network
  is IllegalArgumentException -> HttpError.NotFoundError
  else -> throw this
}

internal fun ApolloHttpException.toHttpError() = statusCode.toHttpError()

internal fun ResponseException.toHttpError() = response.status.value.toHttpError()

internal fun Int.toHttpError() = when (this) {
  BadGateway.value, ServiceUnavailable.value, InternalServerError.value -> HttpError.ServerError
  NotFound.value -> HttpError.NotFoundError
  Forbidden.value -> HttpError.ForbiddenError
  else -> HttpError.UnknownError
}
