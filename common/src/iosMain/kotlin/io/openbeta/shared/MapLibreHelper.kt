package io.openbeta.shared

import MapLibre.MLNNetworkConfiguration
import kotlinx.cinterop.ExperimentalForeignApi

/**
 * Configures MapLibre.
 */
fun setUpMapLibre() {
  setUserAgent()
}

@OptIn(ExperimentalForeignApi::class)
private fun setUserAgent() = MLNNetworkConfiguration.sharedManager.sessionConfiguration
  .setHTTPAdditionalHeaders(mapOf("User-Agent" to "io.openbeta"))
