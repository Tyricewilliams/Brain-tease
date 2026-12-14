package com.example.braintease.data

import com.example.braintease.model.Riddle
import com.example.braintease.model.RiddleRound
import com.example.braintease.network.RiddleApiService
import kotlin.coroutines.cancellation.CancellationException

private const val KEEP_UNSOLVED = 5

/** Gets riddles from the API, saves them, and builds one round from what is saved. */
class RiddleRepository(
    private val dao: RiddleDao,
    private val api: RiddleApiService,
    private val onError: (Exception) -> Unit = {}
) {
    suspend fun nextRound(playerId: Long): RiddleRound {
        if (dao.unsolvedCount(playerId) < KEEP_UNSOLVED) download(KEEP_UNSOLVED)
        // Offline, or everything solved: make sure there is something to play.
        if (dao.count() < 4 || dao.unsolvedCount(playerId) == 0) dao.insertAll(backupRiddles)

        val riddle = dao.randomUnsolved(playerId) ?: dao.random()
        val choices = (dao.wrongAnswers(riddle.answer) + riddle.answer).shuffled()
        return RiddleRound(riddle, choices)
    }

    /** The API gives one riddle per call. Each is saved as it arrives. */
    private suspend fun download(amount: Int) {
        try {
            repeat(amount) {
                val dto = api.getRandomRiddle()
                dao.insertAll(listOf(Riddle(question = dto.riddle.trim(), answer = dto.answer.trim())))
            }
        } catch (e: CancellationException) {
            throw e   // the screen was closed: let the coroutine stop
        } catch (e: Exception) {
            onError(e)
        }
    }

    private val backupRiddles = listOf(
        Riddle(question = "What has keys but opens no locks?", answer = "A piano"),
        Riddle(question = "What has hands but cannot clap?", answer = "A clock"),
        Riddle(question = "What gets wetter the more it dries?", answer = "A towel"),
        Riddle(question = "What has a neck but no head?", answer = "A bottle"),
        Riddle(question = "What goes up but never comes down?", answer = "Your age"),
        Riddle(question = "What has one eye but cannot see?", answer = "A needle"),
        Riddle(question = "What can you catch but not throw?", answer = "A cold"),
        Riddle(question = "What has teeth but cannot bite?", answer = "A comb")
    )
}
