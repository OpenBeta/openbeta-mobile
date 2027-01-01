package io.openbeta.data.remote.cache

import coil3.disk.DiskCache

/**
 * [DiskCache] that reads from [readOnly] first and then from [writable]. If neither has a resized image, the original
 * is read from [readOnly], so that downloaded images are available in every size. Everything else, including writing,
 * removing and clearing, only affects [writable].
 */
internal class LayeredDiskCache(
  private val readOnly: DiskCache,
  private val writable: DiskCache,
) : DiskCache by writable {

  @Suppress("detekt:MissingUseCall") // The caller closes the snapshot
  override fun openSnapshot(key: String) = readOnly.openSnapshot(key)
    ?: writable.openSnapshot(key)
    ?: readOnly.openSnapshot(key.substringBefore('?'))
}
