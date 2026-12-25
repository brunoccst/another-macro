package anothermacro

import anothermacro.logic.DoorSurvey
import anothermacro.logic.DungeonDoor
import anothermacro.logic.KnownDoors
import macroforge.Ocr
import macroforge.Point
import macroforge.Region
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The door survey against a made-up door map: what it taps, what it reads. */
class DoorSurveyTest {
    private fun line(text: String, x: Double, y: Double) = Ocr.Line(text, Region(x - 0.05, y - 0.02, 0.1, 0.04))

    /** A map with one dungeon label and one place holding another; [backClosesMap]: Back on a panel lands on the field. */
    private inner class Fake(private val backClosesMap: Boolean = false, private val buys: Boolean = false) : DoorSurvey.Screen {
        var state = "field"
        var from = "map"
        val taps = ArrayList<String>()
        val saved = ArrayList<String>()
        var needs = false

        private fun map() = listOf(line("Sea of Ice", 0.3, 0.4), line("Glacial Place", 0.6, 0.6), line("Expand", 0.84, 0.935), line("+", 0.5, 0.5))
        private fun panel() = listOf(line("Very Hard", 0.75, 0.3), line("Hard", 0.75, 0.45), line("+", 0.9, 0.9))
        override fun read(): List<Ocr.Line> = when (state) {
            "map" -> map()
            "place" -> map() + line("Snow Cave", 0.5, 0.4)
            "panel" -> panel()
            "box" -> listOfNotNull(line("Using Red Key×1 to move to it.", 0.5, 0.4),
                if (needs) line("please include: Somebody", 0.5, 0.5) else null,
                if (buys) line("Purchase Chronos Stones", 0.5, 0.55) else null,
                line("Back", 0.2, 0.7), line("Skip", 0.5, 0.7), line("Move", 0.8, 0.7))
            else -> emptyList()
        }

        override fun tap(at: Point) {
            val hit = read().first { it.center == at }.text
            taps += hit
            state = when {
                hit == "Sea of Ice" -> "panel".also { from = "map" }
                hit == "Glacial Place" -> "place"
                hit == "Snow Cave" -> "panel".also { from = "place" }
                hit == "Very Hard" || hit == "Hard" -> "box"
                hit == "Back" -> "panel"
                else -> error("tapped $hit")
            }
        }
        override fun back() { state = if (state == "panel" && backClosesMap) "field" else "map" }
        override fun pause(seconds: Double) {}
        override fun drag(from: Point, to: Point) = false
        override fun onField() = state == "field"
        override fun openEra(era: String): Boolean { if (state == "field") state = "map"; return era != "Hollow" }
        override fun continents() = emptyList<String>()
        override fun pickContinent(name: String) {}
        override fun purchaseHit(all: String) = if ("purchase" in all) "purchase" else null
        override fun log(text: String) {}
        override fun save(lines: List<String>) { saved.clear(); saved += lines }
    }

    private val names = mapOf("Sea of Ice" to "Sea of Ice", "Snow Cave" to "Snow Cave", "Far Away" to "Far Away")

    @Test fun readsEveryPanelAndNeverSpends() {
        val f = Fake().apply { needs = true }
        val report = DoorSurvey.run(f, names, listOf("Present"))
        assertFalse(f.taps.any { it == "Move" || it == "Skip" || "+" in it })
        assertTrue(f.taps.containsAll(listOf("Sea of Ice", "Glacial Place", "Snow Cave", "Very Hard", "Hard", "Back")))
        assertTrue(report.any { it.startsWith("Sea of Ice |") && "Very Hard: red x1, needs Somebody" in it })
        assertTrue(report.any { it.startsWith("Snow Cave |") && "> Glacial Place" in it })
        assertEquals("found 2/3; not found: Far Away", report.last())
        assertEquals(report, f.saved)
    }

    @Test fun reopensTheMapWhenBackClosedIt() {
        val f = Fake(backClosesMap = true)
        val report = DoorSurvey.run(f, names, listOf("Present"))
        assertEquals("found 2/3; not found: Far Away", report.last())
    }

