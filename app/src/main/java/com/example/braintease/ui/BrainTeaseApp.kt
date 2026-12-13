package com.example.braintease.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

enum class Screen { Players, Home, Colors, Riddles, Pictures }

@Composable
fun BrainTeaseApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    // STAGE 1: temporary data kept in memory. The database replaces this in stage 3,
    // so for now all players share the same wins and everything resets on a fresh launch.
    var players by rememberSaveable { mutableStateOf(listOf("Player 1")) }
    var currentPlayer by rememberSaveable { mutableStateOf("") }
    var colorWins by rememberSaveable { mutableIntStateOf(0) }
    var riddleWins by rememberSaveable { mutableIntStateOf(0) }
    val totalWins = colorWins + riddleWins

    val goHome: () -> Unit = { navController.popBackStack(Screen.Home.name, inclusive = false) }

    NavHost(
        navController = navController,
        startDestination = Screen.Players.name,
        modifier = modifier
    ) {
        composable(Screen.Players.name) {
            PlayerScreen(
                players = players,
                onAdd = { name ->
                    val clean = name.trim()
                    if (clean.isNotEmpty() && players.none { it.equals(clean, ignoreCase = true) }) {
                        players = players + clean
                    }
                },
                onDelete = { name -> players = players - name },
                onSelect = { name ->
                    currentPlayer = name
                    navController.navigate(Screen.Home.name)
                }
            )
        }
        composable(Screen.Home.name) {
            HomeScreen(
                playerName = currentPlayer,
                totalWins = totalWins,
                onNavigate = { screen -> navController.navigate(screen.name) },
                onSwitchPlayer = {
                    navController.popBackStack(Screen.Players.name, inclusive = false)
                },
                onAddTestWins = { colorWins += 10 }
            )
        }
        composable(Screen.Colors.name) {
            ColorGameScreen(level = colorWins + 1, onWin = { colorWins++ }, onHome = goHome)
        }
        composable(Screen.Riddles.name) {
            RiddleScreen(level = riddleWins + 1, onWin = { riddleWins++ }, onHome = goHome)
        }
        composable(Screen.Pictures.name) {
            PicturesScreen(totalWins = totalWins, onHome = goHome)
        }
    }
}
