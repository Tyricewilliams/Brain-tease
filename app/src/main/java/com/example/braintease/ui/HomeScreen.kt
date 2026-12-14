package com.example.braintease.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.braintease.R
import com.example.braintease.data.Datasource
import com.example.braintease.model.Rewards

@Composable
fun HomeScreen(
    playerName: String,
    totalWins: Int,
    wordDone: Boolean,
    onNavigate: (Screen) -> Unit,
    onSwitchPlayer: () -> Unit
) {
    val pictureCount = remember { Datasource().loadPictures().size }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextButton(onClick = onSwitchPlayer) { Text(stringResource(R.string.switch_player)) }
        Text(stringResource(R.string.map_title, playerName), style = MaterialTheme.typography.headlineMedium)
        Button(onClick = { onNavigate(Screen.Colors) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.color_game))
        }
        Button(onClick = { onNavigate(Screen.Riddles) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.riddle_game))
        }
        Button(onClick = { onNavigate(Screen.Word) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(if (wordDone) R.string.daily_word_done else R.string.daily_word))
        }
        OutlinedButton(onClick = { onNavigate(Screen.Pictures) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.my_pictures))
        }
        if (totalWins >= pictureCount * Rewards.WINS_PER_PICTURE) {
            Text(stringResource(R.string.all_unlocked))
        } else {
            Text(stringResource(R.string.toward_next, totalWins % Rewards.WINS_PER_PICTURE))
        }
        ProgressMap(totalWins)
    }
}

/** A dotted zigzag path through the current 10 challenges. The star is the picture. */
@Composable
private fun ProgressMap(total: Int) {
    val blockStart = total / 10 * 10
    val done = total % 10
    val spots = listOf(Alignment.CenterStart, Alignment.Center, Alignment.CenterEnd, Alignment.Center)
    val pathColor = MaterialTheme.colorScheme.outline

    Column(
        Modifier.fillMaxWidth().drawBehind {
            val rowHeight = 56.dp.toPx()
            val edge = 24.dp.toPx()   // half a circle
            fun point(i: Int): Offset {
                val x = when (i % 4) {
                    0 -> edge
                    2 -> size.width - edge
                    else -> size.width / 2
                }
                return Offset(x, rowHeight * i + rowHeight / 2)
            }
            val dashes = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 8.dp.toPx()))
            for (i in 0 until 9) {
                drawLine(pathColor, point(i), point(i + 1), strokeWidth = 3.dp.toPx(), pathEffect = dashes)
            }
        }
    ) {
        for (i in 0 until 10) {
            Box(Modifier.fillMaxWidth().height(56.dp), contentAlignment = spots[i % spots.size]) {
                var circle = Modifier.size(48.dp).background(
                    if (i < done) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.primaryContainer,
                    CircleShape
                )
                // The ring marks the next challenge.
                if (i == done) circle = circle.border(3.dp, MaterialTheme.colorScheme.tertiary, CircleShape)

                Box(circle, contentAlignment = Alignment.Center) {
                    Text(
                        if (i == 9) "★" else (blockStart + i + 1).toString(),
                        color = if (i < done) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    HomeScreen("Sam", totalWins = 4, wordDone = false, onNavigate = {}, onSwitchPlayer = {})
}
