package com.example.braintease.model

import java.util.TimeZone

/** The color of one letter: green, yellow or gray in Wordle. Declared worst to best. */
enum class Mark { ABSENT, PRESENT, CORRECT }

/** Daily word rules. No Android code, so a local unit test can check them. */
object WordGame {
    const val LENGTH = 5
    const val MAX_TRIES = 6

    private const val HOUR = 3_600_000L
    private const val DAY = 24 * HOUR
    private const val RESET_HOUR = 6

    /**
     * A number that goes up by one at 6:00 AM local time every day.
     * Two times with the same number belong to the same game day.
     */
    fun gameDay(millis: Long, zone: TimeZone = TimeZone.getDefault()): Long {
        val localMillis = millis + zone.getOffset(millis)   // clock time where the phone is
        return (localMillis - RESET_HOUR * HOUR).floorDiv(DAY)
    }

    /** Everyone gets the same word on the same day. */
    fun wordFor(day: Long, answers: List<String>): String = answers[(day % answers.size).toInt()]

    /**
     * Two passes, so a repeated letter is only marked as often as the answer has it.
     * Pass 1 finds the greens. Pass 2 hands out yellows from the letters left over.
     */
    fun score(guess: String, answer: String): List<Mark> {
        val marks = MutableList(guess.length) { Mark.ABSENT }
        val leftOver = mutableMapOf<Char, Int>()

        for (i in guess.indices) {
            if (guess[i] == answer[i]) marks[i] = Mark.CORRECT
            else leftOver[answer[i]] = (leftOver[answer[i]] ?: 0) + 1
        }
        for (i in guess.indices) {
            val count = leftOver[guess[i]] ?: 0
            if (marks[i] != Mark.CORRECT && count > 0) {
                marks[i] = Mark.PRESENT
                leftOver[guess[i]] = count - 1
            }
        }
        return marks
    }
}
