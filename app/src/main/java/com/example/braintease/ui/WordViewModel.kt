package com.example.braintease.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.braintease.R
import com.example.braintease.data.AppDatabase
import com.example.braintease.data.WordRepository
import com.example.braintease.model.DailyWord
import com.example.braintease.model.WordGame
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class WordUiState(
    val loading: Boolean = true,
    val guesses: List<String> = emptyList(),
    val answer: String = "",
    val typed: String = "",
    val done: Boolean = false,
    val notAWord: Boolean = false,
    val justWon: Boolean = false     // true only right after the winning guess
) {
    val won: Boolean get() = done && guesses.lastOrNull() == answer
}

class WordViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = MutableStateFlow(WordUiState())
    val state: StateFlow<WordUiState> = _state.asStateFlow()

    private var repo: WordRepository? = null
    private var game: DailyWord? = null
    private var saving = false

    /** Safe to call again after a rotation. */
    fun load(playerId: Long) {
        if (game != null) return
        viewModelScope.launch {
            // Reading files is slow work, so it runs off the main thread.
            val (answers, words) = withContext(Dispatchers.IO) {
                readWords(R.raw.answers) to readWords(R.raw.words).toSet()
            }
            val repository = WordRepository(AppDatabase.get(getApplication()).wordDao(), answers, words)
            repo = repository
            show(repository.current(playerId, System.currentTimeMillis()))
        }
    }

    private fun readWords(id: Int): List<String> =
        getApplication<Application>().resources.openRawResource(id)
            .bufferedReader().useLines { lines -> lines.filter { it.isNotBlank() }.toList() }

    private fun show(current: DailyWord, justWon: Boolean = false) {
        val repository = repo ?: return
        game = current
        _state.value = WordUiState(
            loading = false,
            guesses = current.guessList,
            answer = repository.answer(current),
            done = current.completedAt != null,
            justWon = justWon
        )
    }

    fun type(letter: Char) {
        _state.update {
            if (it.loading || it.done || it.typed.length == WordGame.LENGTH) it
            else it.copy(typed = it.typed + letter, notAWord = false)
        }
    }

    fun erase() {
        _state.update { it.copy(typed = it.typed.dropLast(1), notAWord = false) }
    }

    /** onWin runs once, after the winning guess has been saved. */
    fun submit(onWin: (day: Long, tries: Int) -> Unit) {
        val repository = repo ?: return
        val current = game ?: return
        val word = _state.value.typed
        if (saving || _state.value.done || word.length < WordGame.LENGTH) return
        if (!repository.isWord(word)) {
            _state.update { it.copy(notAWord = true) }
            return
        }
        saving = true
        viewModelScope.launch {
            val updated = repository.guess(current, word, System.currentTimeMillis())
            val won = word == repository.answer(updated)
            if (won) onWin(updated.day, updated.guessList.size)
            show(updated, justWon = won)
            saving = false
        }
    }
}
