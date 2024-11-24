package io.openbeta.util.common.version

import platform.Foundation.NSBundle

internal class IosVersionProvider : VersionProvider {

  override val version = NSBundle.mainBundle.infoDictionary?.get("CFBundleShortVersionString") as String
}
