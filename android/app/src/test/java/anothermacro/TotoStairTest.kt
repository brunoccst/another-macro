package anothermacro

import anothermacro.logic.AreaNav
import anothermacro.logic.Route

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/** The stair search and the rest of a cut hold (no phone needed). */
class TotoStairTest {
    private val table = Route.Table(doubleArrayOf(0.0, 1000.0), doubleArrayOf(0.0, 0.1), 0.026, 0.003, 0.008, 150, 8.0)

    /** The try (1-3) that lands within the stair's reach (0.004) when the first flick at [first] missed, or -1. */
    private fun tryThatHits(first: Double, stair: Double, away: Double) =
        AreaNav.stairSearch(away).indexOfFirst { abs(first + it - stair) <= 0.004 }.let { if (it < 0) -1 else it + 1 }

    // positions the runs measured (docs/knowledge-base/dungeons/toto-theater-world.md), with the streets' ends still wrong
    @Test fun theSearchReachesTheMeasuredMisses() {
        assertEquals(2, tryThatHits(0.655, 0.643, -1.0))
        assertEquals(1, tryThatHits(0.527, 0.536, 1.0))
    }

    @Test fun theRestOfACutHoldIsWhatWasNotSeenWalking() {
        // walking seen to 550 ms, 150 ms of it the battle lag: 400 ms of a slide planned over 400 ms, at fit 0.5
        assertEquals(0.04 - 0.5 * (0.0292 * 0.4 - 0.0050 * 0.4 - 0.0023), Route.cutRest(table, 0.5, 0.04, 100, 550, 400), 1e-9)
        // stopped at once: all of it is left
        assertEquals(0.04, Route.cutRest(table, 0.5, 0.04, 0, 0, 2000), 1e-9)
        // walked to the end: nothing (never negative)
        assertTrue(Route.cutRest(table, 1.0, 0.04, 100, 2000, 1900) == 0.0)
    }
}
