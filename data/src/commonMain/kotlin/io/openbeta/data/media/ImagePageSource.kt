package io.openbeta.data.media

import com.github.michaelbull.result.get
import io.openbeta.data.paging.Page
import io.openbeta.data.paging.PageSource
import io.openbeta.data.remote.fragment.MediaFragment
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal const val IMAGE_PAGE_SIZE = 10

internal class ImagePageSource(
  override val createdItems: Flow<Image>,
  private val coroutineContext: CoroutineContext,
  private val loadPage: suspend (after: String?) -> ErrorOr<Page<String, Image>>,
) : PageSource<String, Image> {

  override suspend fun load(key: String?) = withContext(coroutineContext) { loadPage(key) }

  override fun itemKey(item: Image) = item.id
}

internal fun imagePage(
  images: List<MediaFragment?>,
  lastCursor: String?,
  hasNextPage: Boolean,
  targetId: String,
) = Page(
  items = images.mapNotNull { image -> image?.toDomainModel(targetId = targetId) },
  nextKey = lastCursor.takeIf { hasNextPage },
)

internal fun Flow<ErrorOr<Image>>.imagesTaggedWith(targetId: String) = mapNotNull { result -> result.get() }
  .filter { image -> image.tags.any { tag -> tag.targetId == targetId } }
  .map { image -> image.copy(tags = image.tags.filterNot { tag -> tag.targetId == targetId }) }

internal fun Flow<ErrorOr<Image>>.imagesUploadedBy(userId: String) = mapNotNull { result -> result.get() }
  .filter { image -> image.userId == userId }
