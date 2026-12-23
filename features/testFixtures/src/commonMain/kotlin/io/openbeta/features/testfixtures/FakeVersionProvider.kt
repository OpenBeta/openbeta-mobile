package io.openbeta.features.testfixtures

import io.openbeta.util.common.version.VersionProvider

/**
 * [VersionProvider] with a fixed [version].
 */
class FakeVersionProvider(
  override val version: String = "1.0.0",
) : VersionProvider
