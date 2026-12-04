package io.openbeta.data.remote.cache

import com.apollographql.apollo.api.CompiledField
import com.apollographql.apollo.api.Executable
import com.apollographql.apollo.cache.normalized.api.CacheKey
import com.apollographql.apollo.cache.normalized.api.CacheResolver
import com.apollographql.apollo.cache.normalized.api.FieldPolicyCacheResolver

/*
 * Resolves selected root query lookups directly to normalized entity keys.
 *
 * This maps `Query.area(uuid)` and `Query.climb(uuid)` to entity records so
 * offline reads can succeed even when explicit root mappings are not present.
 */
private const val QUERY_ROOT_ID = "QUERY_ROOT"

private val fieldNameToEntityType = mapOf(
  "area" to "Area",
  "climb" to "Climb",
)

private val mediaPaginationTypenameByParent = mapOf(
  "Area" to "AreaMedia",
  "Climb" to "ClimbMedia",
)

@Suppress("detekt:ReturnCount", "detekt:StringLiteralDuplication")
internal class EntityRootCacheResolver : CacheResolver {

  override fun resolveField(
    field: CompiledField,
    variables: Executable.Variables,
    parent: Map<String, Any?>,
    parentId: String,
  ): Any? {
    if (parentId == QUERY_ROOT_ID) {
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
      val resolvedMediaPagination = resolveMediaPagination(
        field = field,
        variables = variables,
        parent = parent,
      )
      if (resolvedMediaPagination != null) return resolvedMediaPagination
    }

    return FieldPolicyCacheResolver.resolveField(
      field = field,
      variables = variables,
      parent = parent,
      parentId = parentId,
    )
  }

  private fun resolveMediaPagination(
    field: CompiledField,
    variables: Executable.Variables,
    parent: Map<String, Any?>,
  ): Map<String, Any?>? {
    val parentTypename = parent["__typename"] as? String ?: return null
    val mediaPaginationTypename = mediaPaginationTypenameByParent[parentTypename] ?: return null

    @Suppress("UNCHECKED_CAST")
    val mediaRefs = (parent["media"] as? List<CacheKey>).orEmpty()

    if (mediaRefs.isEmpty()) return null

    val first = field.argumentValue(
      name = "input.first",
      variables = variables,
    ).getOrNull() as? Int ?: mediaRefs.size

    val areaUuid = parent["uuid"] as? String

    if (first <= 0) {
      return emptyMediaPagination(
        mediaPaginationTypename = mediaPaginationTypename,
        totalItems = mediaRefs.size,
        areaUuid = areaUuid?.takeIf { it.isNotBlank() },
      )
    }

    val after = field.argumentValue(
      name = "input.after",
      variables = variables,
    ).getOrNull() as? String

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

  private fun CacheKey.matchesCursor(cursor: String): Boolean = key == cursor || key.substringAfter(':') == cursor
}
