package io.openbeta.data.map

import kotlinx.collections.immutable.toImmutableList
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * This class parses [CragMapArea] objects from their json string representation. This is necessary because the json
 * strings that come from the map tile set have every value as a string, even array values. Standard parsing with
 * Kotlinx serialization would fail so we need to handle it specially here.
 */
class CragMapAreaParser(
  private val json: Json,
) {

  fun parseCragMapArea(jsonString: String): CragMapArea {
    val jsonObject = json.parseToJsonElement(jsonString).jsonObject

    val pathString = jsonObject.getStringValue("pathTokens")
    val path: List<String> = json.decodeFromString(pathString)
    val contentString = jsonObject.getStringValue("content")
    val content: CragMapArea.Content = json.decodeFromString(contentString)
    val climbsString = jsonObject.getStringValue("climbs")
    val climbs: List<CragMapArea.Climb> = json.decodeFromString(climbsString)

    return CragMapArea(
      id = jsonObject.getStringValue("id"),
      name = jsonObject.getStringValue("name"),
      path = path.toImmutableList(),
      description = content.description,
      climbs = climbs.toImmutableList(),
    )
  }

  private fun JsonObject.getStringValue(key: String) = getValue(key).jsonPrimitive.content
}
