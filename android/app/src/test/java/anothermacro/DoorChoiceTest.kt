package anothermacro

import anothermacro.logic.AnotherDungeon
import anothermacro.logic.AreaNav
import anothermacro.logic.CarefulRun
import anothermacro.logic.DoorChoice
import macroforge.Point
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** A dungeon whose maps are picked at random: the door taken, the questions answered, the places and the parts. */
class DoorChoiceTest {
    private fun map(name: String, group: String, extra: Map<String, Any?> = emptyMap()) =
        mapOf("names" to listOf(name), "group" to group, "boss" to (group == "boss")) + extra

    private val data = mapOf(
        "name" to "Made Up", "era" to "Present", "pick" to mapOf("maps" to 3), "currency" to listOf("Odd Coin"), "tested" to false,
        "maps" to listOf(
            map("Gate Town", "start", mapOf("exits" to listOf(listOf(0.4, 0.5), listOf(0.6, 0.5)))),
            map("Stone Hall", "chest"), map("Old Yard", "sparkle"), map("Inn Street", "safe"),
            map("Red Den", "boss", mapOf("boss_name" to "Redling")), map("Blue Den", "boss", mapOf("boss_name" to "Bluefang")),
        ),
    )
    private val spec = AnotherDungeon.spec(data, "made-up")
    private val maps = spec.maps

    @Test fun theDataIsRead() {
        assertEquals(3, spec.pick)
        assertEquals(listOf("Odd Coin"), spec.currency)
        assertEquals("start", maps[0].group)
        assertEquals(2, maps[0].exits.size)
        assertEquals("Redling", maps[4].bossName)
        assertEquals(0.45, maps[0].shifted(0.05).exits[0].x, 1e-9)
    }

    @Test fun aQuestionNamesOneDestination() {
        val on = DoorChoice.candidates(maps, false, current = 3)
        assertEquals(listOf(1, 2), on)
        assertEquals(1, DoorChoice.destination("Go to the Stone Hall? Yes No", maps, on))
        assertNull(DoorChoice.destination("Stone Hall or Old Yard?", maps, on))
        assertNull(DoorChoice.destination("Do you wish to proceed?", maps, on))
        assertEquals(listOf(4, 5), DoorChoice.candidates(maps, true, current = 1))
        assertEquals(5, DoorChoice.destination("Face Bluefang?", maps, listOf(4, 5)))
    }

    @Test fun chestsBeforeSparklesBeforeSafeAndBossesInOrder() {
        val ranks = listOf(1, 2, 3, null).map { DoorChoice.rank(maps, it) }
        assertEquals(ranks.sortedDescending(), ranks)
        assertEquals(4, ranks.distinct().size)
        assertTrue(DoorChoice.rank(maps, 4) > DoorChoice.rank(maps, 5))
    }

    /** The doors read in turn (first, other, first) until one is taken: its number (0 or 1), or null. */
    private fun choose(first: Int?, other: Int?, best: Int): Int? {
        var earlier: Int? = null
        for (press in 1..3) {
            val door = (press - 1) % 2
            val now = if (door == 0) first else other
            if (DoorChoice.take(now, earlier, press, best)) return door
            earlier = listOfNotNull(earlier, now).maxOrNull()
        }
        return null
    }

    @Test fun theBetterDoorIsTaken() {
        assertEquals(0, choose(4, 2, best = 4))
        assertEquals(1, choose(2, 3, best = 4))
        assertEquals(0, choose(3, 2, best = 4))
        // a tie, or neither named: the one the party stands at
        assertEquals(1, choose(1, 1, best = 4))
        // a door that may not be taken
        assertEquals(1, choose(null, 1, best = 4))
        assertEquals(0, choose(2, null, best = 4))
        assertNull(choose(null, null, best = 4))
    }

    @Test fun nothingSpendingIsAnsweredYes() {
        val coins = spec.currency
        assertTrue(DoorChoice.mayAnswerYes("Go to the Stone Hall? Yes No", coins))
        assertTrue(DoorChoice.mayAnswerYes("Head to the house? Yes No", coins))
        for (q in listOf("Use the key?", "Give it to the guard?", "Trade with them?", "Exchange items?", "Pay the toll?",
            "Hand over the goods?", "Open it for 3 Odd Coins?", "Spend one ticket?"))
            assertFalse(q, DoorChoice.mayAnswerYes(q, coins))
    }

    @Test fun placesAndParts() {
        assertEquals(listOf("start", "pick 1", "pick 2", "pick 3", "boss"), DoorChoice.partNames(3).map { it[0] })
        assertEquals(5, DoorChoice.bossPlace(3))
        val saved = DoorChoice.Saved.parse(DoorChoice.Saved(3, 1).toString())
        assertEquals(3, DoorChoice.startPlace(3, fromPart = 2, entered = false, saved = null, maps = maps, map = 1))
        assertEquals(1, DoorChoice.startPlace(3, null, entered = true, saved = saved, maps = maps, map = 0))
        assertEquals(3, DoorChoice.startPlace(3, null, false, saved, maps, 1))
        assertEquals(5, DoorChoice.startPlace(3, null, false, saved, maps, 4))
        assertEquals(1, DoorChoice.startPlace(3, null, false, null, maps, 0))
        assertNull(DoorChoice.startPlace(3, null, false, saved, maps, 2))
    }

    @Test fun onlySparkleSpotsWithAnIconAreWalked() {
        val stored = listOf(Point(0.40, 0.3), Point(0.50, 0.4), Point(0.60, 0.5))
        assertEquals(listOf(stored[1]) to true, DoorChoice.shownSpots(stored, listOf(Point(0.51, 0.4))))
        assertEquals(stored to false, DoorChoice.shownSpots(stored, listOf(Point(0.9, 0.9))))
    }

    @Test fun theNearerDoorEndsTheWalk() {
        val l = AreaNav.Layout(listOf(AreaNav.Seg(0.5, 0.3, 0.7)), emptyList())
        val left = Point(0.3, 0.5)
        val right = Point(0.7, 0.5)
        val stops = listOf("sparkle 1" to Point(0.65, 0.5))
        assertTrue(CarefulRun.walk(l, Point(0.5, 0.5), stops, right) < CarefulRun.walk(l, Point(0.5, 0.5), stops, left))
    }

    private val repo = generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "macros").isDirectory }

    @Test fun noTestedMacroSetsANewKey() {
        var seen = 0
        for (f in File(FullMacros.root, "macros/dungeon").listFiles()!!.filter { it.name.endsWith(".yaml") }) {
            val s = runCatching { AnotherDungeon.spec(f.readText(), f.nameWithoutExtension) }.getOrNull() ?: continue
            if (!s.tested) continue
            seen++
            assertEquals(f.name, 0, s.pick)
            assertTrue(f.name, s.currency.isEmpty())
            for (m in s.maps) assertTrue(f.name, m.group == null && m.exits.isEmpty() && m.bossName == null)
        }
        assertTrue(seen >= 5)
    }
}
