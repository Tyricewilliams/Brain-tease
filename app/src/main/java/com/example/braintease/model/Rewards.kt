package com.example.braintease.model

/** When a picture unlocks. No Android code, so a local unit test can check it. */
object Rewards {
    const val WINS_PER_PICTURE = 10

    /** The list position of the picture unlocked by this win, or null if it unlocked none. */
    fun unlockedIndex(totalWins: Int, pictureCount: Int): Int? {
        if (totalWins <= 0 || totalWins % WINS_PER_PICTURE != 0) return null
        val index = totalWins / WINS_PER_PICTURE - 1
        return if (index < pictureCount) index else null
    }
}
