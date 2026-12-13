package com.example.braintease.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.braintease.R

/** The congratulations screen, shared by both games. */
@Composable
fun WinContent(tries: Int, onPlayAgain: () -> Unit, onHome: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Text(stringResource(R.string.congratulations), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.completed_in, tries))
        Button(onClick = onPlayAgain) { Text(stringResource(R.string.play_again)) }
        OutlinedButton(onClick = onHome) { Text(stringResource(R.string.home)) }
    }
}
