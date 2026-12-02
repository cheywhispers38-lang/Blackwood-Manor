package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChapterProgressEntity::class,
        PlayerPreferencesEntity::class,
        PuzzleCheckpointEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MansionDatabase : RoomDatabase() {
    abstract fun mansionDao(): MansionDao

    companion object {
        @Volatile
        private var INSTANCE: MansionDatabase? = null

        fun getInstance(context: Context): MansionDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MansionDatabase::class.java,
                    "blackwood_manor.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
