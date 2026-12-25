package anothermacro

import anothermacro.logic.Battle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BattleSetupTest {
    private val skills = mapOf("skill_1" to "4", "skill_2" to "auto", "skill_3" to "2", "skill_4" to "1")

    @Test fun `another force is off unless switched on`() {
        assertNull(Battle.Setup.from(skills, "skill_").anotherForce)
        assertNull(Battle.Setup.from(skills + ("another_force" to "off"), "skill_").anotherForce)
    }

    @Test fun `it starts at half a bar and repeats the battle skills by default`() {
        val force = Battle.Setup.from(skills + ("another_force" to "on"), "skill_").anotherForce!!
        assertEquals(false, force.full)
        assertEquals(listOf("4", "auto", "2", "1"), force.skills)
    }

    @Test fun `each slot can have its own skill, and a full bar can be asked for`() {
        val force = Battle.Setup.from(skills + mapOf("another_force" to "on", "af_start" to "full",
            "af_skill_1" to "2", "af_skill_2" to "3", "af_skill_3" to "attack", "af_skill_4" to "same"), "skill_").anotherForce!!
        assertEquals(true, force.full)
        assertEquals(listOf("2", "3", "auto", "1"), force.skills)
    }

    @Test fun `the boss has its own options`() {
        val params = mapOf("another_force" to "off", "boss_another_force" to "on", "boss_skill_1" to "2", "boss_af_skill_2" to "4")
        assertNull(Battle.Setup.from(params, "skill_").anotherForce)
        assertEquals(listOf("2", "4", "auto", "auto"), Battle.Setup.from(params, "boss_skill_").anotherForce!!.skills)
    }
}
