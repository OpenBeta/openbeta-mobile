package io.openbeta.features.search

import io.openbeta.data.featureflag.FeatureFlagRepository
import io.openbeta.data.search.SearchHistoryRepository
import io.openbeta.data.search.SearchService
import io.openbeta.network.NetworkMonitor
import org.koin.dsl.module

internal val searchModule = module {
  factory<SearchUiModel> { parameters ->
    SearchUiModel(
      navigator = parameters.get<SearchNavigator>(),
      searchService = get<SearchService>(),
      searchHistoryRepository = get<SearchHistoryRepository>(),
      networkMonitor = get<NetworkMonitor>(),
      featureFlagRepository = get<FeatureFlagRepository>(),
    )
  }
}
