package io.openbeta.util.network

import co.touchlab.kermit.Logger
import io.ktor.client.plugins.ResponseException
import io.ktor.util.network.UnresolvedAddressException
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.Result
import kotlinx.io.IOException

/**
 * Convenience method for handling exceptions thrown by Ktor and mapping api responses to [Result].
 *
 * @param name name of this api call used for logging purposes.
 */
suspend fun <T> safeApiCall(
  logger: Logger,
  name: String,
  apiCall: suspend () -> T,
) = try {
  Result.success(apiCall())
} catch (e: IOException) {
  logger.e(e) { "$name - Network error" }

  Result.failure(Error.Network)
} catch (e: ResponseException) {
  logger.e(e) { "$name - HTTP error" }

  Result.failure(e.toHttpError())
} catch (e: UnresolvedAddressException) {
  logger.e(e) { "$name - Address resolution error" }

  Result.failure(Error.Network)
}
