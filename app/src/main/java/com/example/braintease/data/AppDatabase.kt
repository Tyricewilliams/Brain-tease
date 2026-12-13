package com.example.braintease.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.braintease.model.GameResult
import com.example.braintease.model.Player

/** If a table changes later, raise `version` and tell Room how to upgrade. */
@Database(entities = [Player::class, GameResult::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        /** Returns the single shared database, creating it on first use. */
        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "brain_tease.db"
                ).build().also { instance = it }
            }
    }
}
