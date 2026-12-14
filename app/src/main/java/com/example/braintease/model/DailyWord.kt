package com.example.braintease.model

import androidx.room.Entity
import androidx.room.ForeignKey

/** One player's daily word. Saved after every guess, so closing the app gives no extra tries. */
@Entity(
    tableName = "word_games",
    primaryKeys = ["playerId", "day"],   // one game per player per day
    foreignKeys = [ForeignKey(
        entity = Player::class,
        parentColumns = ["id"],
        childColumns = ["playerId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class DailyWord(
    val playerId: Long,
    val day: Long,                     // see WordGame.gameDay
    val guesses: String = "",          // for example "crane,sport"
    val completedAt: Long? = null      // null until the game is won or lost
) {
    val guessList: List<String> get() = if (guesses.isEmpty()) emptyList() else guesses.split(",")
}
