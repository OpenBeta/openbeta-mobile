package io.openbeta.shared

import MapLibre.MLNNetworkConfiguration
import kotlinx.cinterop.ExperimentalForeignApi

fun setUpMapLibre() {
  setUserAgent()
}

@OptIn(ExperimentalForeignApi::class)
private fun setUserAgent() = MLNNetworkConfiguration.sharedManager.sessionConfiguration
  .setHTTPAdditionalHeaders(mapOf("User-Agent" to "io.openbeta"))
