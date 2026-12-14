package com.example.braintease.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.braintease.data.AppDatabase
import com.example.braintease.data.RiddleRepository
import com.example.braintease.model.RiddleRound
import com.example.braintease.network.RiddleApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RiddleUiState(
    val round: RiddleRound? = null,          // null = still loading
    val wrongPicks: Set<String> = emptySet(),
    val solved: Boolean = false
) {
    val tries: Int get() = wrongPicks.size + if (solved) 1 else 0
}

class RiddleViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = RiddleRepository(
        AppDatabase.get(app).riddleDao(),
        RiddleApi.service,
        onError = { Log.e("Riddles", "Could not download riddles", it) }
    )

    private val _state = MutableStateFlow(RiddleUiState())
    val state: StateFlow<RiddleUiState> = _state.asStateFlow()

    private var started = false

    /** Loads the first riddle only. Safe to call again after a rotation. */
    fun start(playerId: Long) {
        if (!started) newRound(playerId)
    }

    fun newRound(playerId: Long) {
        started = true
        _state.value = RiddleUiState()
        viewModelScope.launch {
            _state.value = RiddleUiState(round = repo.nextRound(playerId))
        }
    }

    /** Returns true only at the moment the riddle is solved, so a win is counted once. */
    fun pick(choice: String): Boolean {
        val s = _state.value
        val round = s.round ?: return false
        if (s.solved) return false

        if (choice == round.riddle.answer) {
            _state.update { it.copy(solved = true) }
            return true
        }
        _state.update { it.copy(wrongPicks = it.wrongPicks + choice) }
        return false
    }
}
