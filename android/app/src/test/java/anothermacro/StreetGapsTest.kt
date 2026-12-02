package anothermacro

import anothermacro.logic.AnotherDungeon
import anothermacro.logic.AreaNav
import macroforge.Point
import org.junit.Assert.assertEquals
import org.junit.Test

/** The street gaps a dungeon's data lists are cut out of a layout; nothing else changes. */
class StreetGapsTest {
    private val layout = AreaNav.Layout(
        listOf(AreaNav.Seg(0.5, 0.3, 0.7), AreaNav.Seg(0.6, 0.3, 0.7)),
        listOf(AreaNav.Link(0.35, 0.5, 0.6)),
    )

    @Test fun aGapSplitsItsRowOnly() {
        val cut = AnotherDungeon.cutGaps(layout, listOf(Triple(0.5, 0.45, 0.5)))
        val row = cut.segs.filter { it.y == 0.5 }.sortedBy { it.x1 }
        assertEquals(2, row.size)
        assertEquals(0.45, row[0].x2, 1e-9)
        assertEquals(0.5, row[1].x1, 1e-9)
        assertEquals(1, cut.segs.count { it.y == 0.6 })
        assertEquals(layout.links, cut.links)
    }

    @Test fun noGapsLeavesTheLayoutAlone() {
        assertEquals(layout.segs, AnotherDungeon.cutGaps(layout, emptyList()).segs)
    }

    @Test fun aGapAtTheEndOnlyShortensTheStreet() {
        val cut = AnotherDungeon.cutGaps(layout, listOf(Triple(0.5, 0.6, 0.75)))
        assertEquals(1, cut.segs.count { it.y == 0.5 })
        assertEquals(0.6, cut.segs.first { it.y == 0.5 }.x2, 1e-9)
    }

    @Test fun aStairLandingInsideAGapKeepsAStub() {
        val cut = AnotherDungeon.cutGaps(layout, listOf(Triple(0.5, 0.3, 0.4)))
        assertEquals(true, cut.segs.any { it.y == 0.5 && it.x1 < 0.35 && it.x2 > 0.35 })
        val off = AnotherDungeon.cutGaps(layout, listOf(Triple(0.502, 0.3, 0.4)))
        assertEquals(true, off.segs.any { it.y == 0.5 && it.x1 < 0.35 && it.x2 > 0.35 })
        assertEquals(false, cut.segs.any { it.y == 0.5 && it.x1 < 0.31 })
    }

    @Test fun aStubJoinsTheTouchedPiecesIntoOneStreet() {
        val cut = AnotherDungeon.cutGaps(layout, listOf(Triple(0.5, 0.345, 0.357)))
        val row = cut.segs.filter { it.y == 0.5 }
        assertEquals(1, row.size)
        assertEquals(0.7, row[0].x2, 1e-9)
    }

    @Test fun aStairLandsOnTheNearestPieceNotTheFirstWithinReach() {
        val l = AreaNav.Layout(
            listOf(AreaNav.Seg(0.5, 0.3, 0.59), AreaNav.Seg(0.5, 0.608, 0.7), AreaNav.Seg(0.6, 0.3, 0.7)),
            listOf(AreaNav.Link(0.61, 0.5, 0.6)),
        )
        // from the west piece the east piece (and the stair on it) is not reachable
        assertEquals(null, AreaNav.moves(l, Point(0.5, 0.5), Point(0.65, 0.6)))
        // from the east piece it is
        assertEquals(true, AreaNav.moves(l, Point(0.65, 0.5), Point(0.65, 0.6)) != null)
    }
}
