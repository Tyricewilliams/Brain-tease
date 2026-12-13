package com.example.braintease

import com.example.braintease.data.GameDao
import com.example.braintease.data.GameRepository
import com.example.braintease.model.GameResult
import com.example.braintease.model.GameType
import com.example.braintease.model.Player
import com.example.braintease.model.PlayerStats
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** A stand-in for the database that just remembers what it was given. */
private class FakeGameDao(private val newId: Long = 1L) : GameDao {
    val added = mutableListOf<Player>()
    val results = mutableListOf<GameResult>()

    override fun players() = flowOf(emptyList<Player>())
    override suspend fun addPlayer(player: Player): Long { added += player; return newId }
    override suspend fun deletePlayer(player: Player) {}
    override suspend fun addResult(result: GameResult) { results += result }
    override fun stats(playerId: Long) = flowOf(PlayerStats(0, 0, 0))
}

class GameRepositoryTest {
    @Test
    fun addPlayer_blankNameNeverReachesDatabase() = runBlocking {
        val dao = FakeGameDao()
        assertFalse(GameRepository(dao).addPlayer("   "))
        assertTrue(dao.added.isEmpty())
    }

    @Test
    fun addPlayer_trimsSpaces() = runBlocking {
        val dao = FakeGameDao()
        assertTrue(GameRepository(dao).addPlayer("  Sam "))
        assertEquals("Sam", dao.added.single().name)
    }

    @Test
    fun addPlayer_falseWhenDatabaseIgnoresDuplicate() = runBlocking {
        assertFalse(GameRepository(FakeGameDao(newId = -1L)).addPlayer("Sam"))
    }

    @Test
    fun recordWin_savesTheResult() = runBlocking {
        val dao = FakeGameDao()
        GameRepository(dao).recordWin(7L, GameType.RIDDLE, level = 3, tries = 2)
        val saved = dao.results.single()
        assertEquals(7L, saved.playerId)
        assertEquals(GameType.RIDDLE, saved.type)
        assertEquals(3, saved.level)
        assertEquals(2, saved.tries)
    }
}
