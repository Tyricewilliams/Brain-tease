package com.example.braintease.ui

import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.braintease.R

/** Shows the rules first, then the game once Start is pressed. */
@Composable
fun HowToGate(
    @StringRes title: Int,
    @ArrayRes steps: Int,
    onBack: () -> Unit,
    game: @Composable () -> Unit     // the screen to show after Start
) {
    // Saveable, so rotating the phone mid-game does not bring the rules back.
    var started by rememberSaveable { mutableStateOf(false) }

    if (started) {
        game()
    } else {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.back_to_map)) }
            Text(stringResource(title), style = MaterialTheme.typography.headlineMedium)
            Text(stringResource(R.string.how_to_play), style = MaterialTheme.typography.titleLarge)
            stringArrayResource(steps).forEach { Text("• $it") }
            Button(onClick = { started = true }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.start))
            }
        }
    }
}
