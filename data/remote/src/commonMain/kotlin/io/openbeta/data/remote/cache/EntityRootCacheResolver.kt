package io.openbeta.data.remote.cache

import com.apollographql.apollo.api.CompiledField
import com.apollographql.apollo.api.Executable
import com.apollographql.apollo.cache.normalized.api.CacheKey
import com.apollographql.apollo.cache.normalized.api.CacheResolver
import com.apollographql.apollo.cache.normalized.api.FieldPolicyCacheResolver

/**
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

    return FieldPolicyCacheResolver.resolveField(
      field = field,
      variables = variables,
      parent = parent,
      parentId = parentId,
    )
  }
}
