package com.example.braintease.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.braintease.R
import com.example.braintease.model.GameType
import com.example.braintease.model.WordGame

enum class Screen { Players, Home, Colors, Riddles, Word, Pictures }

@Composable
fun BrainTeaseApp(modifier: Modifier = Modifier, vm: PlayerViewModel = viewModel()) {
    val navController = rememberNavController()

    val players by vm.players.collectAsStateWithLifecycle()
    val current by vm.current.collectAsStateWithLifecycle()
    val stats by vm.stats.collectAsStateWithLifecycle()
    val addFailed by vm.addFailed.collectAsStateWithLifecycle()
    val unlocked by vm.unlocked.collectAsStateWithLifecycle()
    val wordCompletedAt by vm.wordCompletedAt.collectAsStateWithLifecycle()

    val goHome: () -> Unit = { navController.popBackStack(Screen.Home.name, inclusive = false) }

    NavHost(
        navController = navController,
        startDestination = Screen.Players.name,
        modifier = modifier
    ) {
        composable(Screen.Players.name) {
            PlayerScreen(
                players = players,
                addFailed = addFailed,
                onAdd = vm::addPlayer,
                onDelete = vm::deletePlayer,
                onSelect = { player ->
                    vm.select(player)
                    navController.navigate(Screen.Home.name)
                }
            )
        }
        composable(Screen.Home.name) {
            val wordDone = wordCompletedAt?.let {
                WordGame.gameDay(it) == WordGame.gameDay(System.currentTimeMillis())
            } ?: false
            HomeScreen(
                playerName = current?.name.orEmpty(),
                totalWins = stats?.total ?: 0,
                wordDone = wordDone,
                onNavigate = { screen -> navController.navigate(screen.name) },
                onSwitchPlayer = {
                    navController.popBackStack(Screen.Players.name, inclusive = false)
                }
            )
        }
        composable(Screen.Colors.name) {
            HowToGate(R.string.color_game, R.array.how_color, goHome) {
                // Wait for the database, so the puzzle starts at the right level.
                stats?.let { s ->
                    ColorGameScreen(
                        level = s.colorWins + 1,
                        unlocked = unlocked,
                        onWin = { level, tries -> vm.recordWin(GameType.COLOR, level, tries) },
                        onHome = goHome
                    )
                }
            }
        }
        composable(Screen.Riddles.name) {
            HowToGate(R.string.riddle_game, R.array.how_riddle, goHome) {
                val s = stats
                val player = current
                if (s != null && player != null) {
                    RiddleScreen(
                        playerId = player.id,
                        level = s.riddleWins + 1,
                        unlocked = unlocked,
                        onWin = { tries, riddleId ->
                            vm.recordWin(GameType.RIDDLE, s.riddleWins + 1, tries, riddleId)
                        },
                        onHome = goHome
                    )
                }
            }
        }
        composable(Screen.Word.name) {
            HowToGate(R.string.daily_word, R.array.how_word, goHome) {
                val player = current
                // stats is needed to know when this win unlocks a picture.
                if (player != null && stats != null) {
                    WordScreen(
                        playerId = player.id,
                        unlocked = unlocked,
                        onWin = { day, tries -> vm.recordWin(GameType.WORD, day.toInt(), tries) },
                        onHome = goHome
                    )
                }
            }
        }
        composable(Screen.Pictures.name) {
            PicturesScreen(totalWins = stats?.total ?: 0, onHome = goHome)
        }
    }
}
