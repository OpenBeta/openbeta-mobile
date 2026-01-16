package io.openbeta.data.user

import app.cash.paging.PagingSource
import io.openbeta.data.media.Image

interface UserImagePagingSourceFactory {

  fun createPagingSource(userId: String): PagingSource<String, Image>
}
