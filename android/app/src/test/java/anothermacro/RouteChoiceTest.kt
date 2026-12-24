package anothermacro

import anothermacro.logic.AnotherDungeon
import anothermacro.logic.RouteChoice
import org.junit.Assert.assertEquals
import org.junit.Test

/** A dungeon where a route is picked: what a question offers, where the choice is looked for, and the route's maps. */
class RouteChoiceTest {
    private val routes = mapOf("kid" to listOf("Kid", "Bandit Dream"), "glenn" to listOf("Glenn", "Acacia Dragoon"))

    @Test fun onlyAQuestionNamingTheChosenRouteAloneIsTaken() {
        assertEquals(RouteChoice.Answer.CHOSEN, RouteChoice.answer("Go to Kid's dream? Yes No", routes, "kid"))
        assertEquals(RouteChoice.Answer.OTHER, RouteChoice.answer("The Acacia Dragoon's Dream. Proceed?", routes, "kid"))
        assertEquals(RouteChoice.Answer.UNKNOWN, RouteChoice.answer("Do you wish to proceed?", routes, "kid"))
        assertEquals(RouteChoice.Answer.UNKNOWN, RouteChoice.answer("Kid or Glenn?", routes, "kid"))
        // whole words only
        assertEquals(RouteChoice.Answer.UNKNOWN, RouteChoice.answer("Kidnapped", routes, "kid"))
    }

    @Test fun missingSpotsAreLookedForBesideTheStoredOne() {
        val two = listOf(0.3 to 0.3, 0.4 to 0.3)
        assertEquals(listOf(0.4 to 0.3, 0.3 to 0.3), RouteChoice.targets(two, 2, known = 1))
        assertEquals(two, RouteChoice.targets(two, 2, known = null))
        assertEquals(5, RouteChoice.targets(listOf(0.5 to 0.3), 3, known = null).size)
    }

    private val data = mapOf(
        "name" to "Made Up", "era" to "Present",
        "maps" to listOf(mapOf("names" to listOf("Fork"), "choice" to listOf(listOf(0.5, 0.3)), "choice_count" to 2)),
        "routes" to linkedMapOf(
            "kid" to mapOf("boss" to "Bat", "words" to listOf("Kid"), "maps" to listOf(mapOf("names" to listOf("Kid End"), "boss" to true))),
            "glenn" to mapOf("boss" to "Rat", "words" to listOf("Glenn"), "maps" to listOf(mapOf("names" to listOf("Glenn End"), "boss" to true))),
        ),
    )

    @Test fun theRouteAddsItsMapsAndBoss() {
        val first = AnotherDungeon.spec(data, "made-up")
        assertEquals("kid", first.route)
        assertEquals(listOf("Fork", "Kid End"), first.maps.map { it.names[0] })
        assertEquals(2, first.maps[0].choiceCount)
        val other = AnotherDungeon.spec(data, "made-up", route = "glenn")
        assertEquals("Rat", other.boss)
        assertEquals("Glenn End", other.maps[1].names[0])
        assertEquals(setOf("kid", "glenn"), other.routes.keys)
    }
}
