package com.example.braintease.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.braintease.R

@Composable
fun HomeScreen(
    playerName: String,
    totalWins: Int,
    onNavigate: (Screen) -> Unit,
    onSwitchPlayer: () -> Unit,
    onAddTestWins: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(stringResource(R.string.map_title, playerName), style = MaterialTheme.typography.headlineMedium)
        Button(onClick = { onNavigate(Screen.Colors) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.color_game))
        }
        Button(onClick = { onNavigate(Screen.Riddles) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.riddle_game))
        }
        OutlinedButton(onClick = { onNavigate(Screen.Pictures) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.my_pictures))
        }
        Text(stringResource(R.string.toward_next, totalWins % 10))
        ProgressMap(totalWins)
        TextButton(onClick = onSwitchPlayer) { Text(stringResource(R.string.switch_player)) }
        // Testing only: remove before the final presentation.
        TextButton(onClick = onAddTestWins) { Text(stringResource(R.string.add_test_wins)) }
    }
}

/** A zigzag path of the current block of 10 challenges. Filled circles are done. */
@Composable
private fun ProgressMap(total: Int) {
    val blockStart = total / 10 * 10
    val done = total % 10
    val spots = listOf(Alignment.CenterStart, Alignment.Center, Alignment.CenterEnd, Alignment.Center)

    Column(Modifier.fillMaxWidth()) {
        for (i in 0 until 10) {
            Box(Modifier.fillMaxWidth(), contentAlignment = spots[i % spots.size]) {
                Box(
                    Modifier.size(48.dp).background(
                        if (i < done) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant,
                        CircleShape
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        (blockStart + i + 1).toString(),
                        color = if (i < done) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    HomeScreen("Sam", totalWins = 4, onNavigate = {}, onSwitchPlayer = {}, onAddTestWins = {})
}
