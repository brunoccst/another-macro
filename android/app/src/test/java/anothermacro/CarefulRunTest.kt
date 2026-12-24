package anothermacro

import anothermacro.logic.AnotherDungeon
import anothermacro.logic.AreaNav
import anothermacro.logic.CarefulRun
import anothermacro.logic.Route
import macroforge.Point
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The first run of an unchecked map: the line-up with the area map, the two ways, the walk and the caps. */
class CarefulRunTest {
    private val stored = AreaNav.Layout(
        listOf(AreaNav.Seg(0.39, 0.36, 0.62), AreaNav.Seg(0.50, 0.33, 0.66), AreaNav.Seg(0.61, 0.40, 0.58)),
        listOf(AreaNav.Link(0.43, 0.39, 0.50), AreaNav.Link(0.55, 0.50, 0.61)),
    )
    private val arrival = Point(0.56, 0.61)

    private fun assertFit(want: CarefulRun.Fit, got: CarefulRun.Found?) {
        assertNotNull(got)
        for (x in listOf(0.34, 0.50, 0.65)) assertEquals(want.x(x), got!!.fit.x(x), 0.006)
        for (y in listOf(0.39, 0.61)) assertEquals(want.y(y), got!!.fit.y(y), 0.012)
    }

    @Test fun storedValuesThatMatchStay() {
        val got = CarefulRun.fit(stored, stored, listOf(arrival), listOf(arrival))
        assertEquals(CarefulRun.SAME, got!!.fit)
    }

    @Test fun findsShiftAndZoom() {
        val phone = CarefulRun.Fit(1.08, 0.030, -0.015)
        val got = CarefulRun.fit(stored, phone.layout(stored), listOf(phone.at(arrival)), listOf(arrival))
        assertFit(phone, got)
    }

    @Test fun findsShiftFromTheExploredPartOnly() {
        val phone = CarefulRun.Fit(1.0, -0.036, 0.0)
        val all = phone.layout(stored)
        // the arrival street's right part and one stair up to the middle row
        val live = AreaNav.Layout(listOf(all.segs[2], AreaNav.Seg(all.segs[1].y, phone.x(0.50), phone.x(0.66))), listOf(all.links[1]))
        assertFit(phone, CarefulRun.fit(stored, live, listOf(phone.at(arrival)), listOf(arrival)))
    }

    @Test fun picksTheMarkerThatStandsOnTheStreets() {
        val got = CarefulRun.fit(stored, stored, listOf(Point(0.9, 0.2), arrival))
        assertEquals(arrival, got!!.party)
    }

    @Test fun nothingWhenUnsure() {
        // one piece of street with no stair and no known end: it fits anywhere
        val piece = AreaNav.Layout(listOf(AreaNav.Seg(0.50, 0.46, 0.52)), emptyList())
        assertNull(CarefulRun.fit(stored, piece, listOf(Point(0.49, 0.50))))
        // streets of another map
        val other = AreaNav.Layout(listOf(AreaNav.Seg(0.30, 0.10, 0.30), AreaNav.Seg(0.75, 0.70, 0.90)), emptyList())
        assertNull(CarefulRun.fit(stored, other, listOf(Point(0.2, 0.30))))
        // no party marker, and a party away from the way it must have come in at
        assertNull(CarefulRun.fit(stored, stored, emptyList()))
        assertNull(CarefulRun.fit(stored, stored, listOf(Point(0.35, 0.50)), listOf(arrival)))
    }

    @Test fun theWayAtThePartyIsTheArrival() {
        val ways = listOf(Point(0.34, 0.50), Point(0.57, 0.61))
        assertEquals(1, CarefulRun.arrivalWay(ways, Point(0.55, 0.61)))
        assertEquals(0, CarefulRun.arrivalWay(ways, Point(0.36, 0.50)))
        assertEquals(0, CarefulRun.arrivalWay(ways, null))
    }

    @Test fun plansOneWalkThroughEveryStop() {
        val table = Route.Table(doubleArrayOf(0.0, 1000.0), doubleArrayOf(0.0, 0.03), 0.03, 0.003, 0.008, 0, 8.0)
        val path = CarefulRun.path(stored, table, arrival, listOf("chest 1" to Point(0.37, 0.39), "chest 2" to Point(0.63, 0.50)), Point(0.34, 0.50))!!
        assertEquals(listOf("chest 2", "chest 1", "exit"), path.map { it.target })
        assertEquals(listOf(1, 0, null), path.map { it.chest })
        assertTrue(path.all { it.steps.isNotEmpty() })
        assertNull(CarefulRun.path(stored, table, arrival, listOf("chest 1" to Point(0.5, 0.2)), null))
    }

