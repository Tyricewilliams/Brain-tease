package com.example.braintease.model

import kotlin.random.Random

/** What a guess tells the player about one box. */
enum class Hint(val symbol: String) {
    RIGHT_SPOT("✓"),
    WRONG_SPOT("↔"),
    NOT_USED("✗")
}

/** The game rules. No Android code here, so a local unit test can check them. */
object ColorGame {
    const val MAX_BOXES = 10

    /** Levels 1-10 have 4 boxes, 11-20 have 5, and so on, up to 10 boxes. */
    fun boxCount(level: Int): Int = minOf(4 + (level - 1) / 10, MAX_BOXES)

    /** A random hidden combination for this level. */
    fun newTarget(level: Int, random: Random = Random.Default): List<BoxColor> {
        val colors = BoxColor.entries.filter { it != BoxColor.WHITE }
        return List(boxCount(level)) { colors.random(random) }
    }

    /** Wordle rules: mark exact matches first, then each leftover target color is used once. */
    fun hints(guess: List<BoxColor>, target: List<BoxColor>): List<Hint> {
        require(guess.size == target.size)
        val result = MutableList(guess.size) { Hint.NOT_USED }
        val leftover = mutableMapOf<BoxColor, Int>()

        // Pass 1: right color in the right box.
        for (i in guess.indices) {
            if (guess[i] == target[i]) result[i] = Hint.RIGHT_SPOT
            else leftover[target[i]] = (leftover[target[i]] ?: 0) + 1
        }
        // Pass 2: right color in the wrong box, if one of that color is still unmatched.
        for (i in guess.indices) {
            val remaining = leftover[guess[i]] ?: 0
            if (result[i] != Hint.RIGHT_SPOT && remaining > 0) {
                result[i] = Hint.WRONG_SPOT
                leftover[guess[i]] = remaining - 1
            }
        }
        return result
    }
}
