package com.example.braintease

import com.example.braintease.data.RiddleDao
import com.example.braintease.data.RiddleRepository
import com.example.braintease.model.Riddle
import com.example.braintease.network.RiddleApiService
import com.example.braintease.network.RiddleDto
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

/** A list standing in for the riddles table. Nothing is ever solved here. */
private class FakeRiddleDao : RiddleDao {
    val saved = mutableListOf<Riddle>()

    override suspend fun insertAll(riddles: List<Riddle>) {
        riddles.forEach { new -> if (saved.none { it.question == new.question }) saved += new }
    }
    override suspend fun count() = saved.size
    override suspend fun unsolvedCount(playerId: Long) = saved.size
    override suspend fun randomUnsolved(playerId: Long) = saved.randomOrNull()
    override suspend fun random() = saved.random()
    override suspend fun wrongAnswers(correct: String) =
        saved.map { it.answer }.filter { it != correct }.distinct().shuffled().take(3)
}

/** No phone, no internet: every call fails. */
private class OfflineApi : RiddleApiService {
    override suspend fun getRandomRiddle(): RiddleDto = throw IOException("offline")
}

private class CountingApi : RiddleApiService {
    private var calls = 0
    override suspend fun getRandomRiddle(): RiddleDto {
        calls++
        return RiddleDto(" question $calls ", " answer $calls ")
    }
}

class RiddleRepositoryTest {
    @Test
    fun offline_stillGivesFourChoicesIncludingTheAnswer() = runBlocking {
        var errors = 0
        val round = RiddleRepository(FakeRiddleDao(), OfflineApi()) { errors++ }.nextRound(1L)
        assertEquals(4, round.choices.size)
        assertTrue(round.riddle.answer in round.choices)
        assertEquals(1, errors)
    }

    @Test
    fun online_savesFiveTrimmedRiddles() = runBlocking {
        val dao = FakeRiddleDao()
        RiddleRepository(dao, CountingApi()).nextRound(1L)
        assertEquals(5, dao.saved.size)
        assertEquals("question 1", dao.saved.first().question)
    }
}
