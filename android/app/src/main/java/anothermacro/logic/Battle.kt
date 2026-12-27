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

    // Another Force on screen, measured on 20:9 (docs/knowledge-base/playing-on-the-phone.md)
    private val AF_BUTTON = Point(0.855, 0.098)
    private const val AF_BAR_Y = 0.052
    /** Points of the bar that are all filled from half a bar, and from a full one. */
    // just inside the fill of exactly half a bar (from 0.667), the most a battle starts with
    private val AF_HALF_X = listOf(0.676, 0.80)
    private val AF_FULL_X = listOf(0.515, 0.672, 0.80)
    /** The marked portrait's frame: points left and right of its centre ([PORTRAIT_X]), at these heights. */
    private val FRAME_DX = listOf(-0.048, 0.048)
    private val FRAME_Y = listOf(0.875, 0.91, 0.955)
    /** No marked character for this long: Another Force is over (or never started). */
    private const val AF_GONE_MS = 3_000L
    /** The same character marked this long while its skill is tapped: the skill isn't taken. */
    private const val AF_STUCK_MS = 4_000L
    private const val AF_CAP_MS = 45_000L
    /** No character marked this long after the button: it is looked at, and tapped once more on the command screen. */
    private const val AF_AGAIN_MS = 1_200L
    /** Another Force is not started this soon after a normal attack press: the turn is already under way. */
    private const val AF_AFTER_ATTACK_MS = 1_500L
    /** The wait after a skill tap in Another Force. */
    private const val AF_TAP_GAP_MS = 50L
    /** The wait before the mark is looked for again while no character has it. */
    private const val AF_POLL_MS = 30L
    /** How often the end screens are matched while a character is marked. */
    private const val AF_END_CHECK_MS = 2_000L
    /** No mark for this long: the end screens are matched, and again this often (matching them holds up the next tap). */
    private const val AF_UNMARKED_CHECK_MS = 500L
    /** A pause this long between marks is kept as a picture, once a run (a battle run inside another macro keeps none). */
    private const val AF_PAUSE_SHOT_MS = 1_200L
    @Volatile private var pauseShotRun: Context? = null
    /** How often a battle tries to start Another Force without it opening, before it leaves it off. */
    private const val AF_TRIES = 3

    data class Rgb(val r: Int, val g: Int, val b: Int)

    /** True when the bar is filled far enough to start Another Force; [pixel] reads the screen at fractions of it. */
    fun forceReady(full: Boolean, pixel: (Double, Double) -> Rgb) = (if (full) AF_FULL_X else AF_HALF_X).all { x ->
        val p = pixel(x, AF_BAR_Y)
        p.r > 150 && p.b > 110 && p.r - p.g > 40
    }

    /**
     * The party slot (0-3) whose portrait has the gold frame, or null. Gold is told by being warmer than blue, and by
     * standing out from the other frames: the effects on screen tint them all.
     */
    fun selected(pixel: (Double, Double) -> Rgb): Int? {
        val warm = PORTRAIT_X.map { x ->
            FRAME_DX.sumOf { dx -> FRAME_Y.count { y ->
                val p = pixel(x + dx, y)
                p.r > 185 && p.g > 150 && p.r - p.b > 30
            } }
        }
        val best = warm.indices.maxBy { warm[it] }
        return best.takeIf { warm[best] >= 3 && warm.indices.all { it == best || warm[best] - warm[it] >= 2 } }
    }

    /** Use Another Force from a [full] or a half bar; [skills] = per slot one of [AF_CHOICES]. */
    data class AnotherForce(val full: Boolean, val skills: List<String>) {
        override fun toString() = "from ${if (full) "a full" else "half a"} bar, " +
            skills.withIndex().joinToString(" ") { (i, s) -> "${i + 1}:$s" }
    }

    data class Setup(val skills: List<String>, val anotherForce: AnotherForce? = null) {
        val allAuto get() = skills.all { it == "auto" }
        /** The skill each slot repeats in Another Force: "same" = the battle skill, "attack" = the normal attack. */
        val forceSkills get() = anotherForce?.skills?.mapIndexed { i, s ->
            when (s) { "same" -> skills[i]; "attack" -> "auto"; else -> s }
        }.orEmpty()
        /** This setup with [own] skills (party slot 1-4 to "1".."4") in place of its own. */
        fun with(own: Map<Int, String>) = copy(skills = skills.mapIndexed { i, s -> own[i + 1]?.takeIf { it in SKILL_CHOICES } ?: s })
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
                val force = (1..4).map { i -> value("${lead}af_skill_$i")?.takeIf { it in AF_CHOICES } ?: "same" }
                return Setup(skills, AnotherForce(value("${lead}af_start") == "full", force))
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
        var forceFails = 0
        // the turn Another Force did not open in: that turn attacks, a later one tries again
        var forceTurn = -1
        // the last normal attack press: the command screen still shows for a moment after it
        var attackAt = 0L
        // the turn whose not-full-enough bar was logged
        var shortTurn = -1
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
                    if (!s.allAuto && !skillsSet) {
                        setSkills(ctx, s); skillsSet = true
                        // the button can take a moment to show again once the last skill list closed
                        if (!waitFor(ctx, 2.0) { ctx.find("battle_attack_button") != null }) continue
                    }
                    // Another Force comes before a normal attack, on every turn the bar is far enough
                    if (s.anotherForce != null && forceFails < AF_TRIES && forceTurn != turnsPressed && System.currentTimeMillis() - attackAt > AF_AFTER_ATTACK_MS) {
                        if (read(ctx) { forceReady(s.anotherForce.full, it) } == true) {
                            if (!useForce(ctx, s)) { forceFails++; forceTurn = turnsPressed }
                            continue
                        }
                        if (shortTurn != turnsPressed) {
                            shortTurn = turnsPressed
                            MacroLog.i("Another Force: the bar is not ready on this turn (${read(ctx) { barColours(s.anotherForce.full, it) }})")
                        }
                    }
                    ctx.count("turns")
                    turnsPressed++
                    ctx.tap("battle_attack_button")
                    attackAt = System.currentTimeMillis()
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

    /** [f] on the current screen's colours, or null without a picture. */
    private fun <T> read(ctx: Context, f: ((Double, Double) -> Rgb) -> T): T? {
        val m = ctx.colorMat() ?: return null
        return try {
            f { x, y ->
                val p = m.get((y * m.rows()).toInt(), (x * m.cols()).toInt())
                Rgb(p[2].toInt(), p[1].toInt(), p[0].toInt())
            }
        } finally { m.release() }
    }

    /**
     * Start Another Force and tap the marked character's skill ([Setup.forceSkills]) until it is over.
     * False when no character was ever marked: it did not start (tried again a turn later, [AF_TRIES] times in all).
     */
    private fun useForce(ctx: Context, s: Setup): Boolean {
        MacroLog.status("Battle: Another Force")
        ctx.tapExact(AF_BUTTON)
        val t0 = System.currentTimeMillis()
        var seen = t0
        var slot = -1
        var since = t0
        var taps = 0
        var looked = t0
        // where the time goes, for the report: the longest and all pauses with no mark, and the end screen checks
        var unmarked = 0L
        var longest = 0L
        var checking = 0L
        var bare = 0L   // since when no character is marked (0: one is)
        val refused = HashSet<Int>()
        var again = false
        while (System.currentTimeMillis() - t0 < AF_CAP_MS) {
            val now = System.currentTimeMillis()
            val i = read(ctx) { selected(it) }
            // Another Force is timed and every tap counts: the screens that end it are matched only after a
            // while with no character marked, and now and then (matching them takes longer than a tap)
            val gone = now - seen
            if (if (i == null) gone >= AF_UNMARKED_CHECK_MS && now - looked >= AF_UNMARKED_CHECK_MS else now - looked >= AF_END_CHECK_MS) {
                looked = now
                ctx.refresh()
                // the command screen can still show right after the tap: it ends Another Force only once a skill was tapped
                val over = (taps > 0 || now - t0 > AF_GONE_MS) &&
                    listOf("battle_attack_button", "result_banner", "defeat_banner", "field_menu_button").any { ctx.find(it) != null }
                checking += System.currentTimeMillis() - now
                if (over) break
            }
            // the button's tap can be swallowed (e.g. while a skill list closes): with the command screen still up
            // and nobody marked, it is tapped once more
            if (i == null && taps == 0 && !again && now - t0 > AF_AGAIN_MS) {
                again = true
                ctx.refresh()
                val command = ctx.find("battle_attack_button") != null
                val ready = s.anotherForce != null && read(ctx) { forceReady(s.anotherForce.full, it) } == true
                MacroLog.i("Another Force: nobody marked ${tenths(now - t0)} s after the button (command screen ${if (command) "still up" else "gone"}, bar ${if (ready) "ready" else "not ready"})")
                if (command && ready) { ctx.tapExact(AF_BUTTON); continue }
            }
            if (i == null) {
                if (bare == 0L) bare = now
                if (gone > AF_GONE_MS) break
                if (taps > 0 && now - bare > AF_PAUSE_SHOT_MS && pauseShotRun !== ctx) {
                    pauseShotRun = ctx
                    runCatching { ctx.saveScreenShot("Another Force: no character marked for a while") }
                }
                ctx.waitExact(AF_POLL_MS)
                continue
            }
            if (bare != 0L && taps > 0) { unmarked += now - bare; longest = maxOf(longest, now - bare) }
            bare = 0L
            seen = now
            if (i != slot) { slot = i; since = now }
            var n = s.forceSkills[i].toIntOrNull() ?: 0
            if (n != 0 && now - since > AF_STUCK_MS) {
                if (refused.add(i)) MacroLog.i("character ${i + 1}: skill $n isn't taken in Another Force; normal attack as well")
                if (taps % 2 == 0) n = 0
            }
            ctx.tapExact(Point(SKILL_X[n], SKILL_ROW_Y))
            taps++
            ctx.waitExact(AF_TAP_GAP_MS)
        }
        if (taps == 0) {
            Trail.missing(ctx, "Another Force: no character to pick a skill for after the button was tapped")
            return false
        }
        MacroLog.i("Another Force over after ${(System.currentTimeMillis() - t0) / 1000} s, $taps skill taps " +
            "(no character marked for ${tenths(unmarked)} s, longest ${tenths(longest)} s; end screen checks ${tenths(checking)} s)")
        return true
    }

    /** The colours read at the bar's points, for the log. */
    private fun barColours(full: Boolean, pixel: (Double, Double) -> Rgb) =
        (if (full) AF_FULL_X else AF_HALF_X).joinToString { x -> pixel(x, AF_BAR_Y).let { "$x: ${it.r}/${it.g}/${it.b}" } }

    private fun tenths(ms: Long) = "${ms / 1000}.${ms % 1000 / 100}"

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
