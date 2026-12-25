package anothermacro

import anothermacro.logic.AnotherDungeon
import anothermacro.logic.LostSector
import anothermacro.logic.Trial
import macroforge.Ocr
import macroforge.Point
import macroforge.Region
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File

class LostSectorTest {
    private val spec = AnotherDungeon.spec(File(FullMacros.root, "macros/dungeon/homes-lost-atelier.yaml").readText(), "homes-lost-atelier", route = "glow")

    @Test
    fun theTitleTellsThePlace() {
        assertEquals(LostSector.Place.Entrance, LostSector.place("Painting Trial - Glow: Entrance"))
        assertEquals(LostSector.Place.Area(0), LostSector.place("Painting Trial - Glow: Combat Area A"))
        assertEquals(LostSector.Place.Area(1), LostSector.place("Painting Trial - Glow: Combat AreaB"))
        assertEquals(LostSector.Place.Depths, LostSector.place("Painting Trial - Glow: The Dungeon Depths"))
        assertNull(LostSector.place("Home's Lost Atelier"))
    }

    @Test
    fun theStoredLayoutAndDoorOrder() {
        assertEquals(listOf("Painting Trial - Glow: Combat Area A", "Painting Trial - Glow: Combat Area B",
            "Painting Trial - Glow: The Dungeon Depths"), spec.maps.drop(1).map { it.names.first() })
        assertEquals(listOf("L 1100", "R 1100"), spec.maps.mapNotNull { it.door })
        assertEquals(listOf(Point(0.417, 0.442), Point(0.632, 0.382)), spec.maps.flatMap { it.horrors })
        assertEquals("Where Light Does Not Fall", spec.needs?.story)
    }

    @Test
    fun scoreSums() {
        val s = spec.score!!
        assertEquals(2315, s.total(listOf(0, 0), boss = true))
        assertEquals(2665, s.total(listOf(2, 2), boss = true))
        assertEquals(2840, s.total(listOf(3, 3), boss = true))
        assertEquals(540, s.total(listOf(3), boss = true))
    }

    @Test
    fun theClockIsReadInBothForms() {
        fun clock(t: String) = Trial.clock(listOf(Ocr.Line(t, Region(0.03, 0.18, 0.1, 0.04))))
        assertEquals("5:00", clock("5:00"))
        assertEquals("05:00", clock("05m 00s"))
        assertEquals("4:07", clock("4m07s"))
        assertNull(clock("Lv 72"))
    }
}