    @Test fun manyStopsStillGetTheShortestOrder() {
        val table = Route.Table(doubleArrayOf(0.0, 1000.0), doubleArrayOf(0.0, 0.03), 0.03, 0.003, 0.008, 0, 8.0)
        // nine stops on one street, the party in the middle: all of the near side first, then all of the far side
        val street = AreaNav.Layout(listOf(AreaNav.Seg(0.50, 0.30, 0.70)), emptyList())
        val xs = listOf(0.52, 0.32, 0.56, 0.36, 0.60, 0.40, 0.64, 0.44, 0.68)
        val path = CarefulRun.path(street, table, Point(0.46, 0.50), xs.mapIndexed { i, x -> "chest ${i + 1}" to Point(x, 0.50) }, Point(0.70, 0.50))!!
        assertEquals(listOf(0.44, 0.40, 0.36, 0.32, 0.52, 0.56, 0.60, 0.64, 0.68), path.dropLast(1).map { xs[it.chest!!] })
    }

    private fun chestMap(mission: Boolean = false, chests: List<Point> = listOf(Point(0.40, 0.50))) = AnotherDungeon.MapSpec(
        listOf("x"), stored, chests, Point(0.34, 0.50), false, sparkleIcons = true, missionSparkles = mission)

    @Test fun onlyAMapWithChestsAndMovingSparklesPlansBothTogether() {
        assertTrue(AnotherDungeon.mixes(chestMap()))
        assertFalse(AnotherDungeon.mixes(chestMap(chests = emptyList())))
        assertFalse(AnotherDungeon.mixes(chestMap(mission = true)))
    }

    @Test fun aChestsOwnIconIsNoSparkle() {
        // bag icons are drawn a little above their street; the first one is the chest's
        val spots = AnotherDungeon.sparkleSpots(chestMap(), listOf(Point(0.401, 0.473), Point(0.55, 0.473), Point(0.55, 0.30)))
        assertEquals(listOf(Point(0.55, 0.50)), spots)
    }

    @Test fun leavesOutAnExitNoStreetLeadsTo() {
        val table = Route.Table(doubleArrayOf(0.0, 1000.0), doubleArrayOf(0.0, 0.03), 0.03, 0.003, 0.008, 0, 8.0)
        val path = CarefulRun.path(stored, table, arrival, listOf("chest 1" to Point(0.37, 0.39)), Point(0.5, 0.2))!!
        assertEquals(listOf("chest 1"), path.map { it.target })
    }

    @Test fun repeatsAreCapped() {
        val exit = CarefulRun.Caps(0)
        repeat(3) { assertNull(exit.exitRound()) }
        assertNotNull(exit.exitRound())
        val sweep = CarefulRun.Caps(0)
        repeat(2) { assertNull(sweep.sweepRound()); sweep.sweepFoundNothing() }
        assertNotNull(sweep.sweepRound())
        val found = CarefulRun.Caps(0)
        repeat(4) { assertNull(found.sweepRound()) }
        assertNotNull(found.sweepRound())
        val steps = CarefulRun.Caps(0)
        repeat(3) { assertNull(steps.stepsRound()) }
        assertNotNull(steps.stepsRound())
    }

    @Test fun battlesAreLeftOutOfTheMapTime() {
        val caps = CarefulRun.Caps(1_000)
        assertNull(caps.time(1_000 + 600_000, 0))
        assertNotNull(caps.time(1_000 + 600_001, 0))
        assertNull(caps.time(1_000 + 900_000, 300_000))
    }

    @Test fun anUnknownTitleAfterAnExitIsTheNextMap() {
        assertTrue(AnotherDungeon.unknownIsNext("Old Mine - Deep Shaft", named = true, leftNamed = true, leftTitle = "Old Mine - Entrance"))
        // the map just left, a dungeon map without the dungeon's name, and a scrap of text
        assertFalse(AnotherDungeon.unknownIsNext("Old Mine - Entrance", named = true, leftNamed = true, leftTitle = "Old Mine - Entrance"))
        assertFalse(AnotherDungeon.unknownIsNext("Obtained Potion", named = false, leftNamed = true, leftTitle = "Old Mine - Entrance"))
        assertFalse(AnotherDungeon.unknownIsNext("abc", named = false, leftNamed = false, leftTitle = "Entrance Hall"))
    }

