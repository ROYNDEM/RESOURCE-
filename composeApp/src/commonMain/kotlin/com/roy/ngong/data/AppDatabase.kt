package com.roy.ngong.data

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters

@Database(entities = [ClassSessionLog::class], version = 1, exportSchema = false)
@TypeConverters(ListConverter::class, DateConverter::class)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun pendingLogDao(): PendingLogDao

    companion object {
        // The database file name. Unchanged, so existing pending logs on a phone are kept.
        const val DATABASE_NAME = "app_database"

        private var INSTANCE: AppDatabase? = null

        fun getDatabase(): AppDatabase {
            // Return the existing instance if it's not null, otherwise create the database.
            return INSTANCE ?: platformDatabaseBuilder().build().also { INSTANCE = it }
        }
    }
}

// Room generates the actual implementation of this for each platform.
@Suppress("NO_ACTUAL_FOR_EXPECT", "KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}

/** Where the database file lives differs between Android and iOS; see androidMain / iosMain. */
internal expect fun platformDatabaseBuilder(): RoomDatabase.Builder<AppDatabase>
