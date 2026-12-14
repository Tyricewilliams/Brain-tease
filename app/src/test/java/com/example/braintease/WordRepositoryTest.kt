package com.example.braintease

import com.example.braintease.data.WordDao
import com.example.braintease.data.WordRepository
import com.example.braintease.model.DailyWord
import java.util.TimeZone
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

private class FakeWordDao : WordDao {
    private val rows = mutableMapOf<Pair<Long, Long>, DailyWord>()

    override suspend fun find(playerId: Long, day: Long) = rows[playerId to day]
    override suspend fun lastCompleted(playerId: Long) =
        rows.values.filter { it.playerId == playerId && it.completedAt != null }
            .maxByOrNull { it.completedAt!! }
    override fun lastCompletedAt(playerId: Long) = flowOf<Long?>(null)
    override suspend fun save(game: DailyWord) { rows[game.playerId to game.day] = game }
}

class WordRepositoryTest {
    private val hour = 3_600_000L
    private val twoAm = 20_000L * 24 * hour + 2 * hour
    private val repo = WordRepository(
        FakeWordDao(), answers = listOf("crane"), validWords = setOf("sport"),
        zone = TimeZone.getTimeZone("UTC")
    )

    @Test
    fun madeUpWordIsNotSaved() = runBlocking {
        val game = repo.current(1L, twoAm)
        assertEquals("", repo.guess(game, "zzzzz", twoAm).guesses)
    }

    @Test
    fun finishedGameStaysUntilSixThenANewOneStarts() = runBlocking {
        val won = repo.guess(repo.current(1L, twoAm), "crane", twoAm)
        assertNotNull(won.completedAt)

        assertEquals(won, repo.current(1L, twoAm + 3 * hour))   // 5:00 AM, still locked
        assertNull(repo.current(1L, twoAm + 4 * hour).completedAt)   // 6:00 AM, new game
    }

    @Test
    fun sixWrongGuessesFinishTheGame() = runBlocking {
        var game = repo.current(1L, twoAm)
        repeat(6) { game = repo.guess(game, "sport", twoAm) }
        assertNotNull(game.completedAt)
        assertEquals(6, game.guessList.size)
    }

    @Test
    fun eachPlayerHasTheirOwnLock() = runBlocking {
        repo.guess(repo.current(1L, twoAm), "crane", twoAm)
        assertNull(repo.current(2L, twoAm).completedAt)
    }
}
