package anothermacro

import anothermacro.logic.AnotherDungeon
import anothermacro.logic.CarefulRun
import anothermacro.logic.Rucyana
import macroforge.Point
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Ruins of Rucyana: the layouts are read from the macro file, and what a box or a spot means. */
class RucyanaTest {
    private val repo = generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "macros").isDirectory }
    private val spec = AnotherDungeon.spec(File(repo, "macros/dungeon/ruins-of-rucyana.yaml").readText(), "ruins-of-rucyana")

    @Test fun threeLayoutsWithAStoredTourPerCorner() {
        assertEquals(listOf(1, 2, 3), spec.layouts.map { it.id })
        for (v in spec.layouts) {
            assertEquals(4, v.map.ways.size)
            assertTrue(v.map.picture)
            assertEquals(4, v.tours.size)
            for (t in v.tours) assertEquals((1..v.map.chests.size).toList(), t.sorted())
        }
    }

    @Test fun aLayoutSeenAtASmallerZoomIsFound() {
        // the drawing as the screen of a 2:1 phone would show it: moved, a little smaller, rows by the screen's height
        val v = spec.layouts[0]
        val aspect = 2.2
        val shown = CarefulRun.Fit(0.5, 0.25, 0.1, aspect, 0.0).layout(v.map.layout!!)
        val party = shown.segs.first().let { Point((it.x1 + it.x2) / 2, it.y) }
        assertNotNull(CarefulRun.fitPicture(v.map.layout!!, shown, listOf(party), emptyList(), aspect, Rucyana.MIN_ROW_GAP, Rucyana.MAX_ROW_GAP))
    }

    @Test fun boxes() {
        assertEquals(Rucyana.Box.TELEPORT, Rucyana.box("Will you use the teleporter? Yes No", false))
        assertEquals(Rucyana.Box.CONDITION, Rucyana.box("Flip all the switches to open this door", false))
        assertEquals(Rucyana.Box.OTHER, Rucyana.box("Smashy Hammer: 5 Rucyanan Ingots", true))
        assertEquals(Rucyana.Box.OTHER, Rucyana.box("Hello there", false))
    }

    @Test fun jumpsAndNearest() {
        assertTrue(Rucyana.jumped(Point(0.4, 0.5), Point(0.4, 0.27)))
        assertTrue(!Rucyana.jumped(Point(0.4, 0.5), Point(0.46, 0.5)))
        assertEquals(1, Rucyana.nearest(listOf(Point(0.3, 0.2), Point(0.6, 0.7)), Point(0.55, 0.68)))
    }
}
