package anothermacro

import anothermacro.logic.AnotherDungeon
import macroforge.Point
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

/** A stored hunt leg cut between two streets' stairs is walked on from where the party stands. */
class CutHuntLegTest {
    private val repo = generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "macros").isDirectory }

    @Test fun theRestOfTheLegStartsAtTheCut() {
        val spec = AnotherDungeon.spec(File(FullMacros.root, "macros/dungeon/toto-theater-world.yaml").readText(), "toto-theater-world")
        val map = spec.maps.first { it.enemyTour != null }
        val tour = map.enemyTour!!
        val leg = tour.legs.getValue("e2>e3")
        // cut by a battle at the blockage on the second street: no stored spot with a leg to e3 is near, the leg itself goes on
        val rest = AnotherDungeon.restOfLeg(map, tour, tour.spots.first { it.id == "e2" }.at, leg, Point(0.479, 0.272))
        assertEquals(leg.drop(2), rest)
    }
}
