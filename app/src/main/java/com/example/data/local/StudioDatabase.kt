package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DesignEntity::class,
        CategoryEntity::class,
        RateCardItemEntity::class,
        ServiceEntity::class,
        ClientEntity::class,
        ProjectEntity::class,
        EnquiryEntity::class,
        StudioProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class StudioDatabase : RoomDatabase() {
    abstract fun studioDao(): StudioDao

    companion object {
        @Volatile
        private var INSTANCE: StudioDatabase? = null

        fun getInstance(context: Context): StudioDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudioDatabase::class.java,
                    "creative_empire_studios.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
