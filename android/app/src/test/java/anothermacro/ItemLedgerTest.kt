package anothermacro

import anothermacro.logic.ItemLedger
import macroforge.Point
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ItemLedgerTest {
    private val names = listOf("Cave Mouth", "Odd Mouth")

    @Test fun aMissedChestIsNamedWithItsReasonAndReward() {
        val l = ItemLedger()
        l.expect(0, "chest", names, listOf(Point(0.40, 0.50), Point(0.60, 0.50)))
        l.expect(1, "chest", listOf("Cave End"), emptyList(), 1)
        // the stop is a little off the stored spot (the arrival's offset)
        l.take(0, "chest", Point(0.41, 0.50))
        l.why(0, "chest", Point(0.60, 0.50), "no \"!\" at its spot or around it")
        assertEquals(
            listOf(
                "map 1 (Cave Mouth) chest 2 of 2 at (0.600, 0.500): no \"!\" at its spot or around it; it holds Claw x2 (wiki)",
                "map 2 (Cave End) chest 1 of 1: not reached (the run did not walk to it)",
            ),
            l.missed("chest") { map, _, n -> "Claw x2".takeIf { map == 0 && n == 2 } },
        )
    }

    @Test fun chestsWithNoSpotAreTickedInTurnAndADoubtIsTold() {
        val l = ItemLedger()
        l.expect(0, "chest", names, emptyList(), 2)
        // a second look at the same map changes nothing
        l.expect(0, "chest", names, emptyList(), 5)
        l.take(0, "chest", null, "no \"Obtained\" message read")
        assertEquals(listOf("map 1 chest 1: no \"Obtained\" message read"), l.doubtful("chest"))
        assertEquals(1, l.missed("chest").size)
        l.take(0, "chest", null)
        assertEquals(emptyList<String>(), l.missed("chest"))
    }

    @Test fun theRewardFollowsTheTitleAndTheDifficulty() {
        val loot = ItemLedger.parseLoot(
            "made-up:\n  Cave Mouth:\n  - {hard: Fang, very_hard: Skull}\n  Rare Cave Mouth:\n  - {hard: Script}\n", "made-up")
        val both = listOf("Cave Mouth", "Rare Cave Mouth")
        val norm = { s: String -> s.lowercase() }
        assertEquals("Skull", ItemLedger.rewardOf(loot, "Cave Mouth", both, 1, "very_hard", norm))
        assertEquals("Script", ItemLedger.rewardOf(loot, "Rare Cave Mouth", both, 1, "hard", norm))
        assertNull(ItemLedger.rewardOf(loot, "Rare Cave Mouth", both, 1, "very_hard", norm))
        assertNull(ItemLedger.rewardOf(loot, "Somewhere", both, 1, "hard", norm))
    }
}
