package com.roy.ngong.data

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json
import kotlin.time.Instant

// This class converts a List of Strings to a JSON String and back.
// (kotlinx.serialization writes the same JSON array format Gson did, e.g. ["a","b"],
// so lists already saved on a phone still read back correctly.)
class ListConverter {
    @TypeConverter
    fun fromString(value: String): List<String> {
        return Json.decodeFromString(value)
    }

    @TypeConverter
    fun fromList(list: List<String>): String {
        return Json.encodeToString(list)
    }
}

// This class converts a date (Instant) to a Long (milliseconds timestamp) and back.
// The database column stays a Long, exactly as before, so no migration is needed.
class DateConverter {
    @TypeConverter
    fun toTimestamp(date: Instant?): Long? {
        return date?.toEpochMilliseconds()
    }

    @TypeConverter
    fun fromTimestamp(timestamp: Long?): Instant? {
        return timestamp?.let { Instant.fromEpochMilliseconds(it) }
    }
}
