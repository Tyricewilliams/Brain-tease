package com.example.braintease.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.braintease.model.BoxColor
import com.example.braintease.model.ColorGame
import com.example.braintease.model.Hint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Everything the screen needs to draw one puzzle. The hidden target is deliberately not here. */
data class ColorUiState(
    val level: Int = 1,
    val boxes: List<BoxColor> = emptyList(),
    val tries: Int = 0,
    val lastGuess: List<BoxColor> = emptyList(),
    val hints: List<Hint> = emptyList(),
    val solved: Boolean = false
)

class ColorViewModel : ViewModel() {
    private val _state = MutableStateFlow(ColorUiState())
    val state: StateFlow<ColorUiState> = _state.asStateFlow()

    private var target: List<BoxColor> = emptyList()

    /** Starts the first puzzle only. Safe to call again after a rotation. */
    fun start(level: Int) {
        if (target.isEmpty()) newRound(level)
    }

    fun newRound(level: Int) {
        target = ColorGame.newTarget(level)
        // Testing only: read the answer in Logcat. Remove before the presentation.
        Log.d("ColorGame", "Level $level target: $target")
        _state.value = ColorUiState(level = level, boxes = List(target.size) { BoxColor.WHITE })
    }

    fun tap(index: Int) {
        _state.update { s ->
            s.copy(boxes = s.boxes.mapIndexed { i, color -> if (i == index) color.next() else color })
        }
    }

    /** Returns true only at the moment the puzzle is solved, so a win is counted once. */
    fun check(): Boolean {
        val s = _state.value
        if (s.solved || s.boxes.isEmpty() || BoxColor.WHITE in s.boxes) return false
        val tries = s.tries + 1

        if (s.boxes == target) {
            _state.value = s.copy(tries = tries, solved = true)
            return true
        }
        // Hints appear from the second wrong try.
        val hints = if (tries >= 2) ColorGame.hints(s.boxes, target) else emptyList()
        _state.value = s.copy(tries = tries, lastGuess = s.boxes, hints = hints)
        return false
    }
}
