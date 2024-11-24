package io.openbeta.version

import io.openbeta.BuildConfig
import io.openbeta.util.common.version.VersionProvider

internal class AndroidVersionProvider : VersionProvider {

  override val version: String = BuildConfig.VERSION_NAME
}
