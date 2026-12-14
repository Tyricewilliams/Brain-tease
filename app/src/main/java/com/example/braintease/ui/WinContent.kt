package com.example.braintease.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.braintease.R
import com.example.braintease.model.Picture

/** The congratulations screen, shared by both games. */
@Composable
fun WinContent(tries: Int, unlocked: Picture?, onPlayAgain: () -> Unit, onHome: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Text(stringResource(R.string.congratulations), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.completed_in, tries))
        if (unlocked != null) {
            val name = stringResource(unlocked.nameRes)
            Text(stringResource(R.string.unlocked, name), style = MaterialTheme.typography.titleLarge)
            Image(
                painter = painterResource(unlocked.imageRes),
                contentDescription = name,
                modifier = Modifier.size(160.dp)
            )
        }
        Button(onClick = onPlayAgain) { Text(stringResource(R.string.play_again)) }
        OutlinedButton(onClick = onHome) { Text(stringResource(R.string.home)) }
    }
}
