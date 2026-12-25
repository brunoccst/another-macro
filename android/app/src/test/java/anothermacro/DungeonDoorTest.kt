package anothermacro

import macroforge.Region
import macroforge.Ocr
import macroforge.Point
import macroforge.logic.MapLocate
import anothermacro.logic.DungeonDoor
import anothermacro.logic.KnownDoors
import anothermacro.logic.Teleport
import macroforge.logic.MapSweep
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

    @Test fun aWordSharedWithAnotherKindOfNameStillTellsSiblingsApart() {
        fun line(text: String) = Ocr.Line(text, Region(0.3, 0.5, 0.2, 0.04))
        val crystal = "Antiquity Zerberiya Continent: Crystal"
        val others = listOf(crystal, "Antiquity Zerberiya Continent: Thunder", "Antiquity Zerberiya Continent: Shade", "Phantom Crystal Dimension")
        val words = listOf("antiquity", "zerberiya", "continent", "crystal")
        assertEquals(listOf("crystal"), DungeonDoor.ownWords(words, arrayOf(crystal), others))
        assertNull(DungeonDoor.partOf(listOf(line("Antiquity Zerberiya")), words, arrayOf(crystal), others))
        assertFalse(DungeonDoor.hasOwnWord("Antiquity Zerberiya Continent", arrayOf(crystal), others))
        assertTrue(DungeonDoor.hasOwnWord("Antiquity Zerberiya Continent: Crysta1", arrayOf(crystal), others))
        // a shorter map label of its own is never held to the dungeon's words
        assertTrue(DungeonDoor.hasOwnWord("Ephemeral", arrayOf("Ephemeral Time Space", "Ephemeral"), listOf("Transitory Time Space")))
    }

    @Test fun aSiblingsLabelIsNotTheWantedOne() {
        val crystal = "Antiquity Zerberiya Continent: Crystal"
        val thunder = "Antiquity Zerberiya Continent: Thunder"
        val shade = "Antiquity Zerberiya Continent: Shade"
        val others = listOf(crystal, thunder, shade)
        assertFalse(DungeonDoor.isLabelOf(thunder, arrayOf(crystal), others))
        assertFalse(DungeonDoor.isLabelOf(thunder, arrayOf(shade), others))
        assertTrue(DungeonDoor.isLabelOf(crystal, arrayOf(crystal), others))
    }

    @Test fun seedPanIsReadAsDrags() {
        val d = KnownDoors.parseSeed("Sea of Ice: {era: Antiquity, pan: [[0.6, 0.43, 0.25, 0.5]]}").single()
        assertEquals(1, d.pan!!.size)
        assertEquals(0.25, d.pan!![0].to.x, 1e-9)
    }

    @Test fun aFoundLabelsSpotIsItsPlaceOnScreenLessTheOffset() {
        val at = DungeonDoor.spotAt(Point(0.6, 0.4), Point(-0.2, 0.1))
        assertEquals(0.8, at.x, 1e-9)
        assertEquals(0.3, at.y, 1e-9)
    }

    @Test fun aSeedSpotBelongsToTheDoorsContinent() {
        val d = KnownDoors.parseSeed("Dogma Tower: {era: Present, continent: Migleina Continent, map: [1.04, -0.05]}").single()
        assertEquals(Point(1.04, -0.05), d.map)
        assertEquals("Migleina Continent", d.mapContinent)
    }

    @Test fun aMisreadSymbolLabelCountsOnlyAtItsStoredSpot() {
        fun line(text: String, x: Double) = Ocr.Line(text, Region(x - 0.05, 0.58, 0.1, 0.04))
        val wants = arrayOf("???")
        assertNull(DungeonDoor.symbolLabel(listOf(line("??", 0.4)), wants, 0.8))
        assertNull(DungeonDoor.symbolLabel(listOf(line("??", 0.4)), wants, 0.8, Point(0.7, 0.6)))
        assertEquals("??", DungeonDoor.symbolLabel(listOf(line("??", 0.4)), wants, 0.8, Point(0.42, 0.6))?.text)
    }

    @Test fun namesThatStartAlikeAreDraggedToOnlyByTheirOwnWord() {
        fun line(text: String, y: Double) = Ocr.Line(text, Region(0.3, y, 0.2, 0.04))
        val crystal = "Antiquity Zerberiya Continent: Crystal"
        val others = listOf(crystal, "Antiquity Zerberiya Continent: Thunder", "Antiquity Zerberiya Continent: Shade")
        val words = listOf("antiquity", "zerberiya", "continent", "crystal")
        val shared = listOf(line("Antiquity Zerberiya", 0.5))
        assertNull(DungeonDoor.partOf(shared, words, arrayOf(crystal), others))
        val own = shared + line("Continent: Crystal", 0.55)
        assertEquals("Continent: Crystal", DungeonDoor.partOf(own, words, arrayOf(crystal), others)?.text)
    }

    /** The door map as recorded: labels at their spots, a drag that starts on one does nothing, edges stop it. */
    private class Sim(var off: Point, val labels: List<MapLocate.Known>, val minX: Double, val maxX: Double,
                      val minY: Double, val maxY: Double) : MapSweep.View {
        var tries = 0
        private var last: Point? = null
        override fun read() = labels.map { Ocr.Line(it.name, Region(it.at.x + off.x - 0.07, it.at.y + off.y - 0.025, 0.14, 0.05)) }
            .filter { it.center.x in 0.05..0.95 && it.center.y in 0.2..0.95 }
        override fun shift() = last
        override fun drag(from: Point, to: Point): Boolean {
            tries++
            if (read().any { it.box.contains(from) }) return false
            val nx = (off.x + (to.x - from.x) * MapLocate.GAIN).coerceIn(minX, maxX)
            val ny = (off.y + (to.y - from.y) * MapLocate.GAIN).coerceIn(minY, maxY)
            last = Point(nx - off.x, ny - off.y)
            if (nx == off.x && ny == off.y) return false
            off = Point(nx, ny)
            return true
        }
    }

    /** Opening views of one map: the usual one, one around the target, half way and the far side. */
    private fun openings(at: Point): List<Point> {
        val around = Point(0.5 - at.x, 0.6 - at.y)
        return listOf(Point(0.0, 0.0), around, Point(around.x / 2, around.y / 2), Point(-around.x / 2, -around.y / 2))
    }

    private fun places() = anothermacro.logic.KnownPlaces.parseSeed(
        java.io.File(root(), "src/another_macro/scenarios/cat_scratchbook/templates/known_places.yaml").readText())

    /** From every opening view that shows a known label, the drags to [at] are no more than the distance needs. */
    private fun tripsAreStraight(what: String, at: Point, name: String, labels: List<MapLocate.Known>) {
        for (from in openings(at)) {
            val sim = Sim(from, labels.filterNot { it.name == name } + MapLocate.Known(name, at), -1.6, 1.2, -1.2, 1.5)
            if (MapLocate.locate(sim.read(), labels, 1) == null) continue
            val view = MapLocate.Tracked(sim, labels)
            fun there(lines: List<Ocr.Line>) = Unit.takeIf { lines.any { it.text == name && it.center.x in 0.1..0.85 && it.center.y in 0.3..0.9 } }
            assertTrue("$what from $from: not reached", MapLocate.approach(view, labels, at, safe = Teleport.MAP_SAFE, maxPans = 6) { there(it) } != null)
            val needed = MapLocate.pans(from, at)
            assertTrue("$what from $from: ${view.drags} drags, $needed needed", view.drags <= needed)
        }
    }

    @Test fun aTripToAStoredDoorSpotTakesNoMoreDragsThanNeededFromAnyOpeningView() {
        val seed = java.io.File(root(), "src/another_macro/scenarios/another_dungeon/templates/known_doors.yaml").readText()
        val doors = KnownDoors.parseSeed(seed).filter { it.map != null }
        assertEquals(9, doors.size)
        val places = places()
        for (door in doors) {
            val labels = places.entries.filter { it.value.era == door.era && it.value.continent == door.continent && it.value.map != null }
                .map { MapLocate.Known(it.key.substringBefore('|'), it.value.map!!) } +
                KnownDoors.spots(doors, door.era, door.mapContinent!!)
            tripsAreStraight(door.dungeon, door.map!!, door.area ?: door.label ?: door.dungeon, labels)
        }
    }

    @Test fun aTripToAnyKnownPlaceTakesNoMoreDragsThanNeededFromAnyOpeningView() {
        val maps = places().entries.filter { it.value.map != null }.groupBy { it.value.era to it.value.continent }
        for ((map, entries) in maps) {
            val labels = entries.map { MapLocate.Known(it.key.substringBefore('|'), it.value.map!!) }
            for (l in labels) tripsAreStraight("${l.name} $map", l.at, l.name, labels)
        }
    }

    private fun root() = generateSequence(java.io.File(".").absoluteFile) { it.parentFile }.first { java.io.File(it, "game.yaml").exists() }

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
