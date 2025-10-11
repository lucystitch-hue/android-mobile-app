package com.imt.test.data.database.models

import androidx.room.Entity
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

@Entity(primaryKeys = ["date", "place"])
data class CurrentRaceEntity(
    val date: String,
    val place: String,
    val coller: String,
    @field:TypeConverters(ListRaceTypeConverter::class)
    val races: List<Race>
)

data class Race(
    val no: String?,
    val name: String?,
    val mark: String? = null,
    val starttime: String?,
    val cource: String?,
    val distance: String?,
    val count: String?,
    val result: Boolean?,
    val odds: Boolean?,
    val video: Boolean?,
    val resultUrl: String? = null,
    val oddsUrl: String? = null,
    val linkUrl: String? = null,
    val videoUrl: String? = null
)

class ListRaceTypeConverter {
    @TypeConverter
    fun fromList(list: List<Race?>?): String {
        val gson = Gson()
        return gson.toJson(list)
    }

    @TypeConverter
    fun toList(value: String?): List<Race> {
        val listType = object :
            TypeToken<ArrayList<Race?>?>() {}.type
        return Gson().fromJson(value, listType)
    }

}
