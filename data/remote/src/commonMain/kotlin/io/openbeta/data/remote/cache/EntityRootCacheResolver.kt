package io.openbeta.data.remote.cache

import com.apollographql.apollo.api.CompiledField
import com.apollographql.apollo.api.Executable
import com.apollographql.cache.normalized.api.CacheKey
import com.apollographql.cache.normalized.api.CacheResolver
import com.apollographql.cache.normalized.api.DefaultCacheResolver
import com.apollographql.cache.normalized.api.ResolverContext
import com.apollographql.cache.normalized.api.getFieldKey

private val fieldNameToEntityType = mapOf(
  "area" to "Area",
  "climb" to "Climb",
)

private val mediaPaginationTypenameByParent = mapOf(
  "Area" to "AreaMedia",
  "Climb" to "ClimbMedia",
)

// Areas downloaded before these fields were queried don't have them, and a cache miss would make those areas unreadable
// offline.
private val fieldsMissingFromOldDownloads = setOf("safety", "polygon", "rating")

@Suppress("detekt:ReturnCount", "detekt:StringLiteralDuplication")
internal class EntityRootCacheResolver : CacheResolver {

  override fun resolveField(context: ResolverContext): Any? {
    val field = context.field
    val variables = context.variables

    if (context.parentKey == CacheKey.QUERY_ROOT) {
      val uuid = field.argumentValue(
        name = "uuid",
        variables = variables,
      ).getOrNull() as? String

      val entityType = fieldNameToEntityType[field.name]
      if (!uuid.isNullOrBlank() && !entityType.isNullOrBlank()) {
        return CacheKey("$entityType:$uuid")
      }
    }

    if (field.name == "mediaPagination") {
      context.parent[context.getFieldKey()]?.let { return it }

      resolveMediaPagination(
        field = field,
        variables = variables,
        parent = context.parent,
      )?.let { return it }
    }

    if (field.name in fieldsMissingFromOldDownloads || context.isMediaDescription()) {
      return context.parent[context.getFieldKey()]
    }

    return DefaultCacheResolver.resolveField(context)
  }

  private fun ResolverContext.isMediaDescription() = parentType == "MediaWithTags" && field.name == "description"

  private fun resolveMediaPagination(
    field: CompiledField,
    variables: Executable.Variables,
    parent: Map<String, Any?>,
  ): Map<String, Any?>? {
    val parentTypename = parent["__typename"] as? String ?: return null
    val mediaPaginationTypename = mediaPaginationTypenameByParent[parentTypename] ?: return null

    @Suppress("UNCHECKED_CAST")
    val mediaRefs = parent["media"] as? List<CacheKey> ?: return null

    val input = field.argumentValue(
      name = "input",
      variables = variables,
    ).getOrNull() as? Map<*, *>

    val first = (input?.get("first") as? Number)?.toInt() ?: mediaRefs.size

    val areaUuid = parent["uuid"] as? String

    if (first <= 0) {
      return emptyMediaPagination(
        mediaPaginationTypename = mediaPaginationTypename,
        totalItems = mediaRefs.size,
        areaUuid = areaUuid?.takeIf { it.isNotBlank() },
      )
    }

    val after = input?.get("after") as? String

    val startIndex = after?.let { cursor ->
      val index = mediaRefs.indexOfFirst { it.matchesCursor(cursor) }
      if (index < 0) return null
      index + 1
    } ?: 0

    val endIndex = (startIndex + first)
      .coerceAtLeast(startIndex)
      .coerceAtMost(mediaRefs.size)

    val edges = mediaRefs.subList(fromIndex = startIndex, toIndex = endIndex)
      .map { mediaRef ->
        mapOf(
          "__typename" to "MediaEdge",
          "cursor" to mediaRef.key,
          "node" to mediaRef,
        )
      }

    return mapOf(
      "__typename" to mediaPaginationTypename,
      "areaUuid" to areaUuid,
      "mediaConnection" to mapOf(
        "__typename" to "MediaConnection",
        "edges" to edges,
        "pageInfo" to mapOf(
          "__typename" to "PageInfo",
          "totalItems" to mediaRefs.size,
          "hasNextPage" to (endIndex < mediaRefs.size),
        ),
      ),
    )
  }

  private fun emptyMediaPagination(
    mediaPaginationTypename: String,
    totalItems: Int = 0,
    areaUuid: String? = null,
  ): Map<String, Any?> = buildMap {
    put(key = "__typename", value = mediaPaginationTypename)
    areaUuid?.let { put(key = "areaUuid", value = it) }
    put(
      key = "mediaConnection",
      value = mapOf(
        "__typename" to "MediaConnection",
        "edges" to emptyList<Map<String, Any?>>(),
        "pageInfo" to mapOf(
          "__typename" to "PageInfo",
          "totalItems" to totalItems,
          "hasNextPage" to false,
        ),
      ),
    )
  }

  private fun CacheKey.matchesCursor(cursor: String): Boolean =
    key == cursor || key.substringAfter(':') == cursor.substringAfter('_')
}
