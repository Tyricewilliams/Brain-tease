package com.example.braintease.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.braintease.model.DailyWord
import com.example.braintease.model.GameResult
import com.example.braintease.model.Player
import com.example.braintease.model.Riddle

/** Version 2 added the riddles table. The migration keeps the data saved by version 1. */
private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `riddles` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`question` TEXT NOT NULL, `answer` TEXT NOT NULL)"
        )
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_riddles_question` ON `riddles` (`question`)")
    }
}

/** Version 3 added the daily word games. */
private val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `word_games` (`playerId` INTEGER NOT NULL, `day` INTEGER NOT NULL, " +
                "`guesses` TEXT NOT NULL, `completedAt` INTEGER, PRIMARY KEY(`playerId`, `day`), " +
                "FOREIGN KEY(`playerId`) REFERENCES `players`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
        )
    }
}

@Database(
    entities = [Player::class, GameResult::class, Riddle::class, DailyWord::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao
    abstract fun riddleDao(): RiddleDao
    abstract fun wordDao(): WordDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        /** Returns the single shared database, creating it on first use. */
        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "brain_tease.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build().also { instance = it }
            }
    }
}
