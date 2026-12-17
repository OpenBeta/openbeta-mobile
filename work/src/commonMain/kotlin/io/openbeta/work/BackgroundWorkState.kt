package io.openbeta.work

/**
 * State of the work of a [BackgroundWorkRequest].
 */
@Suppress("detekt:UndocumentedPublicProperty")
enum class BackgroundWorkState {
  Pending,
  Running,
  Succeeded,
  Failed,
}