    @Test fun readsTheNewKeysAndLeavesCheckedMapsAsBefore() {
        val data = mapOf("name" to "Old Mine", "era" to "Present", "tested" to false, "maps" to listOf(mapOf(
            "names" to listOf("Entrance"), "unchecked" to true, "ways" to listOf(listOf(0.34, 0.5), listOf(0.57, 0.61)),
            "segs" to listOf(listOf(0.5, 0.33, 0.66)), "links" to emptyList<Any>())))
        val spec = AnotherDungeon.spec(data, "old-mine")
        assertFalse(spec.tested)
        assertTrue(spec.maps[0].unchecked)
        assertEquals(2, spec.maps[0].ways.size)
        val moved = spec.maps[0].fitted(CarefulRun.Fit(1.1, 0.02, 0.0))
        assertEquals(0.5 + 1.1 * (0.34 - 0.5) + 0.02, moved.ways[0].x, 1e-9)
        assertEquals(1.1, moved.walkScale, 1e-9)
        val old = AnotherDungeon.spec(mapOf("name" to "Old Mine", "era" to "Present", "maps" to listOf(mapOf("names" to listOf("Entrance")))), "old-mine")
        assertTrue(old.tested)
        assertFalse(old.maps[0].unchecked)
    }

    /** [stored] as a drawing would hold it: pixels, on a screen [aspect] times as wide as high. */
    private val aspect = 2.2
    private val drawn = CarefulRun.Fit(1.0 / 0.0006, 0.0, 0.0, 1.0 / aspect, 0.0).let { f ->
        AreaNav.Layout(stored.segs.map { AreaNav.Seg(f.y(it.y), f.x(it.x1), f.x(it.x2)) }, stored.links.map { AreaNav.Link(f.x(it.x), f.y(it.y1), f.y(it.y2)) })
    }

    @Test fun placesADrawingOnTheStreets() {
        val way = Point(arrival.x / 0.0006, drawn.segs[2].y)
        val got = CarefulRun.fitPicture(drawn, stored, listOf(arrival), listOf(way), aspect)
        assertNotNull(got)
        for (i in stored.segs.indices) {
            assertEquals(stored.segs[i].y, got!!.fit.y(drawn.segs[i].y), 0.012)
            assertEquals(stored.segs[i].x1, got.fit.x(drawn.segs[i].x1), 0.008)
        }
    }

    @Test fun noPlaceForADrawingOnOtherStreets() {
        val other = AreaNav.Layout(listOf(AreaNav.Seg(0.30, 0.10, 0.20), AreaNav.Seg(0.75, 0.70, 0.90)), emptyList())
        assertNull(CarefulRun.fitPicture(drawn, other, listOf(Point(0.15, 0.30)), emptyList(), aspect))
    }

    // a drawing in picture pixels, and where a phone might draw it
    private val marsh = AreaNav.Layout(
        listOf(AreaNav.Seg(115.0, 179.0, 375.0), AreaNav.Seg(200.0, 128.0, 486.0), AreaNav.Seg(284.0, 154.0, 325.0), AreaNav.Seg(284.0, 359.0, 566.0)),
        listOf(AreaNav.Link(320.0, 115.0, 200.0), AreaNav.Link(192.0, 200.0, 284.0), AreaNav.Link(269.0, 200.0, 284.0),
            AreaNav.Link(372.0, 200.0, 284.0), AreaNav.Link(449.0, 200.0, 284.0)),
    )
    private val marshDoors = listOf(Point(524.0, 284.0), Point(218.0, 115.0))
    private val phoneAspect = 2340.0 / 1080.0
    private val marshPlaced = CarefulRun.Fit(0.00062, 0.29, 0.10, phoneAspect, 0.0)

    @Test fun oneWalkedStreetSaysWhereTheStairsAre() {
        val street = marshPlaced.layout(marsh).segs[3]
        val spot = marshPlaced.at(marshDoors[0])
        val fits = CarefulRun.streetFits(marsh, street, spot, marshDoors, phoneAspect)
        assertTrue(fits.isNotEmpty())
        val stairs = CarefulRun.stairsOn(marsh, street, fits)
        for (x in listOf(372.0, 449.0)) assertTrue(stairs.any { it.up && kotlin.math.abs(it.x - marshPlaced.x(x)) < 0.006 })
        assertFalse(stairs.any { !it.up })
    }

