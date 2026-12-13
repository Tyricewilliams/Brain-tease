package com.example.braintease.model

/** Not a table. Calculated from game_results, so it can never get out of sync. */
data class PlayerStats(
    val total: Int,
    val colorWins: Int,
    val riddleWins: Int
) {
    val colorLevel: Int get() = colorWins + 1
    val riddleNumber: Int get() = riddleWins + 1
    val picturesUnlocked: Int get() = total / 10
    val towardNextPicture: Int get() = total % 10
}
