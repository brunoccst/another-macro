package anothermacro

import macroforge.*

import anothermacro.logic.AnotherDungeon
import anothermacro.logic.CatRoute
import anothermacro.logic.KnownPlaces
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Small decisions behind the daily routine fixes of 2026-11-30 (the rest of those fixes needs the phone). */
class DailyRoutineFixesTest {
    // --- a pass after one that ran out of keys ---------------------------------------------
    @Test fun aKeyColourThatRanOutIsRememberedForAWhile() {
        val out = AnotherDungeon.OutOfKeys
        out.reset()
        assertFalse(out.recently("red", 1000))
        out.mark("red", 1000)
        assertTrue(out.recently("red", 1000 + 60_000))
        assertFalse("another colour", out.recently("green", 1000 + 60_000))
        assertFalse("long ago", out.recently("red", 1000 + AnotherDungeon.OutOfKeys.KEEP_MS + 1))
        out.clear("red")
        assertFalse(out.recently("red", 2000))
        out.reset()
    }

    // --- the era tab and continent already showing -----------------------------------------
    private val places = KnownPlaces.parseSeed(
        "Baruoki: {era: Present, continent: Migleina Continent}\n" +
        "Zarbo: {era: Present, continent: Migleina Continent}\n" +
        "Nopaew: {era: Present, continent: Migleina Continent}\n" +
        "Kunlun: {era: Present, continent: Garulea Continent}\n" +
        "Dorothy: {era: Antiquity, continent: Migleina Continent}\n" +
        "Same:\n  - {era: Present, continent: Migleina Continent}\n  - {era: Antiquity, continent: Migleina Continent}\n")

    @Test fun theLabelsInViewTellTheEraAndContinent() {
        val shown = KnownPlaces.viewOf(listOf("Baruoki", "Zarbo", "Nopaew", "Nobody"), places)
        assertEquals("Present", shown?.era)
        assertEquals("Migleina Continent", shown?.continent)
        // a small slip in the OCR still matches
        assertEquals("Present", KnownPlaces.viewOf(listOf("Baruokl", "Zarbo", "Nopaew"), places)?.era)
    }

    @Test fun tooFewKnownLabelsTellNothing() {
        assertNull(KnownPlaces.viewOf(listOf("Baruoki", "Zarbo", "Somewhere"), places))
        assertNull(KnownPlaces.viewOf(emptyList(), places))
    }

    @Test fun namesOnTwoErasMapsAreNotToldApart() {
        val both = KnownPlaces.parseSeed(
            "Aaa:\n  - {era: Present, continent: C}\n  - {era: Antiquity, continent: C}\n" +
            "Bbb:\n  - {era: Present, continent: C}\n  - {era: Antiquity, continent: C}\n" +
            "Ddd:\n  - {era: Present, continent: C}\n  - {era: Antiquity, continent: C}\n")
        assertNull(KnownPlaces.viewOf(listOf("Aaa", "Bbb", "Ddd"), both))
    }

    // --- the cat sweep's first side ----------------------------------------------------------
    @Test fun theSweepGoesFirstTowardTheFeatherIcon() {
        assertEquals(0.3, CatRoute.firstGoal(0.3, 0.6, 0.45, 0.35), 1e-9)
        assertEquals(0.6, CatRoute.firstGoal(0.3, 0.6, 0.45, 0.55), 1e-9)
        assertEquals("no icon: right first as before", 0.6, CatRoute.firstGoal(0.3, 0.6, 0.45, null), 1e-9)
    }
}
