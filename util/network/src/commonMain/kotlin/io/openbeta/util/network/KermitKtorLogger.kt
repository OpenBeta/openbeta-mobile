package io.openbeta.util.network

import co.touchlab.kermit.Logger
import io.ktor.client.plugins.logging.Logger as KtorLogger

/**
 * A Ktor Logger implementation that bridges to Kermit.
 * This allows Ktor HTTP logs to be sent to Crashlytics via Kermit's CrashlyticsLogWriter.
 *
 * Messages are logged at different severity levels based on content:
 * - ERROR: for status codes 4xx, 5xx, timeouts, and exceptions
 * - WARN: for status codes 3xx (redirects)
 * - DEBUG: for normal requests and responses
 */
class KermitKtorLogger(
  private val logger: Logger = Logger.withTag("HttpClient"),
) : KtorLogger {

  private val errorTags = setOf("exception", "error", "timeout", "response: 4", "response: 5")
  private val warnTags = setOf("response: 3")

  override fun log(message: String): Unit = when {
    errorTags.any { tag ->
      message.contains(
        other = tag,
        ignoreCase = true,
      )
    } -> logger.e { message }
    warnTags.any { tag ->
      message.contains(
        other = tag,
        ignoreCase = true,
      )
    } -> logger.w { message }
    else -> logger.d { message }
  }
}