    @Test fun aDrawingIsPlacedOnceASecondStreetShows() {
        val all = marshPlaced.layout(marsh)
        val live = AreaNav.Layout(listOf(all.segs[3], all.segs[1]), listOf(all.links[3], all.links[4]))
        val got = CarefulRun.fitPicture(marsh, live, listOf(marshPlaced.at(marshDoors[0])), marshDoors, phoneAspect)
        assertNotNull(got)
        for (p in listOf(Point(179.0, 115.0), Point(486.0, 200.0), Point(154.0, 284.0))) {
            assertEquals(marshPlaced.x(p.x), got!!.fit.x(p.x), 0.008)
            assertEquals(marshPlaced.y(p.y), got.fit.y(p.y), 0.018)
        }
    }

    @Test fun thePartyAtAStoredWayInNeedsNoStreets() {
        assertEquals(CarefulRun.SAME, CarefulRun.atDoor(listOf(Point(0.9, 0.2), Point(0.562, 0.611)), listOf(arrival))!!.fit)
        assertNull(CarefulRun.atDoor(listOf(Point(0.54, 0.61)), listOf(arrival)))
        assertNull(CarefulRun.atDoor(listOf(Point(0.56, 0.50)), listOf(arrival)))
        assertNull(CarefulRun.atDoor(listOf(arrival), emptyList()))
    }

    /** The Man-eating Marsh drawings as they were before their placement was stored, with the placements runs measured. */
    private class Drawing(val layout: AreaNav.Layout, val ways: List<Point>, val measured: CarefulRun.Fit)

    private fun drawing(rows: List<Triple<Double, Double, Double>>, links: List<Triple<Double, Double, Double>>, ways: List<Point>, s: Double, dx: Double, dy: Double) =
        Drawing(AreaNav.Layout(rows.map { AreaNav.Seg(it.first, it.second, it.third) }, links.map { AreaNav.Link(it.first, it.second, it.third) }),
            ways, CarefulRun.Fit(s, dx, dy, 1024.0 / 461.0, 0.0))

    private fun t(a: Int, b: Int, c: Int) = Triple(a.toDouble(), b.toDouble(), c.toDouble())

    private val drawings = listOf(
        drawing(listOf(t(115, 179, 375), t(200, 128, 486), t(284, 154, 325), t(284, 359, 566)),
            listOf(t(320, 115, 200), t(192, 200, 284), t(269, 200, 284), t(372, 200, 284), t(449, 200, 284)),
            listOf(Point(524.0, 284.0), Point(218.0, 115.0)), 6.338165e-4, 0.2807932, 0.2180469),
        drawing(listOf(t(115, 304, 513), t(200, 279, 409), t(200, 443, 590), t(284, 149, 331), t(284, 383, 538)),
            listOf(t(343, 115, 200), t(472, 115, 200), t(292, 200, 284), t(396, 200, 284), t(525, 200, 284)),
            listOf(Point(179.0, 284.0), Point(493.0, 284.0)), 5.910697e-4, 0.2819781, 0.2368394),
        drawing(listOf(t(115, 149, 356), t(115, 391, 486), t(200, 158, 279), t(200, 331, 589), t(284, 201, 425)),
            listOf(t(188, 115, 200), t(344, 115, 200), t(447, 115, 200), t(240, 200, 284), t(369, 200, 284)),
            listOf(Point(228.0, 115.0), Point(551.0, 200.0)), 7.288082e-4, 0.2308614, 0.1756223),
    )

    @Test fun theWayInAndTheMiddleOfTheMapPlaceADrawing() {
        for (d in drawings) for (way in d.ways) {
            val got = CarefulRun.fitCentred(d.layout, null, d.measured.at(way), d.ways, 1024.0 / 461.0)
            assertNotNull("way $way", got)
            for (x in listOf(150.0, 560.0)) assertEquals(d.measured.x(x), got!!.fit.x(x), 0.006)
            for (y in listOf(115.0, 284.0)) assertEquals(d.measured.y(y), got!!.fit.y(y), 0.012)
        }
    }

    @Test fun aDrawingIsNotPlacedFromTheMiddleOrAWrongSpot() {
        val d = drawings[0]
        assertNull(CarefulRun.fitCentred(d.layout, null, Point(0.51, 0.47), d.ways, 1024.0 / 461.0))
        // the right x of a way in, a height no row has there
        val p = d.measured.at(d.ways[0])
        assertNull(CarefulRun.fitCentred(d.layout, null, Point(p.x, p.y - 0.15), d.ways, 1024.0 / 461.0))
        // a walked street that does not lie on the result
        val off = AreaNav.Layout(listOf(AreaNav.Seg(0.30, 0.30, 0.45)), emptyList())
        assertNull(CarefulRun.fitCentred(d.layout, off, p, d.ways, 1024.0 / 461.0))
    }
}
