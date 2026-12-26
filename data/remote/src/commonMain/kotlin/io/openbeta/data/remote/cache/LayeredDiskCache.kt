package io.openbeta.data.remote.cache

import coil3.disk.DiskCache

/**
 * [DiskCache] that reads from [readOnly] first and then from [writable]. Everything else, including writing, removing
 * and clearing, only affects [writable].
 */
internal class LayeredDiskCache(
  private val readOnly: DiskCache,
  private val writable: DiskCache,
) : DiskCache by writable {

  @Suppress("detekt:MissingUseCall") // The caller closes the snapshot
  override fun openSnapshot(key: String) = readOnly.openSnapshot(key) ?: writable.openSnapshot(key)
}
