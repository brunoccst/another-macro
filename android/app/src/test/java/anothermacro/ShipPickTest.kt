package anothermacro

import anothermacro.logic.AnotherDungeon
import anothermacro.logic.ShipPick
import anothermacro.logic.ShipPick.Kind
import org.junit.Assert.assertEquals
import org.junit.Test

/** A ship where a dungeon and its level are picked: only the chosen ones are tapped, everything else is refused. */
class ShipPickTest {
    private val words = listOf("Holy Meadow")
    private fun next(vararg lines: String, level: Int = 1, picked: ShipPick.Picked = ShipPick.Picked()) =
        ShipPick.next(lines.toList(), words, level, picked, listOf("Memory"))

    @Test fun theDungeonThenTheLevelIsTapped() {
        val list = arrayOf("Holy Meadow", "Ruins of Glory", "Level 1", "Lv.2")
        assertEquals(ShipPick.Step(Kind.TAP, 0), next(*list, level = 2))
        assertEquals(ShipPick.Step(Kind.TAP, 3), next(*list, level = 2, picked = ShipPick.Picked().apply { dungeon = 2 }))
    }

    @Test fun yesOnlyToTheChosenDungeonAndLevel() {
        assertEquals(Kind.YES, next("Head to Holy Meadow?", "Yes", "No").kind)
        assertEquals(Kind.YES, next("Head to Holy Meadow (Level 3)?", "Yes", "No", level = 3).kind)
        assertEquals(Kind.NO, next("Head to Holy Meadow (Level 2)?", "Yes", "No", level = 3).kind)
        assertEquals(Kind.NO, next("Head to Holy Meadow?", "Yes", "No", level = 3).kind)
        assertEquals(Kind.NO, next("Head to Ruins of Glory?", "Yes", "No").kind)
        assertEquals(Kind.NO, next("Exchange Avowed Memory for Holy Meadow?", "Yes", "No").kind)
    }

    @Test fun aLockedOrMissingLevelAndAShopStop() {
        assertEquals(Kind.REFUSE, next("Level 3 Locked", level = 3).kind)
        assertEquals(Kind.REFUSE, next("Level 1", level = 4).kind)
        assertEquals(Kind.REFUSE, next("Level 2", level = 2, picked = ShipPick.Picked().apply { level = 2 }).kind)
        assertEquals(ShipPick.Step(Kind.BACK, 1, "an exchange screen opened"), next("Exchange", "Back"))
        // mob levels are no dungeon level
        assertEquals(Kind.NONE, next("Lv 100").kind)
    }

    @Test fun theShipIsReadFromTheData() {
        val spec = AnotherDungeon.spec(mapOf("name" to "A - B", "era" to "Present", "boss" to "X", "maps" to emptyList<Any>(),
            "ship" to mapOf("title" to "A", "words" to listOf("B"))), "a-b")
        assertEquals(AnotherDungeon.Ship("A", listOf("B")), spec.ship)
    }
}
