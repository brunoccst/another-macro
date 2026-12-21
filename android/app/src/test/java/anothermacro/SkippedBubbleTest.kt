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

    @Test fun nearChecksWithoutForgetting() {
        val s = SkippedBubble()
        s.remember(Point(0.46, 0.28))
        assertFalse(s.isNear(Point(0.30, 0.50)))
        assertTrue(s.isNear(Point(0.50, 0.28)))
        s.follow(Point(0.50, 0.28))
        assertTrue(s.any)
    }

    @Test fun maskBoxCoversTheMatchInsideTheFrame() {
        val b = SkippedBubble.maskBox(0.45, 0.25, 0.02, 0.06, 1000, 500)
        assertTrue(b[0] < 450 && b[2] > 470 && b[1] < 125 && b[3] > 155)
        val edge = SkippedBubble.maskBox(0.99, 0.98, 0.04, 0.1, 1000, 500)
        assertTrue(edge[2] == 1000 && edge[3] == 500)
    }
}
