package io.openbeta.navigation

import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.get
import androidx.navigation3.runtime.metadata
import androidx.navigation3.scene.Scene

private object NavKeyMetadataKey : NavMetadataKey<NavKey>

/**
 * @return metadata identifying an entry by its [navKey].
 */
fun navKeyMetadata(navKey: NavKey): Map<String, Any> = metadata {
  put(key = NavKeyMetadataKey, value = navKey)
}

/**
 * [NavKey] of this entry, or null if it has no [navKeyMetadata].
 */
val NavEntry<*>.navKey: NavKey?
  get() = metadata.get(NavKeyMetadataKey)

/**
 * [NavKey] displayed by this scene, or null if its entry has no [navKeyMetadata].
 */
val Scene<*>.navKey: NavKey?
  get() = entries.lastOrNull()?.navKey
