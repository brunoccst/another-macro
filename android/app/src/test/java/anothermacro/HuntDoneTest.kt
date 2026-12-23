package anothermacro

import anothermacro.logic.AnotherDungeon
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** A Toto hunt mission after its stored tour: the run goes on to the exit, it does not stop. */
class HuntDoneTest {
    private val hunts = listOf("mimic", "horror", "enemy")

    @Test fun finishedHuntGoesOn() {
        for (m in hunts) {
            assertFalse(AnotherDungeon.huntHasNoTour(m, done = false, accomplished = true))
            assertFalse(AnotherDungeon.huntHasNoTour(m, done = true, accomplished = false))
        }
    }

    @Test fun openHuntWithNoTourStops() {
        for (m in hunts) assertTrue(AnotherDungeon.huntHasNoTour(m, done = false, accomplished = false))
    }

    @Test fun otherMissionsAreNotHunts() {
        for (m in listOf("medal", "chests", "hologram", null)) assertFalse(AnotherDungeon.huntHasNoTour(m, done = false, accomplished = false))
    }
}
