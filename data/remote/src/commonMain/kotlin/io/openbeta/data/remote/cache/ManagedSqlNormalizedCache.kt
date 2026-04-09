package io.openbeta.data.remote.cache

import com.apollographql.apollo.api.MutableExecutionOptions
import com.apollographql.apollo.cache.normalized.api.CacheHeaders
import com.apollographql.apollo.cache.normalized.api.CacheKey
import com.apollographql.apollo.cache.normalized.api.NormalizedCache
import com.apollographql.apollo.cache.normalized.api.NormalizedCacheFactory
import com.apollographql.apollo.cache.normalized.api.Record
import com.apollographql.apollo.cache.normalized.cacheHeaders
import com.apollographql.apollo.cache.normalized.sql.SqlNormalizedCacheFactory

/**
 * Request cache header used to skip disk writes while preserving memory writes.
 */
internal const val MEMORY_ONLY_WRITE_HEADER = "x-openbeta-memory-only-write"

/**
 * Adds [MEMORY_ONLY_WRITE_HEADER] to request cache headers when enabled.
 */
internal fun <T> MutableExecutionOptions<T>.doNotWriteToDisk(): T {
  cacheHeaders(
    cacheHeaders = CacheHeaders.builder()
      .addHeader(
        headerName = MEMORY_ONLY_WRITE_HEADER,
        headerValue = "true",
      )
      .build(),
  )

  @Suppress("UNCHECKED_CAST")
  return this as T
}

/**
 * A managed wrapper around the SQL normalized cache factory.
 *
 * The resulting cache can enforce per-request write policies while still
 * delegating reads and storage behavior to Apollo's SQL cache.
 */
internal class ManagedSqlNormalizedCacheFactory(
  private val delegate: SqlNormalizedCacheFactory,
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
) : NormalizedCache() {

  override fun loadRecord(
    key: String,
    cacheHeaders: CacheHeaders,
  ) = delegate.loadRecord(
    key = key,
    cacheHeaders = cacheHeaders,
  )

  override fun loadRecords(
    keys: Collection<String>,
    cacheHeaders: CacheHeaders,
  ) = delegate.loadRecords(
    keys = keys,
    cacheHeaders = cacheHeaders,
  )

  override fun merge(
    record: Record,
    cacheHeaders: CacheHeaders,
  ): Set<String> {
    if (cacheHeaders.hasHeader(MEMORY_ONLY_WRITE_HEADER)) return emptySet()

    return delegate.merge(
      record = record,
      cacheHeaders = cacheHeaders,
    )
  }

  override fun merge(
    records: Collection<Record>,
    cacheHeaders: CacheHeaders,
  ): Set<String> {
    if (cacheHeaders.hasHeader(MEMORY_ONLY_WRITE_HEADER)) return emptySet()

    return delegate.merge(
      records = records,
      cacheHeaders = cacheHeaders,
    )
  }

  override fun clearAll() = delegate.clearAll()

  override fun remove(
    cacheKey: CacheKey,
    cascade: Boolean,
  ) = delegate.remove(
    cacheKey = cacheKey,
    cascade = cascade,
  )

  override fun remove(pattern: String) = delegate.remove(pattern)

  override fun dump() = delegate.dump()
}
