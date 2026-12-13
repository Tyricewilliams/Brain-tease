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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.braintease.R
import com.example.braintease.model.BoxColor

/** Stateful: owns the state and decides what happens. */
@Composable
fun ColorGameScreen(level: Int, onWin: () -> Unit, onHome: () -> Unit) {
    var boxes by rememberSaveable { mutableStateOf(List(4) { BoxColor.WHITE }) }
    var solved by rememberSaveable { mutableStateOf(false) }

    if (solved) {
        WinContent(
            tries = 1,
            onPlayAgain = { boxes = List(4) { BoxColor.WHITE }; solved = false },
            onHome = onHome
        )
    } else {
        ColorGameContent(
            level = level,
            boxes = boxes,
            onTap = { index ->
                boxes = boxes.mapIndexed { i, color -> if (i == index) color.next() else color }
            },
            // STAGE 1: any filled row wins. Stage 2 adds the hidden target and hints.
            onCheck = { solved = true; onWin() },
            onHome = onHome
        )
    }
}

/** Stateless: only draws what it is given and reports taps. */
@Composable
private fun ColorGameContent(
    level: Int,
    boxes: List<BoxColor>,
    onTap: (Int) -> Unit,
    onCheck: () -> Unit,
    onHome: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(stringResource(R.string.level, level), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.color_instructions))

        boxes.indices.chunked(5).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { i ->
                    Box(
                        Modifier
                            .size(56.dp)
                            .background(boxes[i].toColor())
                            .border(2.dp, Color.DarkGray)
                            .clickable { onTap(i) },
                        contentAlignment = Alignment.Center
                    ) {
                        // A letter as well as a color, for color-blind players.
                        if (boxes[i] != BoxColor.WHITE) {
                            Text(
                                boxes[i].name.take(1),
                                color = if (boxes[i] == BoxColor.YELLOW) Color.Black else Color.White
                            )
                        }
                    }
                }
            }
        }

        Button(onClick = onCheck, enabled = BoxColor.WHITE !in boxes) {
            Text(stringResource(R.string.check))
        }
        TextButton(onClick = onHome) { Text(stringResource(R.string.home)) }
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
    ColorGameContent(1, List(4) { BoxColor.WHITE }, onTap = {}, onCheck = {}, onHome = {})
}
