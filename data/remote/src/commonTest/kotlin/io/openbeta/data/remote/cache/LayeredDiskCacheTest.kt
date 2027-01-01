package io.openbeta.data.remote.cache

import coil3.disk.DiskCache
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LayeredDiskCacheTest {

  private val readOnly = FakeDiskCache("read-only")
  private val writable = FakeDiskCache("writable")
  private val cache = LayeredDiskCache(
    readOnly = readOnly,
    writable = writable,
  )

  @Test
  fun readOnlyCacheIsReadFirst() {
    readOnly.keys += "key"
    writable.keys += "key"

    assertEquals("read-only/key".toPath(), cache.openSnapshot("key")?.data)
  }

  @Test
  fun writableCacheIsReadSecond() {
    writable.keys += "key"

    assertEquals("writable/key".toPath(), cache.openSnapshot("key")?.data)
  }

  @Test
  fun resizedImageIsReadFromWritableCache() {
    readOnly.keys += "image.jpg"
    writable.keys += "image.jpg?w=1200"

    assertEquals("writable/image.jpg?w=1200".toPath(), cache.openSnapshot("image.jpg?w=1200")?.data)
  }

  @Test
  fun missingResizedImageFallsBackToOriginalInReadOnlyCache() {
    readOnly.keys += "image.jpg"

    assertEquals("read-only/image.jpg".toPath(), cache.openSnapshot("image.jpg?w=1200")?.data)
  }

  @Test
  fun unknownKeyIsNotFound() {
    assertNull(cache.openSnapshot("key"))
  }

  @Test
  fun removingAKeyKeepsItInReadOnlyCache() {
    readOnly.keys += "key"
    writable.keys += "key"

    cache.remove("key")

    assertEquals(setOf("key"), readOnly.keys)
    assertEquals(emptySet(), writable.keys)
  }
}

private class FakeDiskCache(name: String) : DiskCache {

  val keys = mutableSetOf<String>()

  override val size = 0L
  override val maxSize = 0L
  override val directory = name.toPath()
  override val fileSystem: FileSystem
    get() = error("Not used")

  override fun openSnapshot(key: String) = if (key in keys) FakeSnapshot(directory / key) else null

  override fun openEditor(key: String): DiskCache.Editor? = null

  override fun remove(key: String) = keys.remove(key)

  override fun clear() = keys.clear()

  override fun shutdown() = Unit
}

private class FakeSnapshot(override val data: Path) : DiskCache.Snapshot {

  override val metadata = data

  override fun close() = Unit

  override fun closeAndOpenEditor(): DiskCache.Editor? = null
}
