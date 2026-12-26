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
        val setup = Battle.Setup.from(skills + ("another_force" to "on"), "skill_")
        assertEquals(false, setup.anotherForce!!.full)
        assertEquals(listOf("4", "auto", "2", "1"), setup.forceSkills)
        // a skill set for one boss is what "same" repeats then
        assertEquals(listOf("2", "auto", "2", "1"), setup.with(mapOf(1 to "2")).forceSkills)
    }

    @Test fun `each slot can have its own skill, and a full bar can be asked for`() {
        val setup = Battle.Setup.from(skills + mapOf("another_force" to "on", "af_start" to "full",
            "af_skill_1" to "2", "af_skill_2" to "3", "af_skill_3" to "attack", "af_skill_4" to "same"), "skill_")
        assertEquals(true, setup.anotherForce!!.full)
        assertEquals(listOf("2", "3", "auto", "1"), setup.forceSkills)
    }

    private val pink = Battle.Rgb(250, 150, 200)
    private val dark = Battle.Rgb(15, 30, 50)

    @Test fun `the bar is read as half or full from how far it is filled`() {
        val half = { x: Double, _: Double -> if (x > 0.66) pink else dark }
        assertEquals(true, Battle.forceReady(false, half))
        assertEquals(false, Battle.forceReady(true, half))
        assertEquals(false, Battle.forceReady(false) { x, _ -> if (x > 0.74) pink else dark })
        assertEquals(true, Battle.forceReady(true) { _, _ -> pink })
    }

    @Test fun `a bar at exactly half, as a battle can start with, reads as half`() {
        // measured: the fill starts at x 0.667 with a pale tip
        val atHalf = { x: Double, _: Double -> if (x >= 0.673) Battle.Rgb(245, 200, 223) else if (x >= 0.667) Battle.Rgb(219, 184, 191) else dark }
        assertEquals(true, Battle.forceReady(false, atHalf))
        assertEquals(false, Battle.forceReady(true, atHalf))
    }

    @Test fun `the character with the gold frame is the one to pick a skill for`() {
        val gold = Battle.Rgb(235, 205, 125)
        assertEquals(2, Battle.selected { x, _ -> if (x > 0.32 && x < 0.43) gold else Battle.Rgb(240, 250, 255) })
        assertNull(Battle.selected { _, _ -> dark })
        // under a purple effect the gold frame is only partly warm, and still the warmest
        assertEquals(0, Battle.selected { x, y -> if (x < 0.22 && (y < 0.93 || x < 0.16)) Battle.Rgb(225, 200, 160) else Battle.Rgb(150, 160, 250) })
        // a warm flash over every frame marks none
        assertNull(Battle.selected { _, _ -> gold })
    }

    @Test fun `the boss has its own options`() {
        val params = mapOf("another_force" to "off", "boss_another_force" to "on", "boss_skill_1" to "2", "boss_af_skill_2" to "4")
        assertNull(Battle.Setup.from(params, "skill_").anotherForce)
        assertEquals(listOf("2", "4", "auto", "auto"), Battle.Setup.from(params, "boss_skill_").forceSkills)
    }
}
