package com.example.braintease.data

import com.example.braintease.model.DailyWord
import com.example.braintease.model.WordGame
import java.util.TimeZone

class WordRepository(
    private val dao: WordDao,
    private val answers: List<String>,
    private val validWords: Set<String>,
    private val zone: TimeZone = TimeZone.getDefault()
) {
    /**
     * The game to show right now. If one was finished since the last 6:00 AM,
     * that finished game is returned, so nothing new can be played.
     */
    suspend fun current(playerId: Long, now: Long): DailyWord {
        val today = WordGame.gameDay(now, zone)
        val last = dao.lastCompleted(playerId)
        val finishedAt = last?.completedAt
        if (finishedAt != null && WordGame.gameDay(finishedAt, zone) == today) return last
        return dao.find(playerId, today) ?: DailyWord(playerId, today)
    }

    fun answer(game: DailyWord): String = WordGame.wordFor(game.day, answers)

    fun isWord(guess: String): Boolean = guess in validWords || guess in answers

    /** Saves one guess. The completion time is stored when the game is won or out of tries. */
    suspend fun guess(game: DailyWord, word: String, now: Long): DailyWord {
        if (game.completedAt != null || !isWord(word)) return game
        val guesses = game.guessList + word
        val finished = word == answer(game) || guesses.size == WordGame.MAX_TRIES
        val updated = game.copy(
            guesses = guesses.joinToString(","),
            completedAt = if (finished) now else null
        )
        dao.save(updated)
        return updated
    }
}
