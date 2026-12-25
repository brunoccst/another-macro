package anothermacro

import anothermacro.logic.AnotherDungeon
import anothermacro.logic.FreeRoute
import anothermacro.logic.FreeRoute.Key
import anothermacro.logic.FreeRoute.Kind
import anothermacro.logic.FreeRoute.Step
import anothermacro.logic.FreeRoute.Way
import macroforge.Point
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Maps walked back and forth: where the party heads, which door is next, what is answered and when it stops. */
class FreeRouteTest {
    private fun free(name: String, extra: Map<String, Any?> = emptyMap()) =
        mapOf("names" to listOf(name), "free" to true, "enemies" to false) + extra

    private fun door(x: Double, to: String? = null) = mapOf("at" to listOf(x, 0.5)) + (if (to == null) emptyMap() else mapOf("to" to to))

    private val data = mapOf(
        "name" to "Made Up", "era" to "Present", "currency" to listOf("Odd Coin"), "tested" to false,
        "maps" to listOf(
            free("Gate Town", mapOf("doors" to listOf(door(0.3), door(0.7)))),
            free("Old Yard", mapOf("sparkles" to listOf(listOf(0.5, 0.5)), "doors" to listOf(door(0.2, "Gate Town")))),
            mapOf("names" to listOf("Stone Hall"), "chests" to emptyList<Any>()),
            mapOf("names" to listOf("Stone Den"), "boss" to true),
        ),
        "areas" to mapOf("other" to mapOf("maps" to listOf(
            free("Gate Town"), mapOf("names" to listOf("Ice Hall")), mapOf("names" to listOf("Ice Den"), "boss" to true)))),
    )
    private val maps = AnotherDungeon.spec(data, "made-up").maps

    private fun search(vararg ways: Pair<String, List<Way>>) = FreeRoute.Search(0, 0).also { s -> ways.forEach { s.ways[it.first] = it.second } }
    private fun stored() = search(*maps.filter { it.free }.map { FreeRoute.name(it) to it.doors }.toTypedArray())

    @Test fun theDataLoadsWithItsDoorsAndAreas() {
        assertEquals(listOf(null, "Gate Town"), listOf(maps[0].doors[0].to, maps[1].doors[0].to))
        val other = AnotherDungeon.spec(data, "made-up", "other")
        assertEquals("other", other.areaKey)
        assertEquals(listOf("other"), other.areaKeys)
        assertNull(AnotherDungeon.spec(data, "made-up").areaKey)
    }

    @Test fun aChestMapItsBossStandsOnCanBeEnteredARoomCannot() {
        val withStreets = AnotherDungeon.spec(data + ("maps" to listOf(
            free("Gate Town"),
            mapOf("names" to listOf("Boss Yard"), "boss" to true, "segs" to listOf(listOf(0.5, 0.2, 0.8)), "links" to emptyList<Any>()),
        )), "made-up").maps
        assertFalse(FreeRoute.room(withStreets[1]))
        assertEquals(1, FreeRoute.goal(withStreets, emptySet(), sparkles = true))
        assertTrue(FreeRoute.room(maps[3]))
    }

    @Test fun theSparkleMapComesFirstAndADoneOneIsNotRedone() {
        assertEquals(1, FreeRoute.goal(maps, emptySet(), sparkles = true))
        assertEquals(2, FreeRoute.goal(maps, emptySet(), sparkles = false))
        assertEquals(2, FreeRoute.goal(maps, setOf("Old Yard"), sparkles = true))
    }

    @Test fun doorsNotTriedComeNearestFirstThenALookThenNothing() {
        val s = stored()
        val party = Point(0.65, 0.5)
        assertEquals(Step(Kind.TRY, 1), FreeRoute.next(maps, s, 0, 1, party))
        s.tried += Key("Gate Town", 1)
        assertEquals(Step(Kind.TRY, 0), FreeRoute.next(maps, s, 0, 1, party))
        s.tried += Key("Gate Town", 0)
        assertEquals(Step(Kind.LOOK), FreeRoute.next(maps, s, 0, 1, party))
        s.looked += "Gate Town"
        assertNull(FreeRoute.next(maps, s, 0, 1, party))
    }

    @Test fun storedDoorsComeBeforeSeenOnes() {
        val s = search("Gate Town" to listOf(Way(Point(0.66, 0.5), source = FreeRoute.END), Way(Point(0.1, 0.5))))
        assertEquals(Step(Kind.TRY, 1), FreeRoute.next(maps, s, 0, 2, Point(0.65, 0.5)))
    }

    @Test fun aKnownWayIsWalkedAtOnceBackToALowerMapToo() {
        val s = stored()
        s.ways["Gate Town"] = listOf(Way(Point(0.3, 0.5)), Way(Point(0.7, 0.5), "Stone Hall"))
        // from the sparkle map (1) back over the hub (0) to the chest map (2)
        assertEquals(Step(Kind.KNOWN, 0), FreeRoute.next(maps, s, 1, 2, null))
        assertEquals(Step(Kind.KNOWN, 1), FreeRoute.next(maps, s, 0, 2, null))
    }

