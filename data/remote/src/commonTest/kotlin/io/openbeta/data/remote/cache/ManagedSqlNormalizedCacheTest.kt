package io.openbeta.data.remote.cache

import com.apollographql.cache.normalized.api.CacheHeaders
import com.apollographql.cache.normalized.api.CacheKey
import com.apollographql.cache.normalized.api.DefaultRecordMerger
import com.apollographql.cache.normalized.api.Record
import com.apollographql.cache.normalized.memory.MemoryCacheFactory
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private val record = Record(
  key = CacheKey("Area:area"),
  fields = mapOf("areaName" to "Area"),
)

private val memoryOnlyHeaders = CacheHeaders.builder()
  .addHeader(
    headerName = MEMORY_ONLY_WRITE_HEADER,
    headerValue = "true",
  )
  .build()

class ManagedSqlNormalizedCacheTest {

  private val cache = ManagedSqlNormalizedCacheFactory(MemoryCacheFactory()).create()

  @Test
  fun recordsAreStored() = runTest {
    cache.merge(
      record = record,
      cacheHeaders = CacheHeaders.NONE,
      recordMerger = DefaultRecordMerger,
    )

    assertEquals(record.fields, loadRecord()?.fields)
  }

  @Test
  fun memoryOnlyRecordIsNotStored() = runTest {
    val changedKeys = cache.merge(
      record = record,
      cacheHeaders = memoryOnlyHeaders,
      recordMerger = DefaultRecordMerger,
    )

    assertEquals(emptySet(), changedKeys)
    assertNull(loadRecord())
  }

  @Test
  fun memoryOnlyRecordsAreNotStored() = runTest {
    val changedKeys = cache.merge(
      records = listOf(record),
      cacheHeaders = memoryOnlyHeaders,
      recordMerger = DefaultRecordMerger,
    )

    assertEquals(emptySet(), changedKeys)
    assertNull(loadRecord())
  }

  private suspend fun loadRecord() = cache.loadRecord(
    key = record.key,
    cacheHeaders = CacheHeaders.NONE,
  )
}
