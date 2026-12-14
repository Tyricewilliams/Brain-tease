package com.example.braintease.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class GameType { COLOR, RIDDLE, WORD }

/** One row = one challenge a player finished. This is the save data. */
@Entity(
    tableName = "game_results",
    foreignKeys = [ForeignKey(
        entity = Player::class,
        parentColumns = ["id"],
        childColumns = ["playerId"],
        onDelete = ForeignKey.CASCADE   // deleting a player deletes their results
    )],
    indices = [Index("playerId")]
)
data class GameResult(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val playerId: Long,
    val type: GameType,
    val level: Int,
    val tries: Int,
    val riddleId: Long? = null,   // only set for riddle wins, so solved riddles don't repeat
    val completedAt: Long = System.currentTimeMillis()
)
