package io.openbeta.shared

import io.openbeta.deeplink.DeeplinkHandler
import io.openbeta.deeplink.toDeeplink
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import platform.Foundation.NSURL

private object DeeplinkHelper : KoinComponent {
  val deeplinkHandler: DeeplinkHandler by inject()
  val scope = MainScope()
}

/**
 * Parses [url] as a [io.openbeta.deeplink.Deeplink] and navigates to it. Does nothing if [url] is not a deeplink.
 */
fun handleDeeplink(url: NSURL) {
  val deeplink = url.toDeeplink() ?: return
  DeeplinkHelper.scope.launch { DeeplinkHelper.deeplinkHandler.handleDeeplink(deeplink) }
}
