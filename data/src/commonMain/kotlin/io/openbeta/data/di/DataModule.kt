package io.openbeta.data.di

import io.openbeta.data.local.di.localDataModule
import io.openbeta.data.local.search.SearchHistoryDataSource
import io.openbeta.data.remote.di.remoteDataModule
import io.openbeta.data.remote.search.SearchDataSource
import io.openbeta.data.search.DefaultSearchHistoryRepository
import io.openbeta.data.search.DefaultSearchService
import io.openbeta.data.search.SearchHistoryRepository
import io.openbeta.data.search.SearchService
import io.openbeta.util.coroutines.di.IoContext
import org.koin.dsl.bind
import org.koin.dsl.module
import kotlin.coroutines.CoroutineContext

val dataModule = module {

  includes(
    localDataModule,
    remoteDataModule,
  )

  single {
    DefaultSearchService(
      searchDataSource = get<SearchDataSource>(),
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  } bind SearchService::class

  single {
    DefaultSearchHistoryRepository(
      dataSource = get<SearchHistoryDataSource>(),
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  } bind SearchHistoryRepository::class
}
