package com.roy.ngong.data

import androidx.room.Room
import androidx.room.RoomDatabase
import com.roy.ngong.platform.AndroidPlatform

// Same file name and location as before the multiplatform move, so pending logs
// already saved on a phone are still there after the update.
internal actual fun platformDatabaseBuilder(): RoomDatabase.Builder<AppDatabase> =
    Room.databaseBuilder<AppDatabase>(
        context = AndroidPlatform.appContext,
        name = AppDatabase.DATABASE_NAME
    )
