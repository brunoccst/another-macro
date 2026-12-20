package anothermacro

import anothermacro.logic.CatRoute
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The pacing around a cat's stored spot: back and forth, growing, first side chosen, clamped to the street. */
class CatPaceTest {
    @Test fun growsBackAndForthStartingOnTheFirstSide() {
        val o = CatRoute.paceOffsets(0.01, 0.03, 0.03, -1)
        assertEquals(listOf(-0.01, 0.01, -0.02, 0.02, -0.03, 0.03), o)
    }

    @Test fun startsRightWhenAsked() {
        assertEquals(0.01, CatRoute.paceOffsets(0.01, 0.03, 0.03, 1).first(), 1e-9)
    }

    @Test fun clampsToEachSidesReachAndVisitsAnEndOnce() {
        val o = CatRoute.paceOffsets(0.01, 0.015, 0.04, 1)
        assertEquals(0.04, o.maxOrNull()!!, 1e-9)
        assertEquals(-0.015, o.minOrNull()!!, 1e-9)
        assertEquals(1, o.count { it == -0.015 })
        assertTrue(o.zipWithNext().all { (a, b) -> a != b })
    }
}
