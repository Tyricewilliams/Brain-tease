package com.example.braintease.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.braintease.R
import com.example.braintease.data.Datasource

@Composable
fun PicturesScreen(totalWins: Int, onHome: () -> Unit) {
    val pictures = remember { Datasource().loadPictures() }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        TextButton(onClick = onHome) { Text(stringResource(R.string.home)) }
        Text(stringResource(R.string.my_pictures), style = MaterialTheme.typography.headlineMedium)

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(pictures) { index, picture ->
                val needed = (index + 1) * 10
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (totalWins >= needed) {
                            val name = stringResource(picture.nameRes)
                            Image(
                                painter = painterResource(picture.imageRes),
                                contentDescription = name,
                                modifier = Modifier.size(96.dp)
                            )
                            Text(name, Modifier.padding(start = 16.dp))
                        } else {
                            Text(
                                stringResource(R.string.locked, needed - totalWins),
                                Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
