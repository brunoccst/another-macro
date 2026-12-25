package anothermacro

import macroforge.*

import anothermacro.logic.AreaNav
import anothermacro.logic.Route
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The part of a route hold that needs no phone: what is left of a hold once the party is read on the map. */
class RouteHoldTest {
    private val table = Route.Table(doubleArrayOf(0.0, 1000.0), doubleArrayOf(0.0, 0.1), 0.026, 0.003, 0.008, 0, 8.0)

    @Test fun theRestOfAHoldIsWhatTheMapShowsStillToWalk() {
        assertEquals(0.05, Route.restOfHold(table, 1000, Point(0.2, 0.5), Point(0.25, 0.5)), 1e-9)
        // walking left counts the distance, not the direction
        assertEquals(0.07, Route.restOfHold(table, 1000, Point(0.5, 0.5), Point(0.47, 0.5)), 1e-9)
        // already past the goal: nothing (negative) is left
        assertTrue(Route.restOfHold(table, 500, Point(0.2, 0.5), Point(0.3, 0.5)) < table.minWalk)
    }

    @Test fun thePauseCheckIsOffNearTheMapsEdgesAndWhereTheCameraStops() {
        val l = AreaNav.Layout(listOf(AreaNav.Seg(0.5, 0.2, 0.8), AreaNav.Seg(0.3, 0.3, 0.7)), emptyList())
        assertTrue(Route.pauseCheck(l, 0.4, 0.5))
        assertFalse(Route.pauseCheck(l, 0.23, 0.5))
        assertFalse(Route.pauseCheck(l, 0.5, 0.77))
        try {
            Route.cameraEdge = true
            assertFalse(Route.pauseCheck(l, 0.4, 0.5))
            Route.cameraEdge = false
            Route.cameraLags = true
            assertFalse(Route.pauseCheck(l, 0.4, 0.5))
        } finally { Route.cameraEdge = false; Route.cameraLags = false }
    }
}
