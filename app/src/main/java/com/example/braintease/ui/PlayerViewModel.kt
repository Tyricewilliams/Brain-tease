package com.example.braintease.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.braintease.data.AppDatabase
import com.example.braintease.data.Datasource
import com.example.braintease.data.GameRepository
import com.example.braintease.model.GameType
import com.example.braintease.model.Picture
import com.example.braintease.model.Player
import com.example.braintease.model.PlayerStats
import com.example.braintease.model.Rewards
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val PLAYER_ID = "playerId"
private const val NOBODY = 0L

@OptIn(ExperimentalCoroutinesApi::class)
class PlayerViewModel(app: Application, private val saved: SavedStateHandle) : AndroidViewModel(app) {
    private val repo = GameRepository(AppDatabase.get(app).gameDao())
    private val wordDao = AppDatabase.get(app).wordDao()

    // Only the id is kept here. It survives even if Android kills the app in the background.
    private val playerId = saved.getStateFlow(PLAYER_ID, NOBODY)

    val players: StateFlow<List<Player>> =
        repo.players.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val current: StateFlow<Player?> =
        combine(players, playerId) { list, id -> list.find { it.id == id } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** null = still loading, or nobody selected. */
    val stats: StateFlow<PlayerStats?> =
        playerId.flatMapLatest { id ->
            val source: Flow<PlayerStats?> =
                if (id == NOBODY) flowOf(null)
                else repo.stats(id).onStart<PlayerStats?> { emit(null) }
            source
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** When the player last finished a daily word, or null if never. */
    val wordCompletedAt: StateFlow<Long?> =
        playerId.flatMapLatest { id -> wordDao.lastCompletedAt(id) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _addFailed = MutableStateFlow(false)
    val addFailed: StateFlow<Boolean> = _addFailed.asStateFlow()

    private val pictures = Datasource().loadPictures()

    /** The picture unlocked by the latest win, shown on the congratulations screen. */
    private val _unlocked = MutableStateFlow<Picture?>(null)
    val unlocked: StateFlow<Picture?> = _unlocked.asStateFlow()

    fun select(player: Player) {
        _addFailed.value = false
        saved[PLAYER_ID] = player.id
    }

    fun addPlayer(name: String) {
        viewModelScope.launch { _addFailed.value = !repo.addPlayer(name) }
    }

    fun deletePlayer(player: Player) {
        viewModelScope.launch { repo.deletePlayer(player) }
    }

    fun recordWin(type: GameType, level: Int, tries: Int, riddleId: Long? = null) {
        val id = playerId.value
        if (id == NOBODY) return
        // Set before saving, so it is ready when the congratulations screen draws.
        val totalAfterWin = (stats.value?.total ?: 0) + 1
        _unlocked.value = Rewards.unlockedIndex(totalAfterWin, pictures.size)?.let { pictures[it] }
        viewModelScope.launch { repo.recordWin(id, type, level, tries, riddleId) }
    }
}
