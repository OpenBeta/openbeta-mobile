package io.openbeta.data.local.db

import androidx.room.TypeConverter

internal class CommonTypeConverters {

  @TypeConverter
  fun listToString(list: List<String>): String = list.joinToString(",")

  @TypeConverter
  fun stringToList(string: String): List<String> = if (string.isEmpty()) emptyList() else string.split(',')

  @TypeConverter
  fun stringIntMapToString(map: Map<String, Int>) = map.entries.joinToString(
    separator = ",",
  ) { "${it.key}=${it.value}" }

  @TypeConverter
  fun stringToIntStringMap(string: String) = string.split(",")
    .filter { it.isNotEmpty() }
    .associate { item ->
      val (left, right) = item.split("=")
      left to right.toInt()
    }
}
