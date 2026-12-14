package com.example.braintease.data

import com.example.braintease.model.GameResult
import com.example.braintease.model.GameType
import com.example.braintease.model.Player

/** The only data class the ViewModel talks to. It hides that the data comes from Room. */
class GameRepository(private val dao: GameDao) {
    val players = dao.players()

    fun stats(playerId: Long) = dao.stats(playerId)

    /** False if the name is blank or already taken. */
    suspend fun addPlayer(name: String): Boolean {
        val clean = name.trim()
        if (clean.isEmpty()) return false
        return dao.addPlayer(Player(name = clean)) != -1L
    }

    suspend fun deletePlayer(player: Player) = dao.deletePlayer(player)

    /** riddleId is only given for riddle wins, so a solved riddle does not come back. */
    suspend fun recordWin(playerId: Long, type: GameType, level: Int, tries: Int, riddleId: Long? = null) {
        dao.addResult(
            GameResult(playerId = playerId, type = type, level = level, tries = tries, riddleId = riddleId)
        )
    }
}
