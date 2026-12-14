package anothermacro

import anothermacro.logic.AnotherDungeon
import anothermacro.logic.Route
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** A Horror stop on a path (data keys `horrors:` / `horror_path:`). */
class HorrorLegTest {
    @Test fun horrorLegIsRead() {
        val leg = Route.parseLeg(listOf("horror 2", "L 3160", "D", "R 1490"))
        assertEquals(1, leg.horror)
        assertNull(leg.chest)
        assertEquals(3, leg.steps.size)
    }

    @Test fun otherLegsHaveNoHorror() {
        assertNull(Route.parseLeg(listOf("chest 1", "R 100")).horror)
        assertNull(Route.parseLeg(listOf("exit", "L 100")).horror)
    }

    @Test fun mapKeepsBothPaths() {
        val text = """
            dungeon:
              name: Test
              era: Antiquity
              boss: B
              maps:
                - names: [One]
                  segs: [[0.5, 0.2, 0.8]]
                  arrival: [0.3, 0.5]
                  horrors: [[0.4, 0.5], [0.6, 0.5]]
                  path:
                    - [exit, R 100]
                  horror_path:
                    - [horror 1, R 50]
                    - [horror 2, R 50]
                    - [exit, R 100]
        """.trimIndent()
        val m = AnotherDungeon.spec(text, "test").maps[0]
        assertEquals(2, m.horrors.size)
        assertEquals(1, m.path!!.size)
        assertEquals(listOf(0, 1), m.horrorPath!!.mapNotNull { it.horror })
    }
}
