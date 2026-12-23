package io.openbeta.data.remote.cache

import com.apollographql.apollo.ApolloCall
import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.Query
import com.apollographql.cache.normalized.FetchPolicy.CacheOnly
import com.apollographql.cache.normalized.fetchPolicy
import kotlinx.coroutines.flow.Flow

private const val CACHE_CURSOR_PREFIX = "MediaWithTags:"

/**
 * Flow of responses to this query for the page of media after the cursor [after]. The server does not know the cursors
 * created by [EntityRootCacheResolver], so the pages after them are only read from the cache.
 */
internal fun <D : Query.Data> ApolloCall<D>.mediaPage(after: String?): Flow<ApolloResponse<D>> =
  if (after?.startsWith(CACHE_CURSOR_PREFIX) == true) {
    fetchPolicy(CacheOnly).toFlow()
  } else {
    cacheAndNetwork()
  }
