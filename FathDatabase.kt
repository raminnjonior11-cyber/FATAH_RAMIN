package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MissionProgressEntity::class,
        SavedBlueprintEntity::class,
        PlayerProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FathDatabase : RoomDatabase() {
    abstract fun fathDao(): FathDao

    companion object {
        @Volatile
        private var INSTANCE: FathDatabase? = null

        fun getInstance(context: Context): FathDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FathDatabase::class.java,
                    "fath_space_lab.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
