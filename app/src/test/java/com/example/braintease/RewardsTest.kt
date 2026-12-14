package com.example.braintease

import com.example.braintease.model.Rewards
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RewardsTest {
    @Test
    fun everyTenthWinUnlocksTheNextPicture() {
        assertEquals(0, Rewards.unlockedIndex(10, pictureCount = 6))
        assertEquals(5, Rewards.unlockedIndex(60, pictureCount = 6))
    }

    @Test
    fun otherWinsUnlockNothing() {
        assertNull(Rewards.unlockedIndex(0, pictureCount = 6))
        assertNull(Rewards.unlockedIndex(9, pictureCount = 6))
        assertNull(Rewards.unlockedIndex(11, pictureCount = 6))
    }

    @Test
    fun nothingUnlocksAfterTheLastPicture() {
        assertNull(Rewards.unlockedIndex(70, pictureCount = 6))
    }
}
