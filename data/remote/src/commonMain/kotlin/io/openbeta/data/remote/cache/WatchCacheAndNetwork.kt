package io.openbeta.data.remote.cache

import com.apollographql.apollo.ApolloCall
import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.Query
import com.apollographql.apollo.exception.CacheMissException
import com.apollographql.cache.normalized.FetchPolicy.CacheAndNetwork
import com.apollographql.cache.normalized.fetchPolicy
import com.apollographql.cache.normalized.watch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow

/**
 * Flow of responses to this query, served from the cache and then refreshed from the network.
 *
 * Cache misses are skipped, and errors after a successful response are skipped so cached data stays available offline.
 */
internal fun <D : Query.Data> ApolloCall<D>.watchCacheAndNetwork(): Flow<ApolloResponse<D>> =
  fetchPolicy(CacheAndNetwork)
    .watch()
    .filter { response -> response.exception !is CacheMissException }
    .dropErrorsAfterSuccess()

/**
 * Flow of the response to this query from the cache, followed by the response from the network.
 *
 * Cache misses are skipped, and errors after a successful response are skipped so cached data stays available offline.
 */
internal fun <D : Query.Data> ApolloCall<D>.cacheAndNetwork(): Flow<ApolloResponse<D>> = fetchPolicy(CacheAndNetwork)
  .toFlow()
  .filter { response -> response.exception !is CacheMissException }
  .dropErrorsAfterSuccess()

/**
 * Flow of these responses without the errors that follow a successful response.
 */
internal fun <D : Query.Data> Flow<ApolloResponse<D>>.dropErrorsAfterSuccess() = flow {
  var succeeded = false
  collect { response ->
    if (response.exception == null) {
      succeeded = true
      emit(response)
    } else if (!succeeded) {
      emit(response)
    }
  }
}
