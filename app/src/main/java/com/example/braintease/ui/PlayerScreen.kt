package com.example.braintease.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.braintease.model.Player

@Composable
fun PlayerScreen(
    players: List<Player>,
    addFailed: Boolean,
    onAdd: (String) -> Unit,
    onDelete: (Player) -> Unit,
    onSelect: (Player) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var toDeleteId by rememberSaveable { mutableStateOf<Long?>(null) }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.who_is_playing), style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(stringResource(R.string.new_player_name)) },
            singleLine = true
        )
        Button(onClick = { onAdd(name); name = "" }, enabled = name.isNotBlank()) { Text(stringResource(R.string.add_player)) }
        if (addFailed) Text(stringResource(R.string.name_problem), color = MaterialTheme.colorScheme.error)

        if (players.isEmpty()) Text(stringResource(R.string.no_players))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(players, key = { it.id }) { player ->
                Card(Modifier.fillMaxWidth().clickable { onSelect(player) }) {
                    Row(Modifier.padding(start = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            player.name,
                            Modifier.weight(1f).padding(vertical = 16.dp),
                            style = MaterialTheme.typography.titleMedium
                        )
                        TextButton(onClick = { toDeleteId = player.id }) { Text(stringResource(R.string.delete)) }
                    }
                }
            }
        }
    }

    players.find { it.id == toDeleteId }?.let { player ->
        AlertDialog(
            onDismissRequest = { toDeleteId = null },
            title = { Text(stringResource(R.string.delete_title, player.name)) },
            text = { Text(stringResource(R.string.delete_message)) },
            confirmButton = {
                TextButton(onClick = { onDelete(player); toDeleteId = null }) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { toDeleteId = null }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}
