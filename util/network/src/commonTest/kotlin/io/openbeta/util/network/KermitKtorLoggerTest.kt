package io.openbeta.util.network

import co.touchlab.kermit.LogWriter
import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity
import co.touchlab.kermit.loggerConfigInit
import kotlin.test.Test
import kotlin.test.assertEquals

private const val URL = "https://openbeta.io/api"
private const val REQUEST = "REQUEST: $URL\nMETHOD: GET"
private const val OK_RESPONSE = "RESPONSE: 200 OK\nMETHOD: GET\nFROM: $URL"
private const val REDIRECT_RESPONSE = "RESPONSE: 301 Moved Permanently\nMETHOD: GET\nFROM: $URL"
private const val CLIENT_ERROR_RESPONSE = "RESPONSE: 404 Not Found\nMETHOD: GET\nFROM: $URL"
private const val SERVER_ERROR_RESPONSE = "RESPONSE: 503 Service Unavailable\nMETHOD: GET\nFROM: $URL"
private const val TIMEOUT = "REQUEST $URL failed with exception: HttpRequestTimeoutException"

class KermitKtorLoggerTest {

  private val logWriter = RecordingLogWriter()
  private val kermitKtorLogger = KermitKtorLogger(
    logger = Logger(
      config = loggerConfigInit(logWriter),
      tag = "HttpClient",
    ),
  )

  @Test
  fun requestIsLoggedAtDebug() {
    kermitKtorLogger.log(REQUEST)

    assertEquals(listOf(Severity.Debug to REQUEST), logWriter.messages)
  }

  @Test
  fun successfulResponseIsLoggedAtDebug() {
    kermitKtorLogger.log(OK_RESPONSE)

    assertEquals(listOf(Severity.Debug to OK_RESPONSE), logWriter.messages)
  }

  @Test
  fun redirectResponseIsLoggedAtWarn() {
    kermitKtorLogger.log(REDIRECT_RESPONSE)

    assertEquals(listOf(Severity.Warn to REDIRECT_RESPONSE), logWriter.messages)
  }

  @Test
  fun clientErrorResponseIsLoggedAtError() {
    kermitKtorLogger.log(CLIENT_ERROR_RESPONSE)

    assertEquals(listOf(Severity.Error to CLIENT_ERROR_RESPONSE), logWriter.messages)
  }

  @Test
  fun serverErrorResponseIsLoggedAtError() {
    kermitKtorLogger.log(SERVER_ERROR_RESPONSE)

    assertEquals(listOf(Severity.Error to SERVER_ERROR_RESPONSE), logWriter.messages)
  }

  @Test
  fun exceptionIsLoggedAtError() {
    kermitKtorLogger.log(TIMEOUT)

    assertEquals(listOf(Severity.Error to TIMEOUT), logWriter.messages)
  }
}

private class RecordingLogWriter : LogWriter() {

  val messages = mutableListOf<Pair<Severity, String>>()

  override fun log(
    severity: Severity,
    message: String,
    tag: String,
    throwable: Throwable?,
  ) {
    messages += severity to message
  }
}
