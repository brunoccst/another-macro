package anothermacro

import macroforge.Region
import macroforge.Ocr
import macroforge.Point
import macroforge.logic.MapLocate
import anothermacro.logic.DungeonDoor
import anothermacro.logic.KnownDoors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The stored door list and the reading of the dungeon-door macro's stop reason. */
class DungeonDoorTest {
    private val seed = "Sea of Ice: {era: Antiquity, area: Glacial Place}\n" +
        "Burning Beast King's Castle: {era: Present, area: Parallel Time Layer, label: Burning Beast King's}\n" +
        "Phantom Crystal Dimension: {era: \"???\", continent: Illusion World, label: Phantom Crystal, max_x: 0.9}\n" +
        "No era here: {area: Somewhere}\n"

    @Test fun seedHoldsEveryFieldOfADoor() {
        val doors = KnownDoors.parseSeed(seed).associateBy { it.dungeon }
        assertEquals(3, doors.size)   // an entry without an era is no door
        assertEquals("Antiquity", doors.getValue("Sea of Ice").era)
        assertEquals("Glacial Place", doors.getValue("Sea of Ice").area)
        assertNull(doors.getValue("Sea of Ice").continent)
        assertEquals("Burning Beast King's", doors.getValue("Burning Beast King's Castle").label)
        val phantom = doors.getValue(DungeonDoor.PHANTOM)
        assertEquals("???", phantom.era)
        assertEquals("Illusion World", phantom.continent)
        assertEquals(0.9, phantom.maxX!!, 1e-9)
    }

    @Test fun anotherDungeonsLabelIsNotAPartOfTheWantedOne() {
        fun line(text: String) = Ocr.Line(text, Region(0.5, 0.5, 0.1, 0.04))
        val wants = arrayOf("The Riftbreaker")
        val others = listOf("The Riftbreaker", "Riftbreaker Ark")
        val words = listOf("riftbreaker")
        assertNull(DungeonDoor.partOf(listOf(line("Riftbreaker Ark")), words, wants, others))
        val half = listOf(line("Riftbreaker Ark"), line("Riftbrea ker"), line("e Riftbreaker"))
        assertEquals("e Riftbreaker", DungeonDoor.partOf(half, words, wants, others)?.text)
        // a label two dungeons share (a tile under two icons) is still the wanted one
        assertEquals("Area 1", DungeonDoor.partOf(listOf(line("Area 1")), listOf("area"), arrayOf("Area 1"), listOf("Area 1", "Area 2"))?.text)
    }

    @Test fun seedPanIsReadAsDrags() {
        val d = KnownDoors.parseSeed("Sea of Ice: {era: Antiquity, pan: [[0.6, 0.43, 0.25, 0.5]]}").single()
        assertEquals(1, d.pan!!.size)
        assertEquals(0.25, d.pan!![0].to.x, 1e-9)
    }

    @Test fun aFoundLabelsSpotIsToldByTheOthers() {
        fun line(text: String, x: Double, y: Double) = Ocr.Line(text, Region(x - 0.05, y - 0.02, 0.1, 0.04))
        val maps = mapOf(
            "Migleina Continent" to listOf(MapLocate.Known("baruoki", Point(0.5, 0.5)), MapLocate.Known("unigan", Point(0.3, 0.6))),
            "Garulea Continent" to listOf(MapLocate.Known("nilva", Point(0.4, 0.4))),
        )
        val found = line("Toto Theater World", 0.6, 0.4)
        // the view shows the Migleina map moved by (-0.2, 0.1)
        val before = listOf(line("Baruoki", 0.3, 0.6), line("Unigan", 0.1, 0.7), found)
        val (continent, at) = DungeonDoor.spotOf(before, found, maps)!!
        assertEquals("Migleina Continent", continent)
        assertEquals(0.8, at.x, 1e-9)
        assertEquals(0.3, at.y, 1e-9)
        // one label in view can't tell the view, and a label that moved since the read is another view
        assertNull(DungeonDoor.spotOf(listOf(line("Baruoki", 0.3, 0.6), found), found, maps))
        assertNull(DungeonDoor.spotOf(before.dropLast(1), found, maps))
    }

    @Test fun aLabelOfSymbolsIsNotTakenForEveryLine() {
        fun line(text: String, y: Double) = Ocr.Line(text, Region(0.35, y - 0.02, 0.1, 0.04))
        val wants = arrayOf("???")
        assertFalse(DungeonDoor.readable(wants))
        assertTrue(DungeonDoor.readable(arrayOf("Glacial Place")))
        // the era tab of the same name and other lines are left alone
        val lines = listOf(line("???", 0.23), line("Another Dungeon", 0.4), line("???", 0.6))
        assertEquals(0.6, DungeonDoor.symbolLabel(lines, wants, 0.8)!!.center.y, 1e-9)
        assertNull(DungeonDoor.symbolLabel(lines.take(2), wants, 0.8))
    }

    @Test fun stopReasonIsRead() {
        val ok = DungeonDoor.Via("at Sea of Ice's door panel")
        assertTrue(ok.ok); assertFalse(ok.held); assertNull(ok.searched)
        val searched = DungeonDoor.Via("at Sea of Ice's door panel (searched: door map searched for Sea of Ice)")
        assertTrue(searched.ok)
        assertEquals("door map searched for Sea of Ice", searched.searched)
        assertTrue(DungeonDoor.Via("white key held").held)
        val missing = DungeonDoor.Via("failed: Toto Theater World not on the Future map: x")
        assertFalse(missing.ok); assertTrue(missing.notFound)
        assertFalse(DungeonDoor.Via("failed: the door didn't open the Another Dungeon map: x").notFound)
    }

    @Test fun theSwitchBehindAnIconIsReadBySpot() {
        fun line(text: String, x: Double, y: Double) = Ocr.Line(text, Region(x - 0.05, y - 0.02, 0.1, 0.04))
        val title = line("Sealed Realm - Very Hard", 0.34, 0.15)
        assertEquals("Hard", DungeonDoor.difficultySwitch(listOf(title, line("Hard", 0.77, 0.15)))?.text)
        assertEquals("Very Hard", DungeonDoor.difficultySwitch(listOf(line("Very Hard", 0.77, 0.18)))?.text)
        assertEquals(null, DungeonDoor.difficultySwitch(listOf(title)))
        // the arrows icon read as a letter in front (seen on the phone)
        assertEquals("Very Hard", DungeonDoor.switchLevel("o Very Hard"))
        assertEquals("Hard", DungeonDoor.switchLevel("o Hard"))
    }

    @Test fun macroOptionsCarryTheDoor() {
        val p = DungeonDoor.Door("Sea of Ice", "Antiquity", null, "Glacial Place", null).params(true, false)
        assertEquals("Sea of Ice", p["dungeon"]); assertEquals("false", p["white_key_check"])
        assertEquals("Glacial Place", p["area"]); assertEquals("", p["label"]); assertEquals("true", p["go_to_door"])
    }
}
