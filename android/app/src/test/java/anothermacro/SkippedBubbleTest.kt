package anothermacro

import anothermacro.logic.SkippedBubble
import macroforge.Point
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** A pressed "!" that is no Sam is not pressed again while it drifts across the screen. */
class SkippedBubbleTest {
    @Test fun nothingRememberedMeansNothingSkipped() {
        assertFalse(SkippedBubble().isSame(Point(0.46, 0.28)))
    }

    @Test fun sameBubbleFollowedAsItDrifts() {
        val s = SkippedBubble()
        s.remember(Point(0.46, 0.28))
        assertTrue(s.isSame(Point(0.50, 0.28)))
        assertTrue(s.isSame(Point(0.54, 0.285)))
        assertTrue(s.isSame(Point(0.58, 0.28)))
    }

    @Test fun otherBubbleIsNotSkippedAndForgetsTheOld() {
        val s = SkippedBubble()
        s.remember(Point(0.46, 0.28))
        assertFalse(s.isSame(Point(0.30, 0.50)))
        assertFalse(s.isSame(Point(0.46, 0.28)))
    }

    @Test fun goneForgets() {
        val s = SkippedBubble()
        s.remember(Point(0.46, 0.28))
        s.gone()
        assertFalse(s.isSame(Point(0.46, 0.28)))
    }
}