    @Test fun aPurchaseOfferIsClosedWithBack() {
        val f = Fake(buys = true)
        val report = DoorSurvey.run(f, names, listOf("Present"))
        assertFalse(f.taps.any { it == "Move" || it == "Skip" })
        assertTrue(report.any { "offered to buy keys" in it })
    }

    @Test fun aTabThatStaysShutIsReported() {
        val report = DoorSurvey.run(Fake(), names, listOf("Hollow"))
        assertEquals("Hollow tab: did not open", report.first())
    }

    @Test fun spendingAndBuyingTapsAreRefused() {
        listOf("Move", "Skip", "+", "OK", "Yes", "Buy Keys").forEach { assertFalse(it, DoorSurvey.mayTap(it)) }
        listOf("Back", "Hard", "Very Hard", "Sea of Ice", "Tower of Time").forEach { assertTrue(it, DoorSurvey.mayTap(it)) }
    }

    @Test fun theHollowTabIsNoLabelEvenWithItsNewMark() {
        val tab = macroforge.Ocr.Line("OHollow", macroforge.Region(0.43, 0.2, 0.06, 0.04))
        assertEquals(false, DoorSurvey.isLabel(tab, 0.12))
    }

    @Test fun aCutLabelMatchesItsDungeon() {
        val n = mapOf("Toto Dreamland" to "Toto Dreamland", "Kairos - A" to "Kairos", "Kairos - B" to "Kairos")
        assertEquals(listOf("Toto Dreamland"), DoorSurvey.matches("Toto Dream...", n))
        assertEquals(listOf("Kairos - A", "Kairos - B"), DoorSurvey.matches("Kairos", n))
        assertEquals(emptyList<String>(), DoorSurvey.matches("Toto", n))
    }

    @Test fun aLabelOnTwoLinesIsOne() {
        val got = DoorSurvey.labels(listOf(line("Corridor of Time", 0.23, 0.69), line("Layers", 0.23, 0.73),
            line("Home's Lost Atelier", 0.17, 0.86), line("Sealed", 0.76, 0.21), line("Realm", 0.76, 0.24),
            line("Otherlands", 0.85, 0.23), line("Expand", 0.84, 0.91)))
        assertEquals(listOf("Corridor of Time Layers", "Home's Lost Atelier"), got.map { it.text })
    }

    @Test fun travelFindsALabelOnTwoLines() {
        val lines = listOf(line("Temporal Surveillance", 0.50, 0.72), line("Ship Kairos", 0.50, 0.77), line("Unigan", 0.45, 0.57))
        val got = DungeonDoor.wrappedLabel(lines, arrayOf("Temporal Surveillance Ship Kairos"), 0.2, 0.62)
        assertEquals("Temporal Surveillance Ship Kairos", got?.text)
    }

    @Test fun travelFindsADungeonNamedAfterAContinent() {
        val lines = listOf(line("Antiquity Garulea", 0.45, 0.50), line("Continent", 0.45, 0.54))
        val got = DungeonDoor.wrappedLabel(lines, arrayOf("Antiquity Garulea Continent"), 0.2, 0.62)
        assertEquals("Antiquity Garulea Continent", got?.text)
        assertEquals(emptyList<String>(), DoorSurvey.labels(lines).map { it.text })
    }

    @Test fun aLabelOneWordOffIsAnotherDungeons() {
        val wants = arrayOf("Antiquity Zerberiya Continent: Crystal")
        val others = listOf("Antiquity Zerberiya Continent: Crystal", "Antiquity Zerberiya Continent: Thunder")
        val lines = listOf(line("Antiquity Zerberiya", 0.45, 0.50), line("Continent: Thunder", 0.45, 0.54))
        assertEquals(null, DungeonDoor.wrappedLabel(lines, wants, 0.2, 0.62, others))
        assertEquals(null, DungeonDoor.partOf(lines, listOf("antiquity", "zerberiya", "continent", "crystal"), wants, others))
    }

    @Test fun namesIncludeEntriesWithNoEra() {
        val n = KnownDoors.parseNames("Edax Unigan: {unchecked: true}\nVortex: {era: Present, label: Mysterious Vortex}\n")
        assertEquals(mapOf("Edax Unigan" to "Edax Unigan", "Vortex" to "Mysterious Vortex"), n)
    }
}
