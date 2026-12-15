package io.openbeta.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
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
 * Content displayed for a [NavKey] of type [T], with access to the back stack it is displayed in.
 */
typealias NavDestinationContent<T> = @Composable (navKey: T, backStack: NavBackStack<NavKey>) -> Unit

/**
 * Destination in the navigation graph identified by a [NavKey] of type [T].
 *
 * @param navKeyClass Class of the [NavKey] identifying this destination.
 * @param navKeySerializer Serializer of the [NavKey] identifying this destination.
 * @param transition Transition used when navigating to this destination.
 * @param popTransition Transition used when this destination is popped off the back stack.
 * @param additionalMetadata Additional metadata for entries of this destination, such as the scene they are
 * displayed in.
 * @param content Content displayed for this destination.
 */
class NavDestination<T : NavKey>(
  val navKeyClass: KClass<T>,
  private val navKeySerializer: KSerializer<T>,
  transition: NavTransitionSpec? = null,
  popTransition: NavTransitionSpec? = null,
  additionalMetadata: Map<String, Any> = emptyMap(),
  private val content: NavDestinationContent<T>,
) {

  /**
   * Metadata for entries of this destination.
   */
  val metadata: Map<String, Any> = additionalMetadata + metadata {
    transition?.let { put(key = NavDisplay.TransitionKey, value = it) }
    popTransition?.let { spec ->
      val predictivePopTransition: AnimatedContentTransitionScope<Scene<*>>.(Int) -> ContentTransform = { spec() }
      put(key = NavDisplay.PopTransitionKey, value = spec)
      put(key = NavDisplay.PredictivePopTransitionKey, value = predictivePopTransition)
    }
  }

  /**
   * Displays the content of this destination for [navKey].
   */
  @Composable
  fun Content(
    navKey: NavKey,
    backStack: NavBackStack<NavKey>,
  ) {
    @Suppress("UNCHECKED_CAST")
    content(navKey as T, backStack)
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
 * @param metadata Additional metadata for entries of [T], such as the scene they are displayed in.
 * @param content Content displayed for [T].
 */
inline fun <reified T : NavKey> Module.navDestination(
  noinline transition: NavTransitionSpec? = null,
  noinline popTransition: NavTransitionSpec? = null,
  metadata: Map<String, Any> = emptyMap(),
  noinline content: NavDestinationContent<T>,
) {
  single(qualifier = named<T>()) {
    NavDestination(
      navKeyClass = T::class,
      navKeySerializer = serializer<T>(),
      transition = transition,
      popTransition = popTransition,
      additionalMetadata = metadata,
      content = content,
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
