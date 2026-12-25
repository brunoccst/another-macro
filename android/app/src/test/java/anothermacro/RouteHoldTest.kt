package anothermacro

import macroforge.*

import anothermacro.logic.AreaNav
import anothermacro.logic.Route
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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

    // a view that stood still looks the same for a pause of the game and for a camera that stopped: the map read tells them apart
    @Test fun aRealPauseWalksWhatTheReadShowsIsLeft() {
        assertEquals(0.037, Route.leftAfterStill(0.593, 0.556, 1, 0.037)!!, 1e-9)
        assertEquals(0.037, Route.leftAfterStill(0.556, 0.593, -1, 0.037)!!, 1e-9)
    }

    @Test fun aStoppedCameraWalksNothingMore() {
        // the party is at the goal, or past it
        assertEquals(0.0, Route.leftAfterStill(0.538, 0.538, 1, 0.017)!!, 1e-9)
        assertEquals(0.0, Route.leftAfterStill(0.538, 0.555, 1, 0.017)!!, 1e-9)
        assertEquals(0.0, Route.leftAfterStill(0.433, 0.420, -1, 0.017)!!, 1e-9)
    }

    @Test fun withNoBelievableReadNothingIsWalked() {
        assertNull(Route.leftAfterStill(0.593, null, 1, 0.037))
        assertNull(Route.leftAfterStill(0.593, 0.45, 1, 0.037))
    }

    private val street = AreaNav.Layout(listOf(AreaNav.Seg(0.671, 0.496, 0.689)), emptyList())
    private fun zoomed(scale: Double) = Route.Table(doubleArrayOf(0.0, 1000.0), doubleArrayOf(0.0, 0.1 * scale), 0.026, 0.003, 0.008, 0, 8.0, scale = scale)

    @Test fun aChestTheWallLeavesOutOfReachIsSteppedBackTo() {
        val wall = Point(0.495, 0.671)
        assertTrue(Route.chestOffWall(street, zoomed(0.64), wall, Point(0.505, 0.671)))
        // at scale 1 the "!" shows from the wall: no step
        assertFalse(Route.chestOffWall(street, zoomed(1.0), wall, Point(0.505, 0.671)))
        // not against the wall, or the chest within reach of it: no step
        assertFalse(Route.chestOffWall(street, zoomed(0.64), Point(0.6, 0.671), Point(0.611, 0.671)))
        assertFalse(Route.chestOffWall(street, zoomed(0.64), wall, Point(0.501, 0.671)))
    }

    @Test fun aReadPastAChestTurnsBackOnceItIsOutOfReach() {
        // walked left, the map shows the party 0.009 past the chest
        assertTrue(Route.readAtChest(0.009, -1.0, 1.0, false))
        assertFalse(Route.readAtChest(0.009, -1.0, 0.64, false))
        // against the wall there is nowhere further to go: always back
        assertFalse(Route.readAtChest(0.009, -1.0, 1.0, true))
        assertTrue(Route.readAtChest(0.003, -1.0, 0.64, true))
    }
}
