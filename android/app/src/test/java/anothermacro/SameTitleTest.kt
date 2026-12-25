package anothermacro

import anothermacro.logic.AreaNav
import anothermacro.logic.SameTitle
import anothermacro.logic.StartPick
import anothermacro.logic.Trial
import macroforge.Ocr
import macroforge.Point
import macroforge.Region
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SameTitleTest {
    /** A safe room, then three maps with one title. */
    private val likeness = listOf(0.2, 1.0, 1.0, 1.0)

    @Test fun arrivalTakesTheMapTheWayLeadsTo() {
        for (from in 1..2) assertEquals(from + 1, SameTitle.arrival(likeness, from, from + 1, 0.9))
        assertEquals(1, SameTitle.arrival(likeness, 0, 1, 0.9))
    }

    @Test fun arrivalWithoutAnExpectedMapStaysAsBefore() {
        assertEquals(1, SameTitle.arrival(likeness, 0, null, 0.9))
        assertNull(SameTitle.arrival(likeness, 1, null, 0.9))
        assertNull(SameTitle.arrival(listOf(0.2, 0.5), 0, 1, 0.9))
    }

    @Test fun aPartyStillAtTheWayOutHasNotArrived() {
        val exit = Point(0.483, 0.383)
        val next = Point(0.532, 0.621)
        assertTrue(SameTitle.stillAtExit(listOf(Point(0.49, 0.383)), exit, next))
        assertFalse(SameTitle.stillAtExit(listOf(Point(0.532, 0.621)), exit, next))
        assertFalse(SameTitle.stillAtExit(emptyList(), exit, next))
    }

    private val first = AreaNav.Layout(listOf(AreaNav.Seg(0.383, 0.374, 0.491), AreaNav.Seg(0.621, 0.443, 0.622)), emptyList())
    private val second = AreaNav.Layout(listOf(AreaNav.Seg(0.383, 0.446, 0.607), AreaNav.Seg(0.621, 0.394, 0.463)), emptyList())

    @Test fun theStreetsSayWhichMap() {
        val maps = listOf(1 to first, 2 to second)
        assertEquals(1, SameTitle.byStreets(maps, listOf(Point(0.38, 0.383)), AreaNav.Layout(first.segs, emptyList())))
        assertEquals(2, SameTitle.byStreets(maps, listOf(Point(0.6, 0.383)), AreaNav.Layout(second.segs, emptyList())))
    }

    @Test fun anUnclearPlaceIsNotGuessed() {
        val maps = listOf(1 to first, 2 to second)
        // a short piece of street that both maps have
        assertNull(SameTitle.byStreets(maps, listOf(Point(0.46, 0.383)), AreaNav.Layout(listOf(AreaNav.Seg(0.383, 0.45, 0.48)), emptyList())))
        assertNull(SameTitle.byStreets(maps, listOf(Point(0.46, 0.383)), null))
    }

    private fun line(text: String, x: Double, y: Double) = Ocr.Line(text, Region(x - 0.05, y - 0.02, 0.1, 0.04))

    @Test fun theClockStandsTopLeft() {
        assertEquals("13:23", Trial.clock(listOf(line("9:41", 0.9, 0.04), line("13:23", 0.08, 0.2))))
        assertNull(Trial.clock(listOf(line("13:23", 0.6, 0.2), line("Menu", 0.08, 0.2))))
    }

    @Test fun aTraderIsToldByItsWords() {
        assertTrue(Trial.trader("moon fragment exchange close"))
        assertTrue(Trial.trader("do you want to trade yes no"))
        assertFalse(Trial.trader("you obtained pale scarlet stone x700 ok"))
    }

    @Test fun thePaintingsPriceIsTheCurrencyWithItsAmount() {
        assertTrue(Trial.asksFee("Use 200 Rust-colored Magic Stones to take on the trial?", "Rust-colored Magic Stone", 200))
        assertTrue(Trial.asksFee("Rust-colored Magic Stone x200.", "Rust-colored Magic Stone", 200))
        assertFalse(Trial.asksFee("Use 1,200 Rust-colored Magic Stones?", "Rust-colored Magic Stone", 200))
        assertFalse(Trial.asksFee("Use 2000 Rust-colored Magic Stones?", "Rust-colored Magic Stone", 200))
        assertFalse(Trial.asksFee("Use 200 Chronos Stones?", "Rust-colored Magic Stone", 200))
    }

    @Test fun theStartIsTheOneByTheMarker() {
        val starts = listOf(Point(0.374, 0.798), Point(0.637, 0.798), Point(0.344, 0.328))
        assertEquals(1, StartPick.byMarker(starts, listOf(Point(0.62, 0.8))))
        assertEquals(2, StartPick.byMarker(starts, listOf(Point(0.344, 0.33))))
        assertNull(StartPick.byMarker(starts, listOf(Point(0.5, 0.5))))
        assertNull(StartPick.byMarker(starts, emptyList()))
    }
}
