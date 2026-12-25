package anothermacro

import anothermacro.logic.CatDaily
import anothermacro.logic.KnownPlaces
import anothermacro.logic.Teleport
import org.junit.Assert.assertEquals
import org.junit.Test

/** The trips other macros hand to the basic macro teleport. */
class TeleportTest {
    @Test fun tripRoundTripsThroughTheMacrosOptions() {
        val t = Teleport.Trip("???", "Spacetime Rift", "Illusion World")
        assertEquals(Teleport.Trip("Present", "Konium", area = "Snake Bone Island"), Teleport.Trip.of(Teleport.Trip("Present", "Konium", area = "Snake Bone Island").params()))
        assertEquals(t, Teleport.Trip.of(t.params()))
        // an empty continent is "not given"
        assertEquals(null, Teleport.Trip.of(mapOf("era" to "Present", "place" to "Baruoki", "continent" to " ")).continent)
    }

    @Test fun clueLocationsSplitIntoPlaceAndDestination() {
        fun trip(loc: String) = CatDaily.trip(CatDaily.Clue("k", "text", loc, "Present"))
        assertEquals(Teleport.Trip("Present", "Unigan", destination = "Royal Theater"), trip("Unigan (Royal Theater)"))
        assertEquals(Teleport.Trip("Present", "Baruoki"), trip("Baruoki"))
    }

    @Test fun placeNamesCanCarryTheirContinent() {
        assertEquals("Zarbo" to "Migleina Continent", Teleport.splitPlace("Zarbo, Migleina"))
        assertEquals("Baruoki" to null, Teleport.splitPlace("Baruoki"))
        assertEquals("Snake Bone Island", Teleport.regionOf("Konium"))
    }

    @Test fun knownPlacesKeepOneEntryPerEra() {
        val m = KnownPlaces.parseSeed("Baruoki: {era: Present, continent: Migleina Continent}\n" +
            "Konium:\n  - {era: Present, continent: Migleina Continent, area: Snake Bone Island}\n  - {era: Antiquity, continent: Migleina Continent}\n")
        assertEquals(3, m.size)
        assertEquals("Snake Bone Island", m.values.first { it.area != null }.area)
        assertEquals(setOf("Present", "Antiquity"), m.filterKeys { it.startsWith("konium") }.values.map { it.era }.toSet())
    }

    @Test fun aSeedEntryCanCarryItsFixedPath() {
        val m = KnownPlaces.parseSeed("Itoise: {era: Antiquity, continent: Garulea Continent, path: [[0.5, 0.6, 0.1, 0.6], [0.5, 0.7, 0.5, 0.4]], spot: [0.4, 0.5]}\nBaruoki: {era: Present, continent: Migleina Continent}\n")
        val e = m.values.first { it.path != null }
        assertEquals(2, e.path!!.size)
        assertEquals(macroforge.Point(0.1, 0.6), e.path!![0].to)
        assertEquals(macroforge.Point(0.4, 0.5), e.spot)
        assertEquals(null, m.values.first { it.path == null }.spot)
        // a path that isn't rows of four numbers is no path
        assertEquals(null, KnownPlaces.pathOf(listOf(listOf(0.1, 0.2))))
    }

    @Test fun anArrivalTellsWhenThePlaceWasSearchedFor() {
        assertEquals(null, Teleport.searchOf(Teleport.ARRIVED + "Baruoki"))
        assertEquals(null, Teleport.searchOf("couldn't travel to Baruoki" + Teleport.SEARCHED + "x)"))
        assertEquals("not on Garulea Continent; found on Migleina Continent, remembered",
            Teleport.searchOf(Teleport.ARRIVED + "Zarbo" + Teleport.SEARCHED + "not on Garulea Continent; found on Migleina Continent, remembered)"))
    }

    private fun label(text: String, x: Double, y: Double) = macroforge.Ocr.Line(text, macroforge.Region(x - 0.05, y - 0.02, 0.1, 0.04))

    private val hopLines = listOf(
        label("Specter Palace", 0.50, 0.50), label("Kunlun Mountains", 0.30, 0.50), label("Nagsham", 0.58, 0.55),
        label("Specter Palace - 1F Entrance", 0.52, 0.52), label("Far Place", 0.10, 0.70), label("Third One", 0.40, 0.40),
        label("Fourth One", 0.20, 0.35), label("World Map", 0.5, 0.05))

    @Test fun aHopPicksTheLabelsFarthestFromTheTargetFirst() {
        val picks = Teleport.hopCandidates(hopLines, "Specter Palace", macroforge.Point(0.50, 0.50)).map { it.text }
        // never the target or a name of its map; farthest first; at most HOP_TRIES
        assertEquals(listOf("Far Place", "Fourth One", "Kunlun Mountains"), picks)
        assertEquals(Teleport.HOP_TRIES, picks.size)
    }

