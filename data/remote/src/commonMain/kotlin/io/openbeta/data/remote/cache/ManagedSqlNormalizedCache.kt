
package io.openbeta.data.remote.cache

import com.apollographql.apollo.api.MutableExecutionOptions
import com.apollographql.cache.normalized.api.CacheHeaders
import com.apollographql.cache.normalized.api.CacheKey
import com.apollographql.cache.normalized.api.NormalizedCache
import com.apollographql.cache.normalized.api.NormalizedCacheFactory
import com.apollographql.cache.normalized.api.Record
import com.apollographql.cache.normalized.api.RecordMerger
import com.apollographql.cache.normalized.cacheHeaders

/**
 * Request cache header used to skip disk writes while preserving memory writes.
 */
internal const val MEMORY_ONLY_WRITE_HEADER = "x-openbeta-memory-only-write"

/**
 * Cache headers with [MEMORY_ONLY_WRITE_HEADER].
 */
internal val memoryOnlyWriteHeaders = CacheHeaders.builder()
  .addHeader(
    headerName = MEMORY_ONLY_WRITE_HEADER,
    headerValue = "true",
  )
  .build()

/**
 * Adds [MEMORY_ONLY_WRITE_HEADER] to request cache headers when enabled.
 */
internal fun <T> MutableExecutionOptions<T>.doNotWriteToDisk(): T {
  cacheHeaders(memoryOnlyWriteHeaders)

  @Suppress("UNCHECKED_CAST")
  return this as T
}

/**
 * A managed wrapper around the SQL normalized cache factory.
 *
 * The resulting cache can enforce per-request write policies while still
 * delegating reads and storage behavior to the underlying SQL cache.
 */
internal class ManagedSqlNormalizedCacheFactory(
  private val delegate: NormalizedCacheFactory,
) : NormalizedCacheFactory() {

  override fun create(): NormalizedCache = ManagedSqlNormalizedCache(
    delegate = delegate.create(),
  )
}

/**
 * A managed SQL-backed normalized cache.
 *
 * This cache inspects request cache headers and can alter write behavior before
 * delegating to the underlying SQL cache implementation.
 */
internal class ManagedSqlNormalizedCache(
  private val delegate: NormalizedCache,
) : NormalizedCache {

  override suspend fun loadRecord(
    key: CacheKey,
    cacheHeaders: CacheHeaders,
  ) = delegate.loadRecord(
    key = key,
    cacheHeaders = cacheHeaders,
  )

  override suspend fun loadRecords(
    keys: Collection<CacheKey>,
    cacheHeaders: CacheHeaders,
  ) = delegate.loadRecords(
    keys = keys,
    cacheHeaders = cacheHeaders,
  )

  @Suppress("detekt:SuspendFunWithFlowReturnType") // I don't own this interface
  override suspend fun loadAllRecords(batchSize: Int) = delegate.loadAllRecords(batchSize = batchSize)

  override suspend fun merge(
    record: Record,
    cacheHeaders: CacheHeaders,
    recordMerger: RecordMerger,
  ): Set<String> {
    if (cacheHeaders.hasHeader(MEMORY_ONLY_WRITE_HEADER)) return emptySet()

    return delegate.merge(
      record = record,
      cacheHeaders = cacheHeaders,
      recordMerger = recordMerger,
    )
  }

  override suspend fun merge(
    records: Collection<Record>,
    cacheHeaders: CacheHeaders,
    recordMerger: RecordMerger,
  ): Set<String> {
    if (cacheHeaders.hasHeader(MEMORY_ONLY_WRITE_HEADER)) return emptySet()

    return delegate.merge(
      records = records,
      cacheHeaders = cacheHeaders,
      recordMerger = recordMerger,
    )
  }

  override suspend fun clearAll() = delegate.clearAll()

  override suspend fun remove(
    cacheKey: CacheKey,
    cascade: Boolean,
  ) = delegate.remove(
    cacheKey = cacheKey,
    cascade = cascade,
  )

  override suspend fun remove(
    cacheKeys: Collection<CacheKey>,
    cascade: Boolean,
  ) = delegate.remove(
    cacheKeys = cacheKeys,
    cascade = cascade,
  )

  override suspend fun dump() = delegate.dump()

  override suspend fun close() = delegate.close()

  override suspend fun size() = delegate.size()

  override suspend fun trim(
    maxSizeBytes: Long,
    trimFactor: Float,
  ) = delegate.trim(
    maxSizeBytes = maxSizeBytes,
    trimFactor = trimFactor,
  )

  override fun sizeOfRecord(record: Record) = delegate.sizeOfRecord(record)
}
