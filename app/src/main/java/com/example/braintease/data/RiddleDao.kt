package com.example.braintease.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.braintease.model.Riddle

@Dao
interface RiddleDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)   // skip riddles we already have
    suspend fun insertAll(riddles: List<Riddle>)

    @Query("SELECT COUNT(*) FROM riddles")
    suspend fun count(): Int

    @Query(
        """
        SELECT COUNT(*) FROM riddles WHERE id NOT IN
          (SELECT riddleId FROM game_results WHERE playerId = :playerId AND riddleId IS NOT NULL)
        """
    )
    suspend fun unsolvedCount(playerId: Long): Int

    @Query(
        """
        SELECT * FROM riddles WHERE id NOT IN
          (SELECT riddleId FROM game_results WHERE playerId = :playerId AND riddleId IS NOT NULL)
        ORDER BY RANDOM() LIMIT 1
        """
    )
    suspend fun randomUnsolved(playerId: Long): Riddle?

    @Query("SELECT * FROM riddles ORDER BY RANDOM() LIMIT 1")
    suspend fun random(): Riddle

    @Query(
        """
        SELECT answer FROM riddles WHERE LOWER(answer) != LOWER(:correct)
        GROUP BY LOWER(answer) ORDER BY RANDOM() LIMIT 3
        """
    )
    suspend fun wrongAnswers(correct: String): List<String>
}
