package anothermacro

import anothermacro.logic.AreaNav

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WalkSpeedLearnTest {
    @Test
    fun aBlockedHoldTeachesNoSpeed() {
        // 9.8 s at 0.04 per second should move about 0.39: a move of 0.015 is a walk held back
        assertFalse(0.015 >= AreaNav.learnFloor(0.04, 9800))
        assertTrue(0.30 >= AreaNav.learnFloor(0.04, 9800))
    }
}
