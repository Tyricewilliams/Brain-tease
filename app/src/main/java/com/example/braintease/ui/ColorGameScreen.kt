package com.example.braintease.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.braintease.R
import com.example.braintease.model.Picture
import com.example.braintease.model.BoxColor
import com.example.braintease.model.Hint

/** Stateful: connects the ViewModel to the drawing code. */
@Composable
fun ColorGameScreen(
    level: Int,
    unlocked: Picture?,
    onWin: (level: Int, tries: Int) -> Unit, onHome: () -> Unit,
    vm: ColorViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.start(level) }

    if (state.solved) {
        WinContent(
            tries = state.tries,
            unlocked = unlocked,
            onPlayAgain = { vm.newRound(level) },
            onHome = onHome
        )
    } else {
        ColorGameContent(
            state = state,
            onTap = vm::tap,
            onCheck = {
                if (vm.check()) onWin(vm.state.value.level, vm.state.value.tries)
            },
            onHome = onHome
        )
    }
}

/** Stateless: only draws what it is given and reports taps. */
@Composable
private fun ColorGameContent(
    state: ColorUiState,
    onTap: (Int) -> Unit,
    onCheck: () -> Unit,
    onHome: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(stringResource(R.string.level, state.level), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.color_instructions))
        Text(stringResource(R.string.tries, state.tries))

        BoxRows(state.boxes, onTap = onTap)

        Button(
            onClick = onCheck,
            enabled = state.boxes.isNotEmpty() && BoxColor.WHITE !in state.boxes
        ) {
            Text(stringResource(R.string.check))
        }
        if (state.tries > 0) Text(stringResource(R.string.not_quite))
        if (state.hints.isNotEmpty()) {
            Text(stringResource(R.string.hint_key))
            BoxRows(state.lastGuess, hints = state.hints)
        }
        TextButton(onClick = onHome) { Text(stringResource(R.string.home)) }
    }
}

/** Boxes in rows of 5, so 10 boxes fit on a phone. */
@Composable
private fun BoxRows(
    colors: List<BoxColor>,
    hints: List<Hint> = emptyList(),
    onTap: ((Int) -> Unit)? = null
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        colors.indices.chunked(5).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { i ->
                    var box = Modifier
                        .size(56.dp)
                        .background(colors[i].toColor())
                        .border(2.dp, Color.DarkGray)
                    if (onTap != null) box = box.clickable { onTap(i) }

                    Box(box, contentAlignment = Alignment.Center) {
                        // A letter as well as a color, for color-blind players.
                        val letter = if (colors[i] == BoxColor.WHITE) "" else colors[i].name.take(1)
                        val mark = hints.getOrNull(i)?.symbol ?: ""
                        Text(
                            letter + mark,
                            color = if (colors[i] == BoxColor.YELLOW) Color.Black else Color.White
                        )
                    }
                }
            }
        }
    }
}

private fun BoxColor.toColor(): Color = when (this) {
    BoxColor.WHITE -> Color.White
    BoxColor.RED -> Color(0xFFC62828)
    BoxColor.GREEN -> Color(0xFF2E7D32)
    BoxColor.YELLOW -> Color(0xFFFFEB3B)
    BoxColor.BLUE -> Color(0xFF1565C0)
}

@Preview(showBackground = true)
@Composable
private fun ColorGamePreview() {
    ColorGameContent(
        state = ColorUiState(boxes = List(4) { BoxColor.WHITE }),
        onTap = {}, onCheck = {}, onHome = {}
    )
}
