package io.openbeta.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.metadata
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.KSerializer
import kotlinx.serialization.modules.PolymorphicModuleBuilder
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.serializer
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import kotlin.reflect.KClass

/**
 * Transition between the scene being navigated from and the scene being navigated to.
 */
typealias NavTransitionSpec = AnimatedContentTransitionScope<Scene<*>>.() -> ContentTransform

/**
 * Destination in the navigation graph identified by a [NavKey] of type [T].
 *
 * @param navKeyClass Class of the [NavKey] identifying this destination.
 * @param navKeySerializer Serializer of the [NavKey] identifying this destination.
 * @param transition Transition used when navigating to this destination.
 * @param popTransition Transition used when this destination is popped off the back stack.
 */
class NavDestination<T : NavKey>(
  val navKeyClass: KClass<T>,
  private val navKeySerializer: KSerializer<T>,
  transition: NavTransitionSpec? = null,
  popTransition: NavTransitionSpec? = null,
) {

  /**
   * Metadata for entries of this destination.
   */
  val metadata: Map<String, Any> = metadata {
    transition?.let { put(key = NavDisplay.TransitionKey, value = it) }
    popTransition?.let { spec ->
      val predictivePopTransition: AnimatedContentTransitionScope<Scene<*>>.(Int) -> ContentTransform = { spec() }
      put(key = NavDisplay.PopTransitionKey, value = spec)
      put(key = NavDisplay.PredictivePopTransitionKey, value = predictivePopTransition)
    }
  }

  /**
   * Registers the serializer for [T] with [builder].
   */
  fun registerSerializer(builder: PolymorphicModuleBuilder<NavKey>) {
    builder.subclass(subclass = navKeyClass, serializer = navKeySerializer)
  }
}

/**
 * Declares a [NavDestination] for [T] in this module.
 *
 * @param transition Transition used when navigating to [T].
 * @param popTransition Transition used when [T] is popped off the back stack.
 */
inline fun <reified T : NavKey> Module.navDestination(
  noinline transition: NavTransitionSpec? = null,
  noinline popTransition: NavTransitionSpec? = null,
) {
  single(qualifier = named<T>()) {
    NavDestination(
      navKeyClass = T::class,
      navKeySerializer = serializer<T>(),
      transition = transition,
      popTransition = popTransition,
    )
  }
}

/**
 * @return a [SerializersModule] that can serialize the [NavKey]s of [destinations].
 */
fun navKeySerializersModule(destinations: List<NavDestination<*>>): SerializersModule = SerializersModule {
  polymorphic(NavKey::class) {
    destinations.forEach { it.registerSerializer(this) }
  }
}
