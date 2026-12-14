package com.example.braintease.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.braintease.R
import com.example.braintease.model.Mark
import com.example.braintease.model.Picture
import com.example.braintease.model.WordGame

private val KEY_ROWS = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")

private fun markColor(mark: Mark): Color = when (mark) {
    Mark.CORRECT -> Color(0xFF538D4E)
    Mark.PRESENT -> Color(0xFFB59F3B)
    Mark.ABSENT -> Color(0xFF787C7E)
}

@Composable
fun WordScreen(
    playerId: Long,
    unlocked: Picture?,
    onWin: (day: Long, tries: Int) -> Unit,
    onHome: () -> Unit,
    vm: WordViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(playerId) { vm.load(playerId) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextButton(onClick = onHome, modifier = Modifier.align(Alignment.Start)) {
            Text(stringResource(R.string.back_to_map))
        }
        Text(stringResource(R.string.daily_word), style = MaterialTheme.typography.headlineMedium)

        if (state.loading) {
            CircularProgressIndicator()
            return@Column
        }

        val scores = state.guesses.map { WordGame.score(it, state.answer) }

        // The board: finished guesses, then the row being typed, then empty rows.
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (row in 0 until WordGame.MAX_TRIES) {
                val letters = state.guesses.getOrNull(row)
                    ?: if (row == state.guesses.size) state.typed else ""
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in 0 until WordGame.LENGTH) {
                        Tile(letters.getOrNull(i), scores.getOrNull(row)?.get(i))
                    }
                }
            }
        }

        if (state.done) {
            Text(
                if (state.won) stringResource(R.string.completed_in, state.guesses.size)
                else stringResource(R.string.word_was, state.answer.uppercase()),
                style = MaterialTheme.typography.titleLarge
            )
            if (state.justWon && unlocked != null) {
                val name = stringResource(unlocked.nameRes)
                Text(stringResource(R.string.unlocked, name))
                Image(painterResource(unlocked.imageRes), contentDescription = name, Modifier.size(120.dp))
            }
            Text(stringResource(R.string.come_back))
        } else {
            if (state.notAWord) Text(stringResource(R.string.not_a_word), color = MaterialTheme.colorScheme.error)

            // The best mark each letter has had so far, used to color the keyboard.
            val best = mutableMapOf<Char, Mark>()
            state.guesses.forEachIndexed { row, word ->
                word.forEachIndexed { i, letter ->
                    val mark = scores[row][i]
                    val old = best[letter]
                    if (old == null || mark > old) best[letter] = mark
                }
            }
            KEY_ROWS.forEach { keys ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    keys.forEach { letter ->
                        Key(letter, best[letter], Modifier.weight(1f)) { vm.type(letter) }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                TextButton(onClick = vm::erase) { Text(stringResource(R.string.erase)) }
                Button(
                    onClick = { vm.submit(onWin) },
                    enabled = state.typed.length == WordGame.LENGTH
                ) { Text(stringResource(R.string.enter)) }
            }
        }
    }
}

@Composable
private fun Tile(letter: Char?, mark: Mark?) {
    val shape = RoundedCornerShape(4.dp)
    val look = if (mark == null) Modifier.border(2.dp, MaterialTheme.colorScheme.outline, shape)
    else Modifier.background(markColor(mark), shape)

    Box(Modifier.size(48.dp).then(look), contentAlignment = Alignment.Center) {
        Text(
            letter?.uppercase().orEmpty(),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = if (mark == null) MaterialTheme.colorScheme.onSurface else Color.White
        )
    }
}

@Composable
private fun Key(letter: Char, mark: Mark?, modifier: Modifier, onClick: () -> Unit) {
    val fill = if (mark == null) MaterialTheme.colorScheme.surfaceVariant else markColor(mark)
    Box(
        modifier.height(48.dp).background(fill, RoundedCornerShape(4.dp)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            letter.uppercase(),
            color = if (mark == null) MaterialTheme.colorScheme.onSurfaceVariant else Color.White
        )
    }
}
