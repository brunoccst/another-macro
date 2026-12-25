package anothermacro.logic

import macroforge.*

/**
 * Fighting one battle (the `fight:` step of the basic macro battle), shared by every macro that can end up in one (battle,
 * the cat routine's random encounters, Another Dungeons).
 *
 * A [Setup] says, per front-row character (1-4), which skill to use: "auto" leaves the
 * character to the game, "1".."4" picks that skill from the character's skill row.
 * When all four are "auto" Attack is pressed every turn as it is; otherwise the chosen
 * skills are set on the first command screen of the battle (the game keeps them for
 * the following turns) and Attack is pressed every turn.
 *
 * A [Setup] can also say to use Another Force ([AnotherForce]): from how full a bar, and which skill each slot
 * repeats while it runs.
 *
 * Never tap the ">>" button in the battle's top bar (template battle_speed_button): it is
 * the battle speed toggle, not Auto, and the speed is the player's choice.
 */
object Battle {
    /** The stop reason of a lost battle: a problem, so the run counts as failed. */
    const val DEFEATED = "failed: party lost"

    /** The four front-row portraits on the command screen (2400x1080, 20:9). */
    val PORTRAIT_X = listOf(0.161, 0.267, 0.373, 0.479)
    const val PORTRAIT_Y = 0.917

    /** The skill row that opens above the portraits: the normal attack, then skills 1-4 (measured). */
    val SKILL_X = listOf(0.177, 0.346, 0.499, 0.653, 0.807)
    const val SKILL_ROW_Y = 0.759

    val SKILL_CHOICES = listOf("auto", "1", "2", "3", "4")

    val AF_CHOICES = listOf("same", "attack", "1", "2", "3", "4")

    /** Use Another Force from a [full] or a half bar; [skills] = per slot "auto" (normal attack) or "1".."4". */
    data class AnotherForce(val full: Boolean, val skills: List<String>) {
        override fun toString() = "from ${if (full) "a full" else "half a"} bar, " +
            skills.withIndex().joinToString(" ") { (i, s) -> "${i + 1}:$s" }
    }

    data class Setup(val skills: List<String>, val anotherForce: AnotherForce? = null) {
        val allAuto get() = skills.all { it == "auto" }
        override fun toString() = skills.withIndex().joinToString(" ") { (i, s) -> "${i + 1}:$s" } +
            (anotherForce?.let { ", Another Force $it" } ?: "")

        companion object {
            val AUTO = Setup(List(4) { "auto" })

            /**
             * From params `<prefix>1` .. `<prefix>4` (e.g. skill_1, boss_skill_1); missing ones are auto. Another Force
             * comes from another_force, af_start and af_skill_1..4, with the prefix's lead (boss_another_force, ...).
             */
            fun from(params: Map<String, String>, prefix: String): Setup {
                fun value(key: String) = params[key]?.trim()?.lowercase()?.removeSuffix(".0")
                val skills = (1..4).map { i -> value("$prefix$i")?.takeIf { it in SKILL_CHOICES } ?: "auto" }
                val lead = prefix.removeSuffix("skill_")
                if (value("${lead}another_force") !in setOf("on", "true")) return Setup(skills)
                val during = (1..4).map { i ->
                    when (val v = value("${lead}af_skill_$i")?.takeIf { it in AF_CHOICES } ?: "same") {
                        "same" -> skills[i - 1]
                        "attack" -> "auto"
                        else -> v
                    }
                }
                return Setup(skills, AnotherForce(value("${lead}af_start") == "full", during))
            }
        }
    }

    enum class Outcome { WON, LOST, NONE }

    /** Turns attacked since the app started: a dungeon that counts them takes the difference. */
    @Volatile var turnsPressed = 0

    fun inBattle(ctx: Context) = ctx.find("battle_attack_button") != null || ctx.find("battle_hud") != null ||
        ctx.find("result_banner") != null

    /**
     * The Quit button of the box a lost battle asks with ("Do you wish to continue?", Quit / Continue). Null when [lines]
     * are no such box. Continue is never pressed: it is paid for with premium currency.
     */
    fun quitButton(lines: List<Ocr.Line>): Ocr.Line? =
        if (lines.none { "wish to continue" in Ocr.norm(it.text) }) null else lines.firstOrNull { Ocr.norm(it.text) == "quit" }

    /** True when the lost battle's box is on screen: it is closed with Quit. */
    private fun quitLost(ctx: Context): Boolean {
        val quit = quitButton(ctx.readText()) ?: return false
        MacroLog.i("the battle is lost: the box asks to continue, answered Quit")
        ctx.tapExact(quit.center); ctx.wait(2.0)
        return true
    }

