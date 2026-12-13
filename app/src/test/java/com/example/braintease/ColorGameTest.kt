package com.example.braintease

import com.example.braintease.model.BoxColor
import com.example.braintease.model.BoxColor.BLUE
import com.example.braintease.model.BoxColor.GREEN
import com.example.braintease.model.BoxColor.RED
import com.example.braintease.model.BoxColor.YELLOW
import com.example.braintease.model.ColorGame
import com.example.braintease.model.Hint.NOT_USED
import com.example.braintease.model.Hint.RIGHT_SPOT
import com.example.braintease.model.Hint.WRONG_SPOT
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/** Local unit tests: they run on your computer, with no phone or emulator. */
class ColorGameTest {
    @Test
    fun boxCount_growsEveryTenLevels() {
        assertEquals(4, ColorGame.boxCount(1))
        assertEquals(4, ColorGame.boxCount(10))
        assertEquals(5, ColorGame.boxCount(11))
    }

    @Test
    fun boxCount_stopsAtTen() {
        assertEquals(10, ColorGame.boxCount(61))
        assertEquals(10, ColorGame.boxCount(500))
    }

    @Test
    fun newTarget_hasRightSizeAndNoWhite() {
        val target = ColorGame.newTarget(level = 11)
        assertEquals(5, target.size)
        assertFalse(BoxColor.WHITE in target)
    }

    @Test
    fun hints_allRight() {
        val target = listOf(RED, GREEN, YELLOW, BLUE)
        assertEquals(List(4) { RIGHT_SPOT }, ColorGame.hints(target, target))
    }

    @Test
    fun hints_repeatedColorIsOnlyCountedOnce() {
        val hints = ColorGame.hints(
            guess = listOf(RED, RED, BLUE, GREEN),
            target = listOf(YELLOW, BLUE, RED, GREEN)
        )
        assertEquals(listOf(WRONG_SPOT, NOT_USED, WRONG_SPOT, RIGHT_SPOT), hints)
    }
}
