package io.openbeta.data.remote

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.network.NetworkTransport
import com.apollographql.apollo.testing.QueueTestNetworkTransport
import com.apollographql.cache.normalized.FetchPolicy.NetworkFirst
import com.apollographql.cache.normalized.api.TypePolicyCacheKeyGenerator
import com.apollographql.cache.normalized.fetchPolicy
import com.apollographql.cache.normalized.memory.MemoryCacheFactory
import com.apollographql.cache.normalized.normalizedCache
import io.openbeta.data.remote.cache.Cache
import io.openbeta.data.remote.cache.EntityRootCacheResolver

internal fun testApolloClient(networkTransport: NetworkTransport = QueueTestNetworkTransport()) = ApolloClient.Builder()
  .networkTransport(networkTransport)
  .normalizedCache(
    normalizedCacheFactory = MemoryCacheFactory(),
    cacheKeyGenerator = TypePolicyCacheKeyGenerator(typePolicies = Cache.typePolicies),
    cacheResolver = EntityRootCacheResolver(),
  )
  .fetchPolicy(NetworkFirst)
  .build()