    @Test fun aDoorThatDidNotTakeThePartyOnIsNotUsedAgain() {
        val s = stored()
        s.ways["Gate Town"] = listOf(Way(Point(0.3, 0.5), "Stone Hall"))
        s.failed += Key("Gate Town", 0)
        s.looked += "Gate Town"
        assertNull(FreeRoute.next(maps, s, 0, 2, null))
    }

    @Test fun untriedDoorsOfAnotherFreeMapAreWorthTheWalkBack() {
        val s = stored()
        s.tried += listOf(Key("Gate Town", 0), Key("Gate Town", 1))
        s.looked += listOf("Gate Town", "Old Yard")
        s.ways["Old Yard"] = listOf(Way(Point(0.2, 0.5), "Gate Town"), Way(Point(0.8, 0.5)))
        s.ways["Gate Town"] = listOf(Way(Point(0.3, 0.5), "Old Yard"), Way(Point(0.7, 0.5)))
        assertEquals(Step(Kind.KNOWN, 0), FreeRoute.next(maps, s, 0, 2, null))
    }

    @Test fun aDoorThatNamedNoMapIsAnsweredYesLast() {
        val s = stored()
        s.tried += listOf(Key("Gate Town", 0), Key("Gate Town", 1))
        s.unnamed += Key("Gate Town", 1)
        s.looked += listOf("Gate Town", "Old Yard")
        assertEquals(Step(Kind.BLIND, 1), FreeRoute.next(maps, s, 0, 2, null))
    }

    @Test fun yesOnlyToAFreeMapOrTheGoalAndNeverToSpend() {
        fun yes(text: String, to: Int?, elsewhere: Boolean = false, blind: Boolean = false) =
            FreeRoute.yes(text, maps, listOf("Odd Coin"), to, elsewhere, goal = 1, blind = blind)
        assertTrue(yes("Go to Old Yard?", 1))
        assertTrue(yes("Go to Gate Town?", 0))
        assertFalse("a chest map before its turn", yes("Go to Stone Hall?", 2))
        assertFalse(yes("Go to Ice Hall?", null, elsewhere = true, blind = true))
        assertFalse(yes("Will you go on?", null))
        assertTrue(yes("Will you go on?", null, blind = true))
        assertFalse(yes("Hand over an Odd Coin to go to Old Yard?", 1))
        assertFalse(yes("Use a key to go to Old Yard?", 1))
    }

    @Test fun anotherAreasChestMapIsKnownByName() {
        val others = mapOf<String?, List<AnotherDungeon.MapSpec>>("other" to AnotherDungeon.spec(data, "made-up", "other").maps)
        assertEquals("other" to 1, FreeRoute.elsewhere("Do you want to go to Ice Hall?", maps, others))
        assertNull(FreeRoute.elsewhere("Go to Gate Town?", maps, others))
    }

    @Test fun learnedWaysFillStoredDoorsAndAddSeenOnes() {
        val stored = listOf(Way(Point(0.3, 0.5)), Way(Point(0.7, 0.5), "Old Yard"))
        val saved = listOf(Way(Point(0.31, 0.5), "Stone Hall"), Way(Point(0.7, 0.5), "Other"), Way(Point(0.9, 0.5), "Gate Town"))
        assertEquals(listOf("Stone Hall", "Old Yard", "Gate Town"), FreeRoute.merge(stored, saved).map { it.to })
        val w = Way(Point(0.25, 0.5), "Old Yard")
        assertEquals(w.copy(source = FreeRoute.ICON), Way.decode(w.encode()))
        assertNull(Way.decode("x|y"))
    }

    @Test fun theSearchIsCapped() {
        val s = FreeRoute.Search(0, 1000)
        assertNull(s.capped(600_000, 1000))
        assertNull("battles are left out", s.capped(700_000, 101_000))
        assertTrue(s.capped(700_000, 1000)!!.contains("minutes"))
        s.changes = FreeRoute.MAX_CHANGES
        assertTrue(s.capped(0, 1000)!!.contains("map changes"))
    }

    @Test fun noTestedMacroSetsANewKey() {
        val repo = generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "macros").isDirectory }
        var seen = 0
        for (f in File(FullMacros.root, "macros/dungeon").listFiles()!!.filter { it.extension == "yaml" }) {
            val spec = runCatching { AnotherDungeon.spec(f.readText(), f.nameWithoutExtension) }.getOrNull() ?: continue
            if (!spec.tested) continue
            seen++
            assertTrue(f.name, spec.maps.none { it.free || it.doors.isNotEmpty() || it.doorEnds != null })
        }
        assertTrue(seen > 0)
    }
}
