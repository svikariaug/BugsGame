package com.example.bugsgame.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.bugsgame.data.dao.PlayerDao
import com.example.bugsgame.data.dao.ScoreDao
import com.example.bugsgame.data.entity.PlayerEntity
import com.example.bugsgame.data.entity.ScoreEntity

@Database(
    entities = [PlayerEntity::class, ScoreEntity::class],
    version = 2, // <-- ИЗМЕНЕНО С 1 НА 2
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun playerDao(): PlayerDao
    abstract fun scoreDao(): ScoreDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "bugs_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}