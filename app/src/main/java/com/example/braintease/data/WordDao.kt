package com.example.braintease.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.braintease.model.DailyWord
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {
    @Query("SELECT * FROM word_games WHERE playerId = :playerId AND day = :day")
    suspend fun find(playerId: Long, day: Long): DailyWord?

    @Query(
        "SELECT * FROM word_games WHERE playerId = :playerId AND completedAt IS NOT NULL " +
            "ORDER BY completedAt DESC LIMIT 1"
    )
    suspend fun lastCompleted(playerId: Long): DailyWord?

    /** A Flow, so the map updates by itself when today's word is finished. */
    @Query("SELECT MAX(completedAt) FROM word_games WHERE playerId = :playerId")
    fun lastCompletedAt(playerId: Long): Flow<Long?>

    /** Upsert = insert the row, or update it if it is already there. */
    @Upsert
    suspend fun save(game: DailyWord)
}
