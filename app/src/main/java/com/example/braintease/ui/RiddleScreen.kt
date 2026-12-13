package com.example.braintease.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.braintease.R

@Composable
fun RiddleScreen(level: Int, onWin: (tries: Int) -> Unit, onHome: () -> Unit) {
    // STAGE 1: one fixed riddle. Stage 4 downloads them from the API.
    val question = stringResource(R.string.sample_riddle)
    val answer = stringResource(R.string.sample_answer)
    val choices = listOf(
        stringResource(R.string.sample_wrong_1),
        answer,
        stringResource(R.string.sample_wrong_2),
        stringResource(R.string.sample_wrong_3)
    )
    var wrongPicks by rememberSaveable { mutableStateOf(emptySet<String>()) }
    var solved by rememberSaveable { mutableStateOf(false) }

    if (solved) {
        WinContent(
            tries = wrongPicks.size + 1,
            onPlayAgain = { wrongPicks = emptySet(); solved = false },
            onHome = onHome
        )
        return
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(stringResource(R.string.riddle_level, level), style = MaterialTheme.typography.headlineMedium)
        Text(question, style = MaterialTheme.typography.titleLarge)
        choices.forEach { choice ->
            OutlinedButton(
                onClick = {
                    if (choice == answer) {
                        solved = true
                        onWin(wrongPicks.size + 1)
                    } else {
                        wrongPicks = wrongPicks + choice
                    }
                },
                enabled = choice !in wrongPicks,
                modifier = Modifier.fillMaxWidth()
            ) { Text(choice) }
        }
        if (wrongPicks.isNotEmpty()) Text(stringResource(R.string.try_again))
        TextButton(onClick = onHome) { Text(stringResource(R.string.home)) }
    }
}
