package com.example.braintease

import com.example.braintease.model.Mark.ABSENT
import com.example.braintease.model.Mark.CORRECT
import com.example.braintease.model.Mark.PRESENT
import com.example.braintease.model.WordGame
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class WordGameTest {
    private val utc = TimeZone.getTimeZone("UTC")
    private val hour = 3_600_000L

    @Test
    fun score_allCorrect() {
        assertEquals(List(5) { CORRECT }, WordGame.score("crane", "crane"))
    }

    @Test
    fun score_repeatedLetterOnlyMarkedOnce() {
        // "apple" has one l. The l in the right spot takes it, so the other l stays gray.
        assertEquals(listOf(ABSENT, PRESENT, ABSENT, CORRECT, ABSENT), WordGame.score("hello", "apple"))
    }

    @Test
    fun score_greenIsGivenBeforeYellow() {
        // "cache" has one e, at the end. The green e takes it.
        assertEquals(listOf(ABSENT, ABSENT, ABSENT, ABSENT, CORRECT), WordGame.score("geese", "cache"))
    }

    @Test
    fun newDayStartsAtSixInTheMorning() {
        val midnight = 20_000L * 24 * hour
        assertEquals(19_999L, WordGame.gameDay(midnight + 2 * hour, utc))
        assertEquals(19_999L, WordGame.gameDay(midnight + 6 * hour - 1, utc))
        assertEquals(20_000L, WordGame.gameDay(midnight + 6 * hour, utc))
    }
}