    /**
     * Fight the battle on screen until the field is back (or [over] says a won battle ended somewhere without it). [pick] chooses the setup on the
     * first command screen (so a caller can tell a boss from the mobs by looking at it).
     * NONE when no battle was on screen.
     */
    fun fight(ctx: Context, afterWin: ((Context) -> Unit)? = null, over: ((Context) -> Boolean)? = null, pick: (Context) -> Setup): Outcome {
        var seen = false
        var won = false
        var setup: Setup? = null
        var skillsSet = false
        var quiet = 0
        var unknown = 0
        // what the live log said before the battle: shown again once it is over
        val before = MacroLog.status
        val t0 = System.currentTimeMillis()
        val end = t0 + 15 * 60_000
        // when each part of the battle first showed (ms from the start of fight()), to see where the time goes
        val marks = LinkedHashMap<String, Long>()
        fun mark(k: String) { if (k !in marks) marks[k] = System.currentTimeMillis() - t0 }
        while (System.currentTimeMillis() < end) {
            ctx.refresh()
            // no battle seen yet and the field's menu shows: nothing to fight. Looked at first, so the
            // usual "no battle" answer after a walk costs one match, not the six battle screens'
            if (!seen && ctx.find("field_menu_button") != null) return Outcome.NONE
            when {
                ctx.find("defeat_banner") != null -> {
                    // the box to quit at can follow the banner
                    for (i in 0 until 8) { if (quitLost(ctx)) break; ctx.wait(1.0) }
                    return Outcome.LOST
                }
                ctx.find("result_banner") != null -> {
                    mark("result")
                    seen = true; won = true; quiet = 0
                    afterWin?.invoke(ctx)
                    ctx.tap(Point(0.5, 0.75))
                }
                ctx.find("skill_list_open") != null -> {
                    // a skill list left open: the normal attack closes it (tapping the portrait again doesn't)
                    seen = true; quiet = 0
                    ctx.tapExact(Point(SKILL_X[0], SKILL_ROW_Y))
                }
                ctx.find("battle_attack_button") != null -> {
                    seen = true; quiet = 0
                    mark("command")
                    val s = setup ?: pick(ctx).also { setup = it; MacroLog.i("battle: skills $it"); MacroLog.status("Battle: ${if (it.allAuto) "Attack" else "skills $it"}") }
                    if (!s.allAuto && !skillsSet) { setSkills(ctx, s); skillsSet = true }
                    ctx.count("turns")
                    turnsPressed++
                    ctx.tap("battle_attack_button")
                    mark("attack")
                }
                ctx.find("battle_hud") != null -> { mark("hud"); seen = true; quiet = 0 }
                ctx.find("field_menu_button") != null -> {
                    if (!seen) return Outcome.NONE
                    if (won) ctx.count("battles_won")
                    MacroLog.i(if (won) "battle won" else "battle over")
                    MacroLog.i("battle timing: started ${clock(t0)}, " + marks.entries.joinToString(", ") { "${it.key} ${it.value}" } + ", field ${System.currentTimeMillis() - t0}")
                    if (before.isNotEmpty()) MacroLog.show(before)
                    return Outcome.WON
                }
                else -> {
                    // the box a lost battle asks with (read now and then only: most such screens are not it)
                    if (!won && ++unknown % 8 == 4 && quitLost(ctx)) return Outcome.LOST
                    // the battle's intro, or the screens after the results (level up, drops)
                    if (!seen && ++quiet > 7) return Outcome.NONE
                    // a place the run knows with no field menu: the battle is over there
                    if (won && over?.invoke(ctx) == true) {
                        ctx.count("battles_won")
                        MacroLog.i("battle won (the screens after it ended where the field's menu does not show)")
                        if (before.isNotEmpty()) MacroLog.show(before)
                        return Outcome.WON
                    }
                    if (won) {
                        // e.g. an Another Dungeon's completion screens: let the caller read them first
                        afterWin?.invoke(ctx)
                        ctx.tap(Point(0.5, 0.75))
                    }
                }
            }
            // 0.3 s: the result screens take a tap each, and each poll was ~0.25 s of waiting on average
            ctx.wait(0.3)
        }
        ctx.stop("failed: a battle lasted more than 15 minutes")
    }

    /** Poll every 0.1 s until [ok] or [seconds] have passed. */
    private fun waitFor(ctx: Context, seconds: Double, ok: () -> Boolean): Boolean {
        val end = System.currentTimeMillis() + (seconds * 1000).toLong()
        while (true) {
            ctx.refresh()
            if (ok()) return true
            if (System.currentTimeMillis() >= end) return false
            ctx.wait(0.1)
        }
    }

    /** Seconds.millis of the wall clock, to line up log lines (which show whole seconds). */
    fun clock(ms: Long = System.currentTimeMillis()) = java.text.SimpleDateFormat("mm:ss.SSS", java.util.Locale.US).format(java.util.Date(ms))

    /** Tap each non-auto character's portrait and its chosen skill. */
    private fun setSkills(ctx: Context, s: Setup) {
        for ((i, skill) in s.skills.withIndex()) {
            val n = skill.toIntOrNull() ?: continue
            val known = ctx.vision.library.templates["skill_list_open"]?.available == true
            ctx.tap(Point(PORTRAIT_X[i], PORTRAIT_Y))
            // as soon as the list shows (it took 2.6 s from the command screen to Attack with fixed 0.8 s waits)
            if (known) waitFor(ctx, 0.8) { ctx.find("skill_list_open") != null } else ctx.wait(0.8)
            ctx.refresh()
            if (known && ctx.find("skill_list_open") == null) {
                MacroLog.i("character ${i + 1}: the skill list didn't open")
                continue
            }
            ctx.tapExact(Point(SKILL_X[n], SKILL_ROW_Y))
            if (known) waitFor(ctx, 0.8) { ctx.find("skill_list_open") == null } else ctx.wait(0.8)
            ctx.refresh()
            if (ctx.find("skill_list_open") != null) {
                MacroLog.i("character ${i + 1}: skill $n couldn't be picked (not enough MP?); normal attack instead")
                ctx.tapExact(Point(SKILL_X[0], SKILL_ROW_Y)); ctx.wait(0.8)
            }
        }
    }

    /**
     * The enemies' names: they only show while a skill list is open. Opens the first
     * character's list, reads the text above it and closes it with the normal attack
     * (the chosen skills are set after this).
     */
    fun enemyNames(ctx: Context): String {
        ctx.tap(Point(PORTRAIT_X[0], PORTRAIT_Y)); ctx.wait(0.8)
        val text = ctx.readText().filter { it.center.y < 0.68 }.joinToString(" ") { it.text }
        ctx.tapExact(Point(SKILL_X[0], SKILL_ROW_Y)); ctx.wait(0.8)
        return text
    }
}