    @Test fun aHopSkipsTheMapThePartyIsOn() {
        val picks = Teleport.hopCandidates(hopLines, "Specter Palace", macroforge.Point(0.50, 0.50), party = "Far Place").map { it.text }
        assertEquals(listOf("Fourth One", "Kunlun Mountains", "Third One"), picks)
    }

    @Test fun aHopSkipsLabelsNearTheMapsButtons() {
        val lines = listOf(label("Expand Place", 0.9, 0.9), label("Nagsham", 0.5, 0.5))
        assertEquals(listOf("Nagsham"), Teleport.hopCandidates(lines, "Baruoki", null).map { it.text })
    }

    @Test fun anArrivalTellsWhenTheTripHopped() {
        assertEquals(null, Teleport.hopOf(Teleport.ARRIVED + "Baruoki"))
        assertEquals("Nagsham: no travel dialog at Specter Palace",
            Teleport.hopOf(Teleport.ARRIVED + "Specter Palace" + Teleport.HOPPED + "Nagsham: no travel dialog at Specter Palace)"))
    }

    @Test fun aLabelInsideAnIslandPanelIsTappedWhereItIsWithNoDrag() {
        // near the top buttons: a map label is dragged to the middle, a panel's label (the panel doesn't pan) is not
        val high = macroforge.Point(0.5, 0.17)
        assertEquals(true, Teleport.needsDrag(high, inPanel = false))
        assertEquals(false, Teleport.needsDrag(high, inPanel = true))
        assertEquals(false, Teleport.needsDrag(macroforge.Point(0.5, 0.5), inPanel = false))
    }

    @Test fun aLabelAtTheTopMiddleIsClearOfTheButtons() {
        // the era tabs sit top left and the buttons right: a label at the top middle needs no drag (it could not be dragged further down at the map's edge)
        assertEquals(false, Teleport.nearButtons(macroforge.Point(0.62, 0.2)))
        assertEquals(true, Teleport.nearButtons(macroforge.Point(0.3, 0.2)))
        assertEquals(true, Teleport.nearButtons(macroforge.Point(0.9, 0.5)))
    }

    @Test fun aPanelLabelIsNeverTappedOnThePanelsOwnX() {
        val far = label("Snake Skull Mescita", 0.5, 0.17)
        assertEquals(far.center, Teleport.panelTapPoint(far))
        // a label under the X: the tap moves to the label's left end, clear of the X
        val under = macroforge.Ocr.Line("Snake Skull Mescita", macroforge.Region(0.70, 0.08, 0.14, 0.04))
        val p = Teleport.panelTapPoint(under)
        assertEquals(true, Math.hypot(p.x - 0.825, p.y - 0.10) > 0.06)
        assertEquals(true, p.x in 0.70..0.84)
    }

    @Test fun aMappedPlaceRoundTripsThroughItsSeedLine() {
        val drag = macroforge.logic.MapSweep.Drag(macroforge.Point(0.7, 0.6), macroforge.Point(0.3, 0.6))
        val line = Teleport.seedLine(Teleport.Mapped("Winged People's Village", listOf(drag), macroforge.Point(0.4, 0.5)), "???", "Illusion World")
        val e = KnownPlaces.parseSeed(line).values.single()
        assertEquals("???", e.era)
        assertEquals("Illusion World", e.continent)
        assertEquals(listOf(drag), e.path)
        assertEquals(macroforge.Point(0.4, 0.5), e.spot)
        assertEquals(false, e.locked)
    }

    @Test fun aPlaceCanBeMarkedNotUnlocked() {
        val m = KnownPlaces.parseSeed("Nowhere: {era: Present, continent: Migleina Continent, unlocked: false}")
        assertEquals(true, m.values.single().locked)
    }

    @Test fun aMisreadLabelIsCollectedUnderTheKnownSpelling() {
        assertEquals("izana", Teleport.canonical("lzana", listOf("izana", "konium")))
        assertEquals("konium bridge", Teleport.canonical("Konium Bridge", listOf("konium")))
    }

    @Test fun aPanelEntryThatCarriesThePlacesNameIsPickedForItsDestination() {
        val entries = listOf(label("Temple Ruins", 0.75, 0.36), label("Temple Ruins - Main Hall Front", 0.75, 0.49))
        assertEquals("Temple Ruins - Main Hall Front", Teleport.destinationEntry(entries, "Main Hall Front", "Temple Ruins")?.text)
        assertEquals("Temple Ruins", Teleport.destinationEntry(entries, "", "Temple Ruins")?.text)
    }
}
