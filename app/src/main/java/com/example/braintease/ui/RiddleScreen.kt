package com.example.braintease.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.braintease.R
import com.example.braintease.model.Picture

@Composable
fun RiddleScreen(
    playerId: Long,
    level: Int,
    unlocked: Picture?,
    onWin: (tries: Int, riddleId: Long) -> Unit,
    onHome: () -> Unit,
    vm: RiddleViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(playerId) { vm.start(playerId) }

    if (state.solved) {
        WinContent(tries = state.tries, unlocked = unlocked, onPlayAgain = { vm.newRound(playerId) }, onHome = onHome)
        return
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(stringResource(R.string.riddle_level, level), style = MaterialTheme.typography.headlineMedium)

        val round = state.round
        if (round == null) {
            CircularProgressIndicator()
        } else {
            Text(round.riddle.question, style = MaterialTheme.typography.titleLarge)
            round.choices.forEach { choice ->
                OutlinedButton(
                    onClick = {
                        if (vm.pick(choice)) onWin(vm.state.value.tries, round.riddle.id)
                    },
                    enabled = choice !in state.wrongPicks,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(choice) }
            }
            if (state.wrongPicks.isNotEmpty()) Text(stringResource(R.string.try_again))
        }
        TextButton(onClick = onHome) { Text(stringResource(R.string.home)) }
    }
}
