package io.openbeta.util.common.log

import co.touchlab.kermit.Logger
import kotlin.reflect.KProperty

/**
 * Delegate for getting a [Logger] instance with the class name as the tag.
 */
class LogDelegate<T : Any> {

  private val loggerMap = mutableMapOf<String, Logger>()

  operator fun getValue(
    thisRef: T,
    property: KProperty<*>,
  ): Logger {
    val className = thisRef::class.simpleName.orEmpty()
    return loggerMap.getOrPut(className) { Logger.withTag(className) }
  }
}

val <T : Any> T.log: Logger by LogDelegate<T>()
