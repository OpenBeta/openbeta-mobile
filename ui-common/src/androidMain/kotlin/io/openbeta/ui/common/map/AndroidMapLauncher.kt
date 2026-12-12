package io.openbeta.ui.common.map

import android.content.Intent.URI_ALLOW_UNSAFE
import android.content.Intent.parseUri
import com.github.michaelbull.result.onErr
import io.openbeta.data.location.Location
import io.openbeta.ui.common.intent.IntentLauncher
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr

internal class AndroidMapLauncher(
  private val intentLauncher: IntentLauncher,
) : MapLauncher {

  override fun openMap(
    location: Location,
    name: String,
  ): ErrorOr<Unit> {
    log.i { "Opening map at $name $location" }

    val intent = parseUri(
      "geo:0,0?q=${location.latitude},${location.longitude}($name)",
      URI_ALLOW_UNSAFE,
    )
    return intentLauncher.launchIntent(intent)
      .onErr { log.e { "Failed to open map at $name $location" } }
  }
}
