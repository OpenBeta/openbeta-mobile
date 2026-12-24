package io.openbeta.features.testfixtures

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.location.Location
import io.openbeta.ui.common.map.MapLauncher
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr

/**
 * [MapLauncher] that records opened locations.
 */
class FakeMapLauncher : MapLauncher {

  /**
   * Locations that were opened, oldest first.
   */
  val openedLocations = mutableListOf<Location>()

  /**
   * Error returned instead of opening a map while set.
   */
  var error: Error? = null

  override fun openMap(
    location: Location,
    name: String,
  ): ErrorOr<Unit> {
    error?.let { return Err(it) }
    openedLocations += location
    return Ok(Unit)
  }
}
