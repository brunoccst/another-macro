package anothermacro

import anothermacro.logic.AnotherDungeon
import anothermacro.logic.Route
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** A dungeon with several bosses: its boss stops, its keys and the portal out's question. */
class SeveralBossesTest {
    private fun data(extra: Map<String, Any?>) = mapOf("name" to "Made Up", "era" to "Present") + extra +
        mapOf("maps" to listOf(mapOf("names" to listOf("One (map 1)"), "bosses" to listOf(listOf(0.4, 0.5), listOf(0.6, 0.5)),
            "path" to listOf(listOf("boss 2", "R 500"), listOf("boss 1", "L 500")))))

    @Test fun bossStopsAndTheirLegs() {
        val spec = AnotherDungeon.spec(data(emptyMap()), "made-up")
        assertEquals(2, spec.bossStops)
        assertEquals(listOf(1, 0), spec.maps[0].path!!.map { it.boss })
        assertNull(Route.parseLeg(listOf("chest 1")).boss)
    }

    @Test fun keysOfEachRun() {
        val usual = AnotherDungeon.spec(data(emptyMap()), "made-up")
        assertEquals("red", usual.colour("red"))
        val green = AnotherDungeon.spec(data(mapOf("very_hard_key" to "green", "ticket_cost" to 2)), "made-up")
        assertEquals("green", green.colour("red"))
        assertEquals("green", green.colour("green"))
        assertEquals(2, green.ticketCost)
        assertEquals(listOf("green"), AnotherDungeon.keyPlan(mapOf("green_key" to "true", "very_hard" to "false")).keys)
        assertEquals(listOf("red", "green"), AnotherDungeon.keyPlan(mapOf("green_key" to "true", "very_hard" to "true")).keys)
        assertEquals(listOf("red"), AnotherDungeon.keyPlan(mapOf("green_key" to "false", "very_hard" to "true")).keys)
    }

    @Test fun onlyAQuestionAboutLeavingIsAnsweredYes() {
        assertTrue(AnotherDungeon.leaves("leave the dungeon yes no"))
        assertFalse(AnotherDungeon.leaves("use the item and leave yes no"))
        assertFalse(AnotherDungeon.leaves("open the hidden path yes no"))
    }

    @Test fun aCutOffMapName() {
        assertEquals("Route 99", AnotherDungeon.cutStem("Route 99 (map 2)"))
        assertNull(AnotherDungeon.cutStem("Scarlet Trail"))
    }
}
