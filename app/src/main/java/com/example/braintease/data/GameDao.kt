package com.example.braintease.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.braintease.model.GameResult
import com.example.braintease.model.GameType
import com.example.braintease.model.Player
import com.example.braintease.model.PlayerStats
import kotlinx.coroutines.flow.Flow

/** DAO = Data Access Object: every database operation the app is allowed to do. */
@Dao
interface GameDao {
    @Query("SELECT * FROM players ORDER BY name")
    fun players(): Flow<List<Player>>

    /** Returns the new id, or -1 if the name is already taken. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addPlayer(player: Player): Long

    @Delete
    suspend fun deletePlayer(player: Player)

    @Insert
    suspend fun addResult(result: GameResult)

    @Query(
        """
        SELECT COUNT(*) AS total,
               COALESCE(SUM(type = 'COLOR'), 0) AS colorWins,
               COALESCE(SUM(type = 'RIDDLE'), 0) AS riddleWins
        FROM game_results
        WHERE playerId = :playerId
        """
    )
    fun stats(playerId: Long): Flow<PlayerStats>
}
