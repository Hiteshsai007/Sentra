package com.sentra.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.sentra.app.data.local.dao.EventDao
import com.sentra.app.data.local.entity.CapturedEventEntity
import com.sentra.app.data.local.entity.CapturedPhotoEntity

@Database(
    entities = [
        CapturedEventEntity::class,
        CapturedPhotoEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SentraDatabase : RoomDatabase() {

    abstract fun eventDao(): EventDao

    companion object {
        fun create(context: Context): SentraDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                SentraDatabase::class.java,
                "sentra.db"
            ).build()
        }
    }
}
