package com.yeditepe.lostandfound.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Main Room database for Yeditepe Lost & Found.
 * Uses a single-instance pattern for fast startup and thread-safe access.
 */
@Database(
    entities = [
        ItemEntity::class,
        ForumCommentEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LostAndFoundDatabase : RoomDatabase() {

    abstract fun itemDao(): ItemDao

    companion object {
        private const val DATABASE_NAME = "yeditepe_lost_and_found.db"

        @Volatile
        private var instance: LostAndFoundDatabase? = null

        fun getInstance(context: Context): LostAndFoundDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LostAndFoundDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
