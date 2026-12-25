package anothermacro

import anothermacro.logic.AnotherDungeon
import anothermacro.logic.Battle
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class BossSkillsTest {
    private val text = File(FullMacros.root, "macros/dungeon/homes-lost-atelier.yaml").readText()
    private fun spec(route: String) = AnotherDungeon.spec(text, "homes-lost-atelier", route = route)

    @Test fun tearsBossHasItsOwnSkillAndTheOtherPaintingsNone() {
        assertEquals(mapOf(1 to "2"), spec("graveyard_of_tears").bossSkills)
        assertEquals(emptyMap<Int, String>(), spec("graveyard_of_sorrow").bossSkills)
        assertEquals(emptyMap<Int, String>(), spec("shadowed_hall").bossSkills)
    }

    @Test fun onlyTheNamedSlotsChange() {
        val mobs = Battle.Setup(listOf("4", "auto", "1", "auto"))
        assertEquals(listOf("2", "auto", "1", "auto"), mobs.with(spec("graveyard_of_tears").bossSkills).skills)
        assertEquals(mobs, mobs.with(emptyMap()))
    }
}
