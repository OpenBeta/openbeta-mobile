package io.openbeta.util.network

import io.ktor.client.plugins.ResponseException
import io.ktor.http.HttpStatusCode.Companion.BadGateway
import io.ktor.http.HttpStatusCode.Companion.Forbidden
import io.ktor.http.HttpStatusCode.Companion.InternalServerError
import io.ktor.http.HttpStatusCode.Companion.NotFound
import io.ktor.http.HttpStatusCode.Companion.ServiceUnavailable
import io.openbeta.util.common.error.Error.HttpError

internal fun ResponseException.toHttpError() = when (response.status) {
  BadGateway, ServiceUnavailable, InternalServerError -> HttpError.ServerError
  NotFound -> HttpError.NotFoundError
  Forbidden -> HttpError.ForbiddenError
  else -> HttpError.UnknownError
}
