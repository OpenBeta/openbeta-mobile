package io.openbeta.data.remote.search

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SearchResponse<T>(
  @SerialName("hits")
  val hits: List<Hit<T>>,
) {

  @Serializable
  data class Hit<T>(
    @SerialName("document")
    val document: T,
  )
}
