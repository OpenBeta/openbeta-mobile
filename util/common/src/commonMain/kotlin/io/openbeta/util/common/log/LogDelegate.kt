package io.openbeta.util.common.log

import co.touchlab.kermit.Logger
import kotlin.reflect.KProperty

/**
 * Delegate for getting a [Logger] instance with the class name as the tag
 */
class LogDelegate<T : Any> {

  private var logger: Logger? = null

  operator fun getValue(
    thisRef: T,
    property: KProperty<*>,
  ) = logger ?: Logger.withTag(thisRef::class.simpleName ?: "")
    .also { logger = it }
}

val <T : Any> T.log: Logger by LogDelegate<T>()
