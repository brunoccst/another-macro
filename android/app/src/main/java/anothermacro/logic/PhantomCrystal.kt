package anothermacro.logic

import macroforge.*
import macroforge.logic.Parts

import org.opencv.core.Core
import org.opencv.core.Mat
import org.opencv.core.MatOfByte
import org.opencv.core.Scalar
import org.opencv.core.Size
import org.opencv.imgcodecs.Imgcodecs
import org.opencv.imgproc.Imgproc
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToLong

/**
 * The Phantom Crystal Dimension, entered with a White Key:
 *
 *  1. the "!" over the Another Dungeon door (from anywhere on the field with the `go_to_door`
 *     option: DungeonDoor.kt) → the glowing "???" tab → "Phantom Crystal
 *     Dimension" → Hard ("Using White Key×1") → Move;
 *  2. every world: open every chest (each shows a "!" when the party is close), tap the cats,
 *     then take a portal (any other "!"). A "!" that opens the paw stamp menu is cancelled
 *     (claiming is left to the user). A world with a fixed route (the macro's `worlds:` data,
 *     picked by the world's title) is walked by it; any other world, or a route that loses its
 *     way, is swept: walked end to end in short steps, looking for "!"s. A swept world logs a
 *     draft route ("route draft for world ...") to copy into the data;
 *  3. a world that moves on by itself once emptied is followed;
 *  4. the Cape or the final world: its chests, then the "!" on the stairs out; Congratulations;
 *  5. the Last World: the run stops after the chests, before talking to the Sensationalist, so
 *     the user talks to them and chooses the reward. The World's Cape: the run looks for their "!"
 *     (never talking to them) and stops for the user only when it is there; otherwise it takes
 *     the stairs out and finishes the dimension.
 *
 * No area map is used. Nothing is bought: every tap goes through the same purchase guard as the
 * rest of the app. The dimension itself: docs/knowledge-base/dungeons/phantom-crystal.md.
 */
object PhantomCrystal {
    private const val ICONS = "templates/another_dungeon/"
    private val AD_CLOSE = Point(0.88, 0.03)

    private class Run(val ctx: Context) {
        val start = System.currentTimeMillis()
        var world = 1
        /** The part run asked for (from, to, repeat, dry_run: macroforge.logic.Parts), by world; null = the whole dimension. */
        var parts: Parts.Range? = null
        var partOptions = true
        /** The part run's start world was checked. */
        var partChecked = false
        /** The pass of a repeated part run now walking (1-based). */
        var pass = 1
        /** The part run reached the end of its last world: it stops there, before the way on. */
        var partEnd = false
        /** The run entered the dimension itself, so [world] is the world's real place in it (started inside, it isn't known). */
        var entered = false
        val items = LinkedHashMap<String, Int>()
        var chests = 0
        var stamps = 0
        var cape = false
        /** The Last World: after its chests the run stops before the Sensationalist (the user talks to them). */
        var last = false
        /** The height (screen y) of the Cape cat's "!", once its stamp was taken: a person's "!" sits higher. */
        var catY: Double? = null
        /** "!" spots that open a menu (the stamp cat, the notice board): screen x in the current world. */
        val skip = ArrayList<Point>()
        /** The fixed routes of the macro's `worlds:` data. */
        val routes: List<WorldRoute> = loadRoutes(ctx)
        /** The current world's title, as its banner was read on arrival ("" = not read). */
        var title = ""
        /** The next world's title, read during the fade into it (its banner hides the field's buttons, so it is gone once they show). */
        var nextTitle = ""
        /** The banner that showed on the black of the fade into the current world (a bonus world's "You got 20 stamps"), "" = none. */
        var arrival = ""
        /** The same for the next world, read during the fade into it. */
        var nextArrival = ""
        /** The current world is a bonus world (its route says so): it is not counted in the world's number. */
        var bonus = false
        /** The current world's route, for the chests it should give. */
        var current: WorldRoute? = null
        /** Per world: what its chests and cats gave against what the world holds (told at the end). */
        val worldItems = ArrayList<String>()
        /** The `rewards:` data: what each world holds. */
        val rewards: List<WorldReward> = loadRewards(ctx)
        /** The item banners read in the current world, one per chest (normalized text). */
        val loot = ArrayList<String>()
        /** The current world was looked at / its items are already in [worldItems]. */
        var seen = false
        var noted = false
        /** The chest count when the current world began. */
        var chestsAtStart = 0
        /** Chest steps of the current world left out because an earlier run already took them. */
        var takenEarlier = 0
        /** The stamp count when the current world began. */
        var stampsAtStart = 0
        /** An earlier run already took the current world's cat stamp. */
        var catEarlier = false
        /** The current world is walked by its fixed route (not swept). */
        var routed = false
        /** The current world was looked around after all (no route, or the route lost its way). */
        var fell = false
        /** Draft routes logged so far this run. */
        var drafted = 0
        // the draft route: how far the party walked from where it arrived (walk.yaml distance, + = right),
        // and the steps so far
        val walkTable by lazy { Route.table(ctx) }
        var pos = 0.0
        var mark = 0.0
        val draft = ArrayList<String>()
        /** Every world that had to be looked around (no fixed route, or the route lost its way): told to the user at the end. */
        val swept = ArrayList<String>()
        /** The party is inside the dimension (it entered, or the run started inside): only then a stop can be resumed. */
        var within = false
        /** Every time the run stopped for a reason of its own while inside and went on again: told to the user at the end. */
        val resumed = ArrayList<String>()
        /** The last resort was used: how it ended ("" = not used). */
        var quit = ""
        /** The test hook `test_stuck_world` already fired (it fires once per run). */
        var testStuckDone = false
        /**
         * How far the party stands from where the route expects it, read at the last "!" taken: the "!"'s screen x
         * minus the x the route gave (+ = the "!" sits right of its spot, so the party is short of it and must walk right).
         */
        var offset = 0.0
        /** The way of the route's last walk (+1 right, -1 left): where a "!" is looked for first when no offset is known. */
        var lastDir = 1.0
        /** How far a "!" moves on screen per ms of hold (fraction of the screen width), once measured by a nudge. */
        var perMs: Double? = null
        /** The screen went dark (a fade) since the current world began: the party may already be in the next world. */
        var fadeSeen = false
        fun newWorld() { loot.clear(); seen = false; noted = false; fadeSeen = false; offset = 0.0; lastDir = 1.0; skip.clear(); title = nextTitle; nextTitle = ""; arrival = nextArrival; nextArrival = ""; bonus = false; current = null; chestsAtStart = chests; takenEarlier = 0; stampsAtStart = stamps; catEarlier = false; routed = false; fell = false; pos = 0.0; mark = 0.0; draft.clear() }
    }

    private val Run.dry: Boolean get() = parts?.dryRun == true

    /** The macro file the `worlds:` routes are read from. */
    private const val MACRO = "phantom-crystal"

    /**
     * A world's fixed route (the macro's `worlds:` list): [title] = words of the world's title
     * banner; [steps] from where the party arrives:
     * `L 1200` / `R 1200` hold left/right that many ms from rest, `U` / `D` flick up/down,
     * `wait 1.5`, `chest [x y]` / `cat [x y]` tap the "!" there (the one nearest that screen spot,
     * else the one nearest the middle) and take the item / stamp, `portal [x y]` take the way on,
     * `stairs [x y]` take the stairs out of the dimension, `sensationalist` look for the
     * Sensationalist's "!" here (the run stops for the user when it shows), `moves_on` wait for
     * the world to move on by itself. [world] = the world's place in the run (1 = the first world):
     * the route is picked by it only when the title wasn't read at all (World I always, being the
     * first room). [arrival] = words of the banner that shows on the black of the fade into the world
     * (a bonus world's "You got 20 stamps"): the route is picked by them before the title, which that
     * world's banner may cut. [bonus] = a bonus world: it never counts in the world's number. [cutTitle] = what
     * is left of the world's name when its banner is cut: the route is picked when the read is exactly that.
     */
    data class WorldRoute(val title: String, val steps: List<String>, val world: Int? = null,
                          val arrival: List<String> = emptyList(), val bonus: Boolean = false, val cutTitle: String = "")

    /**
     * What a world holds (the macro's `rewards:` list): [world] = words of its title, [items] = the name its banner
     * reads, one per chest ('|' between names one chest may give), [count] = how many when the names can't be told apart.
     */
    data class WorldReward(val world: String, val items: List<String>, val count: Int)

    /** The `rewards:` list of a parsed macro file. */
    internal fun rewards(macroFile: Map<String, Any?>): List<WorldReward> =
        (macroFile["rewards"] as? List<*>).orEmpty().mapNotNull { w ->
            val m = w as? Map<*, *> ?: return@mapNotNull null
            val world = m["world"]?.toString()?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val items = (m["items"] as? List<*>).orEmpty().map { it.toString().trim() }.filter { it.isNotEmpty() }
            val count = m["count"]?.toString()?.trim()?.toIntOrNull() ?: items.size.takeIf { m["items"] is List<*> }
            count?.let { WorldReward(world, items, it) }
        }

    private fun loadRewards(ctx: Context): List<WorldReward> =
        runCatching { (ctx.findMacro(MACRO) as? FlowScenario)?.spec?.let { rewards(it) } }.getOrNull() ?: emptyList()

    /**
     * The rewards of the world the party is in: by its route's title, else as the Last World or the Cape, else by the
     * words of its title banner. Null = the world isn't known.
     */
    internal fun rewardFor(rewards: List<WorldReward>, route: WorldRoute?, title: String, last: Boolean = false, cape: Boolean = false): WorldReward? {
        val key = route?.title ?: if (last) "Last World" else if (cape) "World's Cape" else null
        if (key != null) return rewards.firstOrNull { it.world.equals(key, ignoreCase = true) }
        val t = worldName(title)
        return rewards.firstOrNull { val w = worldName(it.world); w.isNotEmpty() && Regex("(^| )${Regex.escape(w)}( |$)").containsMatchIn(t) }
    }

    /**
     * Which of [items] no banner in [loot] gave. Null unless that is certain: each of the [taken] chests has its
     * banner, and each banner names a different item.
     */
    internal fun missingNames(items: List<String>, loot: List<String>, taken: Int): List<String>? {
        if (items.isEmpty() || loot.size != taken) return null
        val left = items.toMutableList()
        for (banner in loot) {
            val got = left.firstOrNull { item -> item.split('|').any { " ${Ocr.norm(it)} " in " ${Ocr.norm(banner)} " } } ?: return null
            left.remove(got)
        }
        return left.map { it.replace("|", " or ") }
    }

    /** Every step word a route may use (also checked by the repository's tests). */
    val STEP_WORDS = setOf("l", "r", "u", "d", "wait", "chest", "cat", "portal", "stairs", "sensationalist", "moves_on", "wall")

    /** The `worlds:` routes of a parsed macro file. */
    @Suppress("UNCHECKED_CAST")
    internal fun routes(macroFile: Map<String, Any?>): List<WorldRoute> =
        (macroFile["worlds"] as? List<*>).orEmpty().mapNotNull { w ->
            val m = w as? Map<String, Any?> ?: return@mapNotNull null
            val t = m["title"]?.toString()?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            WorldRoute(t, (m["route"] as? List<*>).orEmpty().map { it.toString().trim() }.filter { it.isNotEmpty() },
                m["world"]?.toString()?.trim()?.toIntOrNull(),
                (m["arrival"] as? List<*>).orEmpty().map { it.toString().trim().lowercase() }.filter { it.isNotEmpty() },
                m["bonus"]?.toString()?.trim()?.lowercase() == "true",
                m["cut_title"]?.toString()?.let { Ocr.norm(it) }.orEmpty())
        }

    private fun loadRoutes(ctx: Context): List<WorldRoute> =
        runCatching { (ctx.findMacro(MACRO) as? FlowScenario)?.spec?.let { routes(it) } }.getOrNull() ?: emptyList()

    /**
     * The route whose [WorldRoute.arrival] words all show in the banner read on the black of the fade into
     * the world; null when the banner is empty or no route lists it.
     */
    internal fun routeByArrival(routes: List<WorldRoute>, banner: String): WorldRoute? {
        val t = Ocr.norm(banner)
        if (t.isEmpty()) return null
        return routes.firstOrNull { it.arrival.isNotEmpty() && it.arrival.all { w -> Ocr.norm(w) in t } }
    }

    /** The world's own name in its title banner: the words after "Phantom Crystal Dimension". */
    /** The callable parts, in order: the numbered worlds, then the bonus worlds (called by name or by their number after the last world). */
    internal fun partRoutes(routes: List<WorldRoute>): List<WorldRoute> = routes.filter { !it.bonus } + routes.filter { it.bonus }

    internal fun worldName(title: String): String = Ocr.norm(title).replace(Regex("^.*?phantom crystal dimension"), "").trim()

    /**
     * The route for world number [world] whose banner read [title]: its title words in the banner,
     * else a close read; when the title wasn't read or only its bare word "World" was (the numeral
     * lost), or for the first world, whose numeral OCR misreads, the route kept for that place in the run.
     */
    internal fun routeFor(routes: List<WorldRoute>, title: String, world: Int = 0): WorldRoute? {
        val t = worldName(title)
        if (t.isNotEmpty()) routes.firstOrNull { it.cutTitle == t }?.let { return it }
        val byTitle = if (t.isEmpty()) null else
            routes.firstOrNull { val w = worldName(it.title); w.isNotEmpty() && Regex("(^| )${Regex.escape(w)}( |$)").containsMatchIn(t) }
                ?: routes.map { it to Ocr.similarity(worldName(it.title), t) }.filter { it.second >= 0.8 }.maxByOrNull { it.second }?.first
        if (byTitle != null) return byTitle
        return if (world > 0 && (t.isEmpty() || t == "world" || world == 1)) routes.firstOrNull { it.world == world } else null
    }

    /**
     * The world the last run identified (by banner or title), kept in memory so a later run started inside it, when the
     * title no longer shows, knows where it is. [endSteps] = the route steps the party walked when that run stopped at
     * the end of this world (a `to` stop): the next run walks them back to the arrival spot first; null = position unknown.
     * [taken] = the route steps (by index) whose chest or cat already gave its item here: a later run counts them as done.
     */
    internal data class KnownWorld(val title: String, val at: Long, val endSteps: List<String>? = null, val taken: Set<Int> = emptySet())

    @Volatile private var known: KnownWorld? = null

    /** A remembered world is trusted for this long (the party may be moved by hand in between). */
    internal const val KNOWN_WORLD_MAX_AGE_MS = 45 * 60_000L

    /** The route of the remembered world [k] when it is still fresh and listed in [routes]; else null. */
    internal fun rememberedRoute(routes: List<WorldRoute>, k: KnownWorld?, now: Long): WorldRoute? {
        if (k == null || now - k.at > KNOWN_WORLD_MAX_AGE_MS || now < k.at) return null
        return routes.firstOrNull { it.title == k.title }
    }

    /**
     * What to remember once the party has moved into another world: the one its [arrival] banner or [title] (both
     * read during the fade) identifies, else nothing. The world left behind is never kept.
     */
    internal fun knownAfter(routes: List<WorldRoute>, arrival: String, title: String, now: Long): KnownWorld? =
        (routeByArrival(routes, arrival) ?: routeFor(routes, title))?.let { KnownWorld(it.title, now) }

    /** How many times a run that stopped inside the dimension starts again from where the party stands. */
    internal const val MAX_RESUMES = 3
    private const val RESUME_WINDOW_MS = 10 * 60_000L

    /**
     * Is a stop worth resuming from inside? Not the stops meant for the user (the Last World, the
     * Sensationalist, a free-reward NPC), not a stop the user or the app asked for, and not a
     * problem with the phone itself (taps off, no capture, black screen).
     */
    internal fun resumable(reason: String): Boolean {
        val t = reason.lowercase()
        return listOf("stop requested", "safety stop", "taps are off", "no screen capture", "the screen stayed black",
            "last world:", "world's cape: the sensationalist", "an npc offers").none { t.startsWith(it) }
    }

    /** [partOptions]: read the part run options (from, to, ...) from the params; off when a dungeon macro runs it after a White Key (its own from/to are for its maps). */
    fun run(ctx: Context, partOptions: Boolean = true): String {
        val r = Run(ctx)
        r.partOptions = partOptions
        var outcome: String
        var windowEnd = 0L
        while (true) {
            try {
                outcome = inner(r)
                break
            } catch (s: StopScenario) {
                logDraft(r)
                val why = s.message ?: "stopped"
                outcome = why
                if (!r.within || !resumable(why) || r.parts != null) break
                if (r.resumed.isEmpty()) windowEnd = System.currentTimeMillis() + RESUME_WINDOW_MS
                if (r.resumed.size >= MAX_RESUMES || System.currentTimeMillis() > windowEnd) {
                    outcome = lastResort(r, why)
                    break
                }
                r.resumed += "'$why' in world ${r.world}"
                MacroLog.i("RESUMING (${r.resumed.size}/$MAX_RESUMES): stopped inside the dimension with '$why'; starting again from here")
                MacroLog.status("Phantom Crystal Dimension: stopped inside ('${why.take(60)}'), resuming (${r.resumed.size}/$MAX_RESUMES)")
                ctx.count("resumes")
                runCatching { prepareResume(r) }.onFailure { MacroLog.e("could not get ready to resume", it) }
            }
        }
        // a run that stops inside a world (the Last World, the Cape, a failure) still tells what that world gave
        if (r.seen && !r.noted) noteWorldItems(r)
        val secs = (System.currentTimeMillis() - r.start) / 1000
        val items = r.items.entries.joinToString { "${it.key} ×${it.value}" }.ifEmpty { "none read" }
        val text = "$outcome — ${secs / 60}m ${secs % 60}s; worlds ${r.world}${if (r.cape) " (ended in the Cape)" else ""}; " +
            "chests ${r.chests}, stamps ${r.stamps}; items: $items" +
            (if (r.worldItems.isEmpty()) "" else "; per world: ${r.worldItems.joinToString(", ")}") +
            (if (r.swept.isEmpty()) "" else "; LOOKED AROUND (no fixed path) in: ${r.swept.joinToString("; ")} ${if (r.drafted > 0) " (draft routes in the log)" else ""}") +
            (if (r.resumed.isEmpty()) "" else "; RESUMED ${r.resumed.size}× after: ${r.resumed.joinToString("; ")}")
        // (a part run is left out of the run log that the Statistics and par times read)
        if (r.parts == null) runCatching {
            val o = org.json.JSONObject().put("when", java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US).format(java.util.Date(r.start)))
                .put("dungeon", "Phantom Crystal Dimension").put("seconds", secs).put("outcome", outcome).put("worlds", r.world)
                .put("cape", r.cape).put("chests", r.chests).put("stamps", r.stamps).put("items", org.json.JSONObject(r.items as Map<*, *>))
                .put("looked_around", org.json.JSONArray(r.swept)).put("resumed", org.json.JSONArray(r.resumed))
            if (r.quit.isNotEmpty()) o.put("quit", r.quit)
            java.io.File(ctx.debugDir.parentFile, "runs.log").appendText(o.toString() + "\n")
        }.onFailure { MacroLog.e("could not save the run report", it) }
        MacroLog.status(text)
        return text
    }

    /** The world a resumed run starts from: [title] and its place [world] in the run. */
    internal data class ResumeState(val title: String, val world: Int)

    /**
     * Where a resume stands. With no fade since the world was read, it is the same world (name kept).
     * After a fade the party is in the next world: its title is the one read during the fade ([nextTitle],
     * "" = not read, then the world is looked around) and the place moves on by one.
     */
    internal fun resumeState(title: String, nextTitle: String, world: Int, fadeSeen: Boolean, bonus: Boolean = false) =
        // a bonus world is not counted: the world after it keeps the number the party had before it
        if (fadeSeen) ResumeState(nextTitle, if (bonus) world else world + 1) else ResumeState(title, world)

    /** A banner shown on the black of a fade (or right after it): an item list or a stamp notice. */
    internal enum class Banner { ITEM, STAMP }

    internal fun bannerIn(all: String): Banner? = when {
        "obtained" in all -> Banner.ITEM
        "stamp" in all && ("you got" in all || "filled out" in all) -> Banner.STAMP
        else -> null
    }

    /** Get the field ready for another go from where the party stands: banner closed, no remembered spots, the world read again. */
    private fun prepareResume(r: Run) {
        val ctx = r.ctx
        ctx.refresh()
        if (bannerOpen(ctx)) dismiss(ctx)
        // a portal wrongly put on the skip list is a likely cause of "no way out"
        r.skip.clear()
        // the party moved on: tell what the world it left gave, and start the next one's count
        if (r.fadeSeen) {
            if (r.seen && !r.noted) noteWorldItems(r)
            r.loot.clear(); r.seen = false; r.noted = false; r.current = null
            r.takenEarlier = 0; r.catEarlier = false; r.stampsAtStart = r.stamps
        }
        // (no fade since the world was read: still the same world, so its name and place are kept)
        val resumed = resumeState(r.title, r.nextTitle, r.world, r.fadeSeen, r.bonus)
        r.title = resumed.title
        r.world = resumed.world
        if (r.fadeSeen) { r.arrival = r.nextArrival; r.bonus = false; r.chestsAtStart = r.chests }
        r.nextArrival = ""
        r.fadeSeen = false
        r.nextTitle = ""
        r.routed = false
        r.offset = 0.0
        r.pos = 0.0; r.mark = 0.0; r.draft.clear()
    }

    /**
     * Still stuck after the resumes: Menu → Quit, if the dimension's Menu has it (the rest of the
     * dimension is lost, the routine goes on). Any other way the Menu words it is only logged, so
     * the next stuck run can be taught it; the run then ends inside, said so in the outcome.
     */
    private fun lastResort(r: Run, why: String): String {
        val ctx = r.ctx
        MacroLog.i("LAST RESORT: still stuck inside after ${r.resumed.size} resumes ('$why'): Menu -> Quit")
        // only a proven way out counts: an error or a stop on the way is never "left"
        val result = try { quitDimension(r) } catch (e: Exception) { Quit(false, "Quit did not finish: ${e.message}") }
        r.quit = result.note
        return if (result.left) "stuck in world ${r.world} ('$why'): left the dimension with Menu → Quit; the rest of it is lost"
        else "$why; still inside the dimension, finish it by hand (${result.note})"
    }

    /** How the last resort ended: [left] only when the screen outside the dimension was seen. */
    private data class Quit(val left: Boolean, val note: String)

    /**
     * Where to tap the "Quit" word of a text line: the middle of the line when it is the whole line, else
     * the middle of that word's share of the line (the reader joins two buttons into one line: "Quit Other").
     * Null when the line has no such word.
     */
    internal fun quitSpot(text: String, box: Region): Point? {
        val t = text.trim()
        val m = Regex("(?i)(^|\\s)(quit)(?=\\s|$)").find(t) ?: return null
        val word = m.groups[2]!!.range
        return Point(box.x + box.w * (word.first + word.last + 1) / 2.0 / t.length, box.center.y)
    }

    /** The field outside the dimension: its bottom bar has more than Menu and Rewards. */
    private fun outside(ctx: Context): Boolean {
        ctx.refresh()
        if (dark(ctx) || ctx.find("field_menu_button") == null) return false
        val words = ctx.readText(Region(0.0, 0.82, 0.6, 0.18)).flatMap { Ocr.norm(it.text).split(' ') }
        return words.any { "quests" in it || "diary" in it || it == "map" }
    }

    /** Open the Menu, log its options, and tap Quit (and its confirmation) when there is such an option. */
    private fun quitDimension(r: Run): Quit {
        val ctx = r.ctx
        ctx.refresh()
        if (bannerOpen(ctx)) dismiss(ctx)
        val menu = ctx.find("field_menu_button") ?: return Quit(false, "no Menu button in view")
        ctx.tapExact(menu.center); ctx.wait(2.0)
        val lines = ctx.readText().filter { Ocr.norm(it.text) != "am" }
        MacroLog.i("the dimension's Menu shows: ${lines.joinToString(" | ") { "${it.text} (${"%.2f".format(it.center.x)}, ${"%.2f".format(it.center.y)})" }.take(400)}")
        val quit = lines.firstNotNullOfOrNull { quitSpot(it.text, it.box) }
        if (quit == null) {
            // close the Menu again, so the party isn't left in it
            ctx.tapExact(Point(0.95, 0.08)); ctx.wait(1.0)
            return Quit(false, "the Menu has no Quit option; its words are in the log")
        }
        ctx.tapExact(quit); ctx.wait(2.0)
        // a confirmation box: the answer that goes ahead (never a purchase: every tap goes through the guard)
        val after = ctx.readText()
        MacroLog.i("after Quit: ${after.joinToString(" | ") { it.text }.take(200)}")
        fun agree(lines: List<Ocr.Line>) {
            val button = lines.firstOrNull { val t = Ocr.norm(it.text); t == "yes" || t == "ok" } ?: return
            if (Price.refuses(lines.joinToString(" ") { it.text })) ctx.stop("safety stop: leaving the dimension asks for a cost, not answered")
            ctx.tapExact(button.center)
        }
        agree(after); ctx.wait(2.0)
        // wait for the way out of the dimension: the field outside, or the Another Dungeon screen
        val end = System.currentTimeMillis() + 40_000
        while (System.currentTimeMillis() < end) {
            val l = ctx.readText()
            val all = l.joinToString(" ") { Ocr.norm(it.text) }
            if ("congratulations" in all || "obtained dungeon items" in all) { finish(r); return Quit(true, "quit: left the dimension") }
            if (l.any { Ocr.norm(it.text) == "another dungeon" }) { ctx.tapExact(AD_CLOSE); ctx.wait(2.0); return Quit(true, "quit: left the dimension") }
            if (outside(ctx)) return Quit(true, "quit: left the dimension")
            // yes/ok again when a second box shows
            agree(l)
            ctx.wait(1.0)
        }
        return Quit(false, if (inside(ctx)) "Quit was tapped but the party is still inside" else "Quit was tapped but the way out was never seen")
    }

    private fun inner(r: Run): String {
        val ctx = r.ctx
        // part run options (from, to, repeat, dry_run), by world: checked before anything is tapped
        if (r.partOptions) Parts.parse(ctx.params, partRoutes(r.routes).map { listOf(worldName(it.title)) }).let { p ->
            p.error?.let { ctx.stop("failed: $it") }
            r.parts = p.range!!.takeIf { it.partial }
        }
        r.parts?.let { p ->
            MacroLog.i("Phantom Crystal Dimension: part run, ${Parts.outcome(p, 1, "world")}")
        }
        // a world's title or an item banner hides the field's buttons for a few seconds: look again before
        // taking this for the outside
        // started inside: the world's title banner may still show (it hides the bar), and is only read now
        fun readTitle() {
            val t = ctx.readText(Region(0.1, 0.0, 0.8, 0.3)).filter { Ocr.norm(it.text) != "am" }.joinToString(" ") { it.text.trim() }
            if ("phantom crystal" in Ocr.norm(t) && Ocr.norm(t).length > Ocr.norm(r.title).length) r.title = t
        }
        readTitle()
        var isInside = inside(ctx)
        for (i in 0 until 6) {
            // the field outside, with its whole bottom bar in view, needs no second look
            if (isInside || outside(ctx)) break
            readTitle()
            // an item or stamp banner left open (it hides the bar): close it
            val top = ctx.readText(Region(0.15, 0.0, 0.7, 0.25)).joinToString(" ") { Ocr.norm(it.text) }
            if ("obtained" in top || "stamp" in top) dismiss(ctx) else ctx.wait(1.0)
            isInside = inside(ctx)
        }
        if (!isInside) {
            known = null
            // a resume never enters again (it would spend a White Key): the party is no longer inside
            if (r.resumed.isNotEmpty()) { r.within = false; ctx.stop("not inside the dimension any more (after ${r.resumed.size} resume(s))") }
            // a part run past the first world never enters (it would spend a White Key)
            if (r.parts?.neverEnters == true) ctx.stop("failed: part run: ${Parts.startError(r.parts!!, null, "world")}")
            enter(r); r.entered = true
        }
        r.within = true
        while (true) {
            MacroLog.status("Phantom Crystal Dimension: world ${r.world}${if (r.cape) " (the Cape)" else ""}")
            when (clearWorld(r)) {
                Next.WORLD -> { logDraft(r); noteWorldItems(r); if (!r.bonus) r.world++; r.newWorld() }
                Next.END -> { logDraft(r); noteWorldItems(r); return if (r.partEnd) Parts.outcome(r.parts!!, r.pass, "world") else finish(r) }
            }
        }
    }

    private enum class Next { WORLD, END }

    // --- 1. entering ------------------------------------------------------------------
    /** Inside already: a field whose bottom bar has only Menu and Rewards (outside it has Quests, Tomes, Diary, Map). */
    internal fun inside(ctx: Context): Boolean {
        ctx.refresh()
        if (ctx.find("field_menu_button") == null) return false
        // OCR may read the bar as one line ("Menu Rewards")
        val words = ctx.readText(Region(0.0, 0.82, 0.6, 0.18)).flatMap { Ocr.norm(it.text).split(' ') }
        // ...or as one word ("MenuRewards")
        return words.any { "rewards" in it } && words.none { it == "quests" || it == "map" || it == "diary" || "quests" in it || "diary" in it }
    }

    private fun enter(r: Run) {
        val ctx = r.ctx
        MacroLog.status("Entering the Phantom Crystal Dimension")
        // the basic macro dungeon-door (DungeonDoor.kt): the door's "!" (the trip to it from anywhere on the field
        // with go_to_door on), the "???" tab, Expand -> Illusion World when the label isn't in view, the label
        val v = DungeonDoor.via(ctx, DungeonDoor.Door(DungeonDoor.PHANTOM, "???", "Illusion World", null, "Phantom Crystal", 0.9), whiteKey = false)
        if (!v.ok) {
            if (v.notFound) {
                ctx.tapExact(AD_CLOSE); ctx.wait(1.5)
                ctx.stop("no White Key: the Phantom Crystal Dimension isn't open (${v.reason.removePrefix("failed: ").take(160)})")
            }
            ctx.stop(v.reason)
        }
        v.searched?.let { MacroLog.i("off the fixed path (door map): $it") }
        // the level's icon in front of "Hard" can be read into the word ("OHard", 2026-11-23: the run stopped
        // with the entry on screen), and the panel slides in from the right: look for up to 8 s
        fun hardEntry() = ctx.readText().firstOrNull { val t = Ocr.norm(it.text).replace(" ", ""); t.endsWith("hard") && t.length <= 6 && it.center.x > 0.6 }
        var hard = hardEntry()
        val until = System.currentTimeMillis() + 8000
        while (hard == null && System.currentTimeMillis() < until) { ctx.wait(0.5); hard = hardEntry() }
        if (hard == null) {
            // close the Another Dungeon screen, so the next macro of a routine starts from the field
            ctx.tapExact(AD_CLOSE); ctx.wait(1.5)
            ctx.stop("failed: no Hard entry for the Phantom Crystal Dimension")
        }
        ctx.tapExact(hard.center); ctx.wait(2.0)
        val lines = ctx.readText()
        if (lines.none { Ocr.norm(it.text).contains("white key") }) {
            lines.firstOrNull { Ocr.norm(it.text) == "back" }?.let { ctx.tapExact(it.center) }
            ctx.stop("the entry doesn't use a White Key: ${lines.joinToString(" | ") { it.text }.take(200)}")
        }
        // never Skip here: it would spend a Cat Express Ticket
        val move = lines.firstOrNull { Ocr.norm(it.text) == "move" } ?: ctx.stop("failed: no Move button")
        ctx.tapExact(move.center)
        ctx.count("entered")
        waitForWorld(ctx, 30) || ctx.stop("failed: didn't arrive in the Phantom Crystal Dimension")
    }

    // --- 2-4. a world -------------------------------------------------------------------
    /**
     * Take everything in this world, then leave it. Walks to one end and back so every chest
     * comes close enough to show its "!", tapping chests (and cats) as they show.
     */
    private fun clearWorld(r: Run): Next {
        val ctx = r.ctx
        // the world's title banner ("Phantom Crystal Dimension <world>") shows for a few seconds on arrival
        repeat(4) {
            ctx.refresh()
            val title = ctx.readText(Region(0.1, 0.0, 0.8, 0.3)).filter { Ocr.norm(it.text) != "am" }.joinToString(" ") { it.text.trim() }
            if (Ocr.norm(title).length > Ocr.norm(r.title).length) r.title = title
            if (!r.last && "last world" in Ocr.norm(r.title)) { r.last = true; MacroLog.i("the Last World") }
            if (!r.cape && "cape" in Ocr.norm(r.title)) { r.cape = true; MacroLog.i("the World's Cape") }
            if (!r.last) ctx.wait(0.8)
        }
        r.seen = true
        MacroLog.i("World ${r.world}: title '${r.title}'")
        // test hook (never in a macro's options): param test_stuck_world = N forces "no way out" once in world N
        // (the N-th world of the run), to exercise the resume path live
        if (!r.testStuckDone && ctx.params["test_stuck_world"]?.trim() == "${r.world}") {
            r.testStuckDone = true
            MacroLog.i("test: forcing 'no way out' in world ${r.world}")
            ctx.stop("no way out of world ${r.world} found (test_stuck_world)")
        }
        // a bonus world is known by the banner on the black of the fade into it (its title banner is cut); it has no number
        val identified = routeByArrival(r.routes, r.arrival) ?: routeFor(r.routes, r.title, if (r.entered) r.world else 0)
        // started inside a world whose title no longer shows: the world the last run identified (while the party stayed inside)
        val rem = if (identified == null && !r.entered && worldName(r.title).isEmpty()) rememberedRoute(r.routes, known, System.currentTimeMillis()) else null
        if (rem != null) {
            val k = known!!
            if (!rem.bonus) rem.world?.let { r.world = it }
            MacroLog.i("World ${r.world}: title not read, using the last world identified: '${rem.title}' (${(System.currentTimeMillis() - k.at) / 60_000} min ago, the party stayed inside)")
            if (k.endSteps != null && !walkBack(r, k.endSteps)) MacroLog.i("World ${r.world}: the last stop's walk cannot be undone (wall step): the route starts from where the party stands")
        }
        // started inside, the title gone and nothing remembered: `from` says which world the party is in
        val told = if (identified == null && rem == null && !r.entered && !r.partChecked && worldName(r.title).isEmpty())
            r.parts?.takeIf { it.fromGiven }?.let { partRoutes(r.routes).getOrNull(it.from) } else null
        if (told != null) {
            if (!told.bonus) told.world?.let { r.world = it }
            MacroLog.i("World ${r.world}: title not read: taken to be '${told.title}' because `from` says so (not checked on screen); the route starts where the party stands")
        }
        val route = identified ?: rem ?: told
        // only a run that knows the world from memory is coming back to it: what it already gave there stays done
        val taken = if (rem != null) known?.taken.orEmpty() else emptySet()
        if (route != null) known = KnownWorld(route.title, System.currentTimeMillis(), taken = known?.takeIf { it.title == route.title }?.taken.orEmpty())
        r.current = route
        if (route?.bonus == true) { r.bonus = true; MacroLog.i("a bonus world: '${route.title}' (not counted in the world number)") }
        val parts = r.parts
        val at = route?.let { partRoutes(r.routes).indexOf(it) }?.takeIf { it >= 0 }
        if (parts != null) {
            if (!r.partChecked) { r.partChecked = true; Parts.startError(parts, at, "world")?.let { ctx.stop("failed: part run: $it") } }
            if (at != null && route?.bonus != true && at > parts.to) ctx.stop("failed: part run: the party is in world ${at + 1}, past world ${parts.to + 1}")
            if (r.dry && route?.bonus == true && !(parts.stopsBeforeExit && at == parts.to)) ctx.stop("failed: dry run: a bonus world moves on only after its cats are taken (nothing is tapped in a dry run)")
            if (r.dry && route == null) ctx.stop("failed: dry run: this world has no fixed route (a look around would tap its chests)")
        }
        if (route != null && parts != null && parts.stopsBeforeExit && at != null && at == parts.to) {
            // the part's last world: its chests and cats, but not the way on
            val keep = route.steps.takeWhile { it.substringBefore(' ').lowercase() !in setOf("portal", "stairs", "sensationalist", "moves_on") }
            while (true) {
                when (followRoute(r, route.copy(steps = keep), taken)) {
                    RouteOut.DONE -> {}
                    else -> ctx.stop("failed: part run: world ${r.world}'s route did not finish (a \"!\" was missing or the world moved on)")
                }
                if (r.pass >= parts.repeat) break
                // another pass: back to the arrival spot by the route's net hold, then the same route again (dry run only: nothing is taken)
                if (!walkBack(r, keep)) ctx.stop("failed: part run: repeat cannot walk back to the arrival spot of world ${r.world}: its route has a wall step")
                r.pass++
                MacroLog.i("part run: pass ${r.pass}/${parts.repeat} starts at the arrival spot (walked back by the route's net hold; the spot is approximate)")
            }
            known = KnownWorld(route.title, System.currentTimeMillis(), keep, known?.taken.orEmpty())
            r.partEnd = true; MacroLog.status("Phantom Crystal Dimension: world ${r.world}: part run done, stopped before the way on"); return Next.END
        }
        if (route == null) sweptNote(r, "no fixed route")
        else {
            r.routed = true
            when (followRoute(r, route, taken)) {
                RouteOut.WORLD -> return Next.WORLD
                RouteOut.END -> return Next.END
                RouteOut.DONE -> return afterRoute(r, route)
                // everything before the way out was taken: look for the way out only, not the whole world again
                RouteOut.EXIT -> { sweptNote(r, "the way out wasn't where the route said: looked for it only"); return exitOnly(r) }
                // a "!" the route expected wasn't there: look around from here
                RouteOut.LOST -> { r.routed = false; sweptNote(r, "the route lost its way") }
            }
        }
        var dir = -1.0
        var ends = 0
        var steps = 0
        while (ends < 2 && steps < 40) {
            steps++
            fadeCheck(r)?.let { return it }
            // chests first, then cats
            when (takeNearby(r)) {
                Taken.LEFT -> return Next.WORLD
                Taken.END -> return Next.END
                Taken.SOME -> continue
                Taken.NONE -> {}
            }
            // a closed chest in view without a "!" yet: walk toward it
            val chest = closedChests(ctx).minByOrNull { abs(it.x - 0.5) }
            if (steps % 5 == 1) MacroLog.i("World ${r.world}: looking around (step $steps, ends $ends${chest?.let { ", closed chest at x ${"%.2f".format(it.x)}" } ?: ""})")
            if (chest != null && abs(chest.x - 0.5) > 0.05) {
                walk(r, if (chest.x < 0.5) -1.0 else 1.0, 350)
                continue
            }
            if (!stride(r, dir, 700)) { ends++; dir = -dir }
            fadeCheck(r)?.let { return it }
        }
        // the Last World: its chests are taken; the Sensationalist's reward is the user's choice
        if (r.last) ctx.stop(LAST_WORLD_STOP)
        // the Cape: never take the way out while the Sensationalist may be there; the user looks and
        // finishes the dimension
        if (r.cape) {
            capeCats(r)
            // stop only when the Sensationalist's "!" is seen, else take the stairs out
            if (sensationalistInCape(r)) ctx.stop(CAPE_STOP)
            return capeExit(r)
        }
        // nothing left to take: a portal (or, in the Cape / final world, the stairs out)
        return leave(r)
    }

    private const val LAST_WORLD_STOP = "Last World: chests taken; the Sensationalist is left for you (free Treatise/Codex/Opus of your choice, then the way out)"
    private const val CAPE_STOP = "World's Cape: the Sensationalist is here! Chests and cat taken; " +
        "talk to him and choose your free Treatise/Codex/Opus, then take the stairs out"

    private enum class RouteOut { WORLD, END, DONE, LOST, EXIT }

    /**
     * Walk the world by its fixed route. LOST: a "!" the route expected didn't show (or the way on
     * didn't take the party on): the sweep takes over from where the party stands. The chest and cat steps in [taken]
     * were emptied by an earlier run: their walks are kept, their "!" is not looked for.
     */
    private fun followRoute(r: Run, route: WorldRoute, taken: Set<Int> = emptySet()): RouteOut {
        val ctx = r.ctx
        MacroLog.status("Phantom Crystal Dimension: world ${r.world}${if (r.cape) " (the Cape)" else ""}, fixed route")
        MacroLog.i("World ${r.world}: fixed route '${route.title}': ${route.steps.joinToString(", ")}")
        // the unfolded floating buttons' label can sit over a "!" near the right edge
        if (InputService.instance?.controls(true)?.first == true) Thread.sleep(400)
        var checked = false // the Sensationalist was looked for (Cape routes)
        for ((i, step) in route.steps.withIndex()) {
            val parts = step.split(Regex("\\s+"))
            val word = parts[0].lowercase()
            when (word) {
                "l", "r" -> {
                    val ms = parts.getOrNull(1)?.toDoubleOrNull() ?: 500.0
                    val signed = (if (word == "r") 1.0 else -1.0) * ms + walkCorrection(r)
                    r.lastDir = if (signed < 0) -1.0 else 1.0
                    walk(r, r.lastDir, abs(signed).roundToLong().coerceAtLeast(50))
                }
                "u", "d" -> AreaNav.flick(ctx, up = word == "u")
                "wall" -> wallHold(r, if (parts.getOrNull(1)?.lowercase() == "r") 1.0 else -1.0)
                "wait" -> ctx.wait(parts.getOrNull(1)?.toDoubleOrNull() ?: 1.0)
                "moves_on" -> when (afterLeaving(r)) {
                    Taken.LEFT -> return RouteOut.WORLD
                    Taken.END -> return RouteOut.END
                    else -> { MacroLog.i("World ${r.world}: route step ${i + 1}: the world didn't move on"); return RouteOut.LOST }
                }
                "sensationalist" -> {
                    MacroLog.status("World's Cape: is the Sensationalist here?")
                    var seen = false
                    for (look in 0 until 3) {
                        seen = personSeen(r, notStairs(r, ctx.refresh()))
                        if (seen) break
                        ctx.wait(0.5)
                    }
                    if (seen) ctx.stop(CAPE_STOP)
                    checked = true
                    MacroLog.i("World's Cape: no Sensationalist")
                }
                "chest", "cat", "portal", "stairs" -> {
                    if ((word == "chest" || word == "cat") && i in taken) {
                        if (word == "chest") r.takenEarlier++ else r.catEarlier = true
                        MacroLog.i("World ${r.world}: route step ${i + 1} '$step': already taken by an earlier run, counted as done")
                        continue
                    }
                    val x = parts.getOrNull(1)?.toDoubleOrNull()
                    val y = parts.getOrNull(2)?.toDoubleOrNull()
                    val at = if (x != null && y != null) Point(x, y) else null
                    val exit = (word == "portal" || word == "stairs") && (!r.cape || checked)
                    val b = routeBubble(r, word, at)
                    // a dry run looks at each chest and cat and never taps it
                    if (r.dry && (word == "chest" || word == "cat")) {
                        MacroLog.i(Parts.dryStop(word, i + 1, route.steps.size, b?.x ?: at?.x ?: 0.5, b?.y ?: at?.y ?: 0.5, b != null))
                        if (b != null && at != null && setsOffset(word)) r.offset = offsetOf(b.x, at.x)
                        continue
                    }
                    if (b == null) {
                        MacroLog.i("World ${r.world}: route step ${i + 1} '$step': no \"!\" there: " +
                            if (exit) "looking for the way out only" else "looking around instead")
                        return if (exit) RouteOut.EXIT else RouteOut.LOST
                    }
                    if (at != null) {
                        val off = offsetOf(b.x, at.x)
                        MacroLog.i("World ${r.world}: route step ${i + 1} '$step': expected (${"%.2f".format(at.x)}, ${"%.2f".format(at.y)}), " +
                            "found (${"%.2f".format(b.x)}, ${"%.2f".format(b.y)}): off by ${"%+.2f".format(off)} " +
                            "(${if (abs(off) < 0.02) "on the spot" else "the party is ${if (off > 0) "short of" else "past"} the spot"})")
                        if (setsOffset(word)) r.offset = off
                    }
                    val had = r.stamps
                    val chestsBefore = r.chests
                    val out = tapBubble(r, b)
                    // (a way out clears the memory, so this only marks items of the world the party is still in)
                    if ((word == "chest" && r.chests > chestsBefore) || (word == "cat" && (r.stamps > had || r.chests > chestsBefore)))
                        known = known?.let { it.copy(taken = it.taken + i) }
                    if (word == "chest" && out != Taken.LEFT && out != Taken.END && r.chests == chestsBefore)
                        MacroLog.i("World ${r.world}: MISS: route step ${i + 1} '$step' gave no \"Obtained\" banner (the chest was not opened)")
                    when (out) {
                        Taken.LEFT -> return if (word == "stairs") RouteOut.END else RouteOut.WORLD
                        Taken.END -> return RouteOut.END
                        else -> {
                            if (word == "cat" && r.cape && r.stamps > had) r.catY = b.y
                            if (word == "portal" || word == "stairs") {
                                MacroLog.i("World ${r.world}: route step ${i + 1} '$step': still in this world: looking " +
                                    if (exit) "for the way out only" else "around instead")
                                return if (exit) RouteOut.EXIT else RouteOut.LOST
                            }
                        }
                    }
                }
                else -> MacroLog.i("World ${r.world}: unknown route step '$step'")
            }
        }
        return RouteOut.DONE
    }

    /** The route ended in its world without leaving it: what the world still needs. */
    private fun afterRoute(r: Run, route: WorldRoute): Next {
        if (r.last) r.ctx.stop(LAST_WORLD_STOP)
        if (r.cape) {
            val words = route.steps.map { it.substringBefore(' ').lowercase() }
            if ("cat" !in words) capeCats(r)
            if ("sensationalist" !in words && sensationalistInCape(r)) r.ctx.stop(CAPE_STOP)
            return capeExit(r)
        }
        return leave(r)
    }

    /**
     * The "!" a route step taps: the one nearest the step's spot [at] when it gives one, else the
     * one nearest the middle (in the Cape, the stairs' "!" only for `stairs`, never for the
     * others). When none shows, the party is nudged a little either way (the route's holds can
     * end a little short or long).
     */
    private fun routeBubble(r: Run, kind: String, at: Point?): Point? {
        val ctx = r.ctx
        // a cat walks about: its "!" is looked for longer and further from the spot
        val lookMs = if (kind == "cat") 6000L else 2500L
        val near = if (kind == "cat") 0.25 else 0.12
        // the spot the "!" is expected at: the route's, moved by how far the party stood off at the last "!"
        val spot = at?.let { Point((it.x + r.offset).coerceIn(0.02, 0.98), it.y) }
        var seen: List<Point> = emptyList()
        fun pick(reach: Double): Point? {
            val f = ctx.refresh()
            val all = bubbles(ctx, f, r.bubbleTop).filter { b -> r.skip.none { abs(it.x - b.x) < 0.03 && abs(it.y - b.y) < 0.05 } }
            val ups = if (r.cape) stairsArrows(ctx, f) else emptyList()
            val fit = when {
                !r.cape -> all
                kind == "stairs" -> all.filter { isStairs(it, ups) }
                else -> all.filter { !isStairs(it, ups) }
            }
            seen = fit
            if (spot == null) return fit.minByOrNull { abs(it.x - 0.5) }
            return fit.filter { hypot(it.x - spot.x, it.y - spot.y) < reach }.minByOrNull { hypot(it.x - spot.x, it.y - spot.y) }
        }
        fun look(ms: Long, reach: Double): Point? {
            val until = System.currentTimeMillis() + ms
            while (true) {
                pick(reach)?.let { return it }
                if (System.currentTimeMillis() > until) return null
                ctx.wait(0.3)
            }
        }
        look(lookMs, near)?.let { return it }
        if (spot == null) return null
        // nudges, the side the last offset points to first, then growing; each one goes out and comes back
        var net = 0.0
        for (n in nudgePlan(r.offset, r.lastDir)) {
            MacroLog.i("World ${r.world}: no \"!\" for '$kind' near (${"%.2f".format(spot.x)}, ${"%.2f".format(spot.y)}): a nudge ${if (n.dir > 0) "right" else "left"} ${n.ms} ms")
            val before = seen
            walk(r, n.dir, n.ms)
            net += n.dir * n.ms
            if (!n.look) continue
            look(800, near * 2)?.let { found ->
                MacroLog.i("World ${r.world}: found after the nudge (net ${"%+.0f".format(net)} ms)")
                // the party stays where it is: how far this "!" is off its spot becomes the offset for the next steps
                return found
            }
            // how far a "!" seen before the nudge moved on screen (measures a nudge for the next corrections)
            for (b in seen) before.minByOrNull { abs(it.x - b.x) }?.let { old ->
                val per = shiftPerMs(old.x, b.x, n.dir, n.ms)
                if (per != null) { MacroLog.i("World ${r.world}: a ${n.ms} ms nudge moved a \"!\" from x ${"%.2f".format(old.x)} to ${"%.2f".format(b.x)}: ${"%.3f".format(per * 100)} of the width per 100 ms"); r.perMs = per }
            }
        }
        return null
    }

    /** One hold of a route step's search: [look] = look for the "!" once it is done (the walk back is not looked at). */
    internal data class Nudge(val dir: Double, val ms: Long, val look: Boolean)

    /**
     * The nudges of a "!" search: sizes 300, 600, 900 ms, each first on the side [offset] points to
     * (+ = right, the "!" was seen right of its spot), back, then the other side and back. With no offset
     * worth correcting, the first side is [lastDir], the way of the last walk.
     */
    internal fun nudgePlan(offset: Double, lastDir: Double = 1.0): List<Nudge> {
        val first = if (abs(offset) < MIN_OFFSET) lastDir else if (offset < 0) -1.0 else 1.0
        return NUDGE_SIZES.flatMap { s -> listOf(Nudge(first, s, true), Nudge(-first, s, false), Nudge(-first, s, true), Nudge(first, s, false)) }
    }

    /** A "!" seen at screen x [found] where the route expected [expected]: + = the party is short of the spot (walk right). */
    /** A walking cat's "!" says nothing about where the party stands: only chests, portals and stairs move the route's offset. */
    internal fun setsOffset(kind: String) = kind != "cat"

    internal fun offsetOf(found: Double, expected: Double) = found - expected

    /**
     * How far a "!" moved on screen (fraction of the width) per ms of a hold: walking right moves it left. Null when
     * it moved the wrong way, or too little or too much to be the same "!".
     */
    internal fun shiftPerMs(before: Double, after: Double, dir: Double, ms: Long): Double? {
        if (ms <= 0) return null
        val moved = (before - after) * dir
        return if (moved in 0.005..0.4) moved / ms else null
    }

    /** The extra hold (ms, + = right) that brings the party back onto the route: only once a nudge measured how far a hold moves a "!". */
    private fun walkCorrection(r: Run): Double {
        val per = r.perMs ?: return 0.0
        val ms = correctionMs(r.offset, per)
        if (ms != 0.0) MacroLog.i("World ${r.world}: the next walk ${if (ms > 0) "right" else "left"} is ${abs(ms).roundToLong()} ms ${if (ms > 0) "longer" else "shorter"} (off by ${"%+.2f".format(r.offset)})")
        r.offset = 0.0
        return ms
    }

    internal fun correctionMs(offset: Double, perMs: Double): Double =
        if (abs(offset) < MIN_OFFSET || perMs <= 0) 0.0 else (offset / perMs).coerceIn(-MAX_CORRECTION_MS, MAX_CORRECTION_MS)

    private const val MAX_CORRECTION_MS = 600.0
    /** A "!" closer than this to its spot (fraction of the width) says the party is where the route expects it. */
    private const val MIN_OFFSET = 0.02

    /** Only the way out is left (everything before was taken): look for it, without sweeping the world again. */
    private fun exitOnly(r: Run): Next {
        if (r.last) r.ctx.stop(LAST_WORLD_STOP)
        return if (r.cape) capeExit(r) else leave(r)
    }

    /** The world is looked around instead of walked by a fixed route: logged, shown and told at the run's end. */
    private fun sweptNote(r: Run, why: String) {
        FieldCheck.clear(r.ctx, "before looking around a world", deep = true)
        val name = worldName(r.title).ifEmpty { "title not read" }
        r.fell = true
        val entry = "world ${r.world} '$name' ($why)"
        if (entry !in r.swept) r.swept += entry
        Trail.fallback(r.ctx, "Phantom Crystal world ${r.world} looked around (no fixed route)", mapOf("world" to r.world, "title" to name, "why" to why))
        MacroLog.i("LOOKING AROUND: world ${r.world} '$name': $why")
        MacroLog.status("World ${r.world}: $why, looking around (you'll be told at the end)")
    }

    /** The sizes (ms) of the nudges when a route step's "!" doesn't show. */
    private val NUDGE_SIZES = listOf(300L, 600L, 900L)

    private enum class Taken { NONE, SOME, LEFT, END }

    /** Tap the "!"s on screen that sit over a chest or a cat. */
    private fun takeNearby(r: Run): Taken {
        val ctx = r.ctx
        val frame = ctx.refresh()
        val bubbles = bubbles(ctx, frame, r.bubbleTop)
        val chests = closedChests(ctx)
        // a bubble above a closed chest
        val overChest = bubbles.firstOrNull { b -> chests.any { abs(it.x - b.x) < 0.04 && it.y > b.y && it.y - b.y < 0.32 } }
        if (overChest != null) return tapBubble(r, overChest)
        // a bubble on something that walks: a cat (portals stand still)
        val others = bubbles.filter { b -> r.skip.none { abs(it.x - b.x) < 0.03 && abs(it.y - b.y) < 0.05 } }
        if (others.isNotEmpty()) {
            // one second look for all of them (one per bubble cost ~2 s each)
            Thread.sleep(500)
            val again = bubbles(ctx, ctx.refresh(), r.bubbleTop)
            for (b in others) {
                val moved = again.none { abs(it.x - b.x) < 0.006 && abs(it.y - b.y) < 0.01 } && again.any { abs(it.x - b.x) < 0.08 && abs(it.y - b.y) < 0.05 }
                if (moved) return tapBubble(r, again.minByOrNull { abs(it.x - b.x) }!!)
            }
        }
        return Taken.NONE
    }

    /** Tap a "!" and see what it was: an item, a stamp, a menu, or a way out. */
    private fun tapBubble(r: Run, b: Point): Taken {
        val ctx = r.ctx
        MacroLog.i("World ${r.world}: tapping the \"!\" at (${"%.2f".format(b.x)}, ${"%.2f".format(b.y)})")
        ctx.tapExact(b); ctx.wait(1.0)
        // the chest's banner can take ~3 s to show: read until there's text, a fade, or ~4.5 s
        // (the app's own "AM" badge is always read: it is no banner, so it doesn't end the wait)
        fun game() = ctx.readText().filter { Ocr.norm(it.text) != "am" }
        var lines = game()
        val readUntil = System.currentTimeMillis() + 3500
        while (lines.isEmpty() && System.currentTimeMillis() < readUntil) {
            ctx.refresh(); if (dark(ctx)) break
            ctx.wait(0.3); lines = game()
        }
        val all = lines.joinToString(" ") { Ocr.norm(it.text) }
        MacroLog.i("World ${r.world}: \"!\" shows: ${lines.joinToString(" | ") { it.text }.take(120)}")
        when {
            "treatise" in all || "codex" in all || "opus" in all || "sensationalist" in all -> ctx.stop("an NPC offers a free Treatise/Codex/Opus: choose it yourself")
            // arriving in a world can come with no fade the watcher sees (an autosave): the world's title
            // is checked too
            "autosaving" in all -> { MacroLog.i("World ${r.world}: autosave: a new world"); known = null; ctx.wait(1.5); return Taken.LEFT }
            "stamp" in all && ("you got" in all || "filled out" in all) -> {
                r.stamps++; MacroLog.i("paw stamp"); note(r, "cat", b); dismiss(ctx); return Taken.SOME
            }
            "obtained" in all -> {
                noteItem(r, lines); r.chests++; ctx.count("chests"); note(r, "chest", b); dismiss(ctx); return Taken.SOME
            }
            "trained" in all -> return trained(r, b)
            "what would you like to do" in all || lines.any { Ocr.norm(it.text) == "cancel" } -> {
                // the paw stamp menu (king cat / notice board): leave it, and don't tap here again
                lines.firstOrNull { Ocr.norm(it.text) == "cancel" }?.let { ctx.tapExact(it.center) }
                r.skip += b
                ctx.wait(1.5)
                return Taken.SOME
            }
        }
        val out = afterLeaving(r, b)
        when (out) {
            Taken.LEFT -> note(r, if (r.cape) "stairs" else "portal", b)
            Taken.END -> note(r, "stairs", b)
            else -> {}
        }
        return out
    }

    /**
     * The World's Cape's cat sits still, so the walking-cat check doesn't take it. Walk the Cape in
     * short steps and tap each still "!" that is neither the stairs out (a "!" with the floor's up
     * arrow under it, high at y ~0.23) nor a person (their "!" sits higher than a cat's ~0.29).
     */
    private fun capeCats(r: Run) {
        val ctx = r.ctx
        if (InputService.instance?.controls(true)?.first == true) Thread.sleep(400)
        val had = r.stamps
        var dir = -1.0
        var ends = 0
        for (step in 0 until 30) {
            val f = ctx.refresh()
            val still = notStairs(r, f)
            // two "!"s off the stairs: the cat and a person (the Sensationalist), whose "!" sits higher: never tap them
            val top = if (still.size >= 2) still.minByOrNull { it.y }!!.y else -1.0
            val cats = still.filter { b ->
                b.y > CAT_MIN_Y && b.y > top + 0.015 && r.skip.none { abs(it.x - b.x) < 0.03 && abs(it.y - b.y) < 0.05 }
            }
            for (b in cats) {
                MacroLog.i("World's Cape: a still \"!\" at (${"%.2f".format(b.x)}, ${"%.2f".format(b.y)}): the cat?")
                r.skip += b
                when (tapBubble(r, b)) {
                    Taken.LEFT, Taken.END -> return
                    else -> {}
                }
                if (r.stamps > had) { r.catY = b.y; MacroLog.i("World's Cape: the cat's \"!\" is at y ${"%.2f".format(b.y)}"); return }
            }
            if (!stride(r, dir, 500)) { if (++ends > 1) break; dir = -dir }
        }
    }

    /** The "!"s on [f] that aren't over the stairs out. */
    private fun notStairs(r: Run, f: Frame): List<Point> {
        val ups = stairsArrows(r.ctx, f)
        return bubbles(r.ctx, f, r.bubbleTop).filter { b -> !isStairs(b, ups) }
    }

    /**
     * The stairs out's "!": the floor's up arrow under it, or (where there is no such arrow) a "!"
     * this high on screen.
     */
    private fun isStairs(b: Point, ups: List<Point>) = b.y < STAIRS_MAX_Y || ups.any { overArrow(b, it) }

    private fun stairsArrows(ctx: Context, f: Frame) = findAll(f.gray, icon(ctx, "ground_arrow_up"), listOf(0.9, 1.0, 1.1), 0.75)

    private fun overArrow(b: Point, up: Point) = abs(up.x - b.x) < 0.08 && up.y > b.y && up.y - b.y < 0.45

    /**
     * Is the Sensationalist in the World's Cape? Looked for without talking to them (the user picks
     * the reward): besides the stairs out, the Cape's only "!"s are the cat's and theirs, and theirs
     * sits higher than the cat's. Walks the whole Cape in short steps. When unsure it says yes: a
     * missed reward costs more than a stop for nothing.
     */
    private fun sensationalistInCape(r: Run): Boolean {
        val ctx = r.ctx
        MacroLog.status("World's Cape: is the Sensationalist here?")
        if (InputService.instance?.controls(true)?.first == true) Thread.sleep(400)
        var dir = 1.0
        var ends = 0
        for (step in 0 until 30) {
            if (personSeen(r, notStairs(r, ctx.refresh()))) return true
            if (!stride(r, dir, 500)) { if (++ends > 1) break; dir = -dir }
        }
        MacroLog.i("World's Cape: no Sensationalist")
        return false
    }

    /**
     * The Sensationalist's "!" among [still] (the "!"s off the stairs): two of them (the cat's and
     * theirs), or one higher than a cat's.
     */
    private fun personSeen(r: Run, still: List<Point>): Boolean {
        // the cat's "!" height when known, else a little above where cats' "!"s sit (~0.29)
        val personBelow = r.catY?.let { it - 0.015 } ?: CAT_MIN_Y
        val ys = still.joinToString { "%.2f".format(it.y) }
        if (still.size >= 2) { MacroLog.i("World's Cape: two \"!\"s off the stairs (y $ys): the cat and the Sensationalist"); return true }
        val b = still.firstOrNull() ?: return false
        if (b.y < personBelow) {
            MacroLog.i("World's Cape: a \"!\" at (${"%.2f".format(b.x)}, ${"%.2f".format(b.y)}) above a cat's (${"%.2f".format(personBelow)}): the Sensationalist")
            return true
        }
        return false
    }

    /** No Sensationalist: walk to the stairs out (their "!" shows only close by) and take them. */
    private fun capeExit(r: Run): Next {
        val ctx = r.ctx
        MacroLog.status("World's Cape: no Sensationalist, taking the stairs out")
        if (InputService.instance?.controls(true)?.first == true) Thread.sleep(400)
        var dir = 1.0
        var ends = 0
        for (step in 0 until 30) {
            val f = ctx.refresh()
            val ups = stairsArrows(ctx, f)
            val stairs = bubbles(ctx, f, r.bubbleTop).filter { b -> isStairs(b, ups) }.minByOrNull { abs(it.x - 0.5) }
            if (stairs != null) {
                when (tapBubble(r, stairs)) {
                    // the Cape's stairs end the dimension: the game autosaves before Congratulations, which read as
                    // "a new world" and left the run walking the Congratulations screen as world 5 (2026-11-23)
                    Taken.END, Taken.LEFT -> return Next.END
                    else -> {}
                }
            }
            if (!stride(r, dir, 500)) { if (++ends > 2) break; dir = -dir }
        }
        ctx.stop("World's Cape: no Sensationalist here, but the stairs out weren't found: take them yourself")
    }

    /**
     * A world that moves on by itself (a bonus world's timer) fades while the party looks around: when the
     * screen is dark, watch the new world arrive instead of walking on. Null = no fade.
     */
    private fun fadeCheck(r: Run): Next? {
        r.ctx.refresh()
        if (!dark(r.ctx)) return null
        MacroLog.i("World ${r.world}: the screen faded while looking around: the world moved on by itself")
        return when (afterLeaving(r)) {
            Taken.LEFT -> Next.WORLD
            Taken.END -> Next.END
            else -> null
        }
    }

    /** Take any "!" left (not a known menu): a portal, the stairs out. */
    private fun leave(r: Run): Next {
        val ctx = r.ctx
        // the unfolded floating buttons' label can sit over a "!" near the right edge and hide it from the match
        if (InputService.instance?.controls(true)?.first == true) Thread.sleep(400)
        // a door's "!" shows only when the party stands close to it: walk the world in short steps,
        // one way to its end, then back
        var dir = 1.0
        var ends = 0
        for (step in 0 until 40) {
            fadeCheck(r)?.let { return it }
            val left = bubbles(ctx, ctx.refresh(), r.bubbleTop).filter { b -> r.skip.none { abs(it.x - b.x) < 0.03 && abs(it.y - b.y) < 0.05 } }
            for (b in left.sortedBy { abs(it.x - 0.5) }) {
                MacroLog.status("World ${r.world}: taking the way on")
                when (tapBubble(r, b)) {
                    Taken.LEFT -> return Next.WORLD
                    Taken.END -> return Next.END
                    else -> {}
                }
            }
            if (!stride(r, dir, 500)) { if (++ends > 2) break; dir = -dir }
            fadeCheck(r)?.let { return it }
        }
        ctx.stop("failed: no way out of world ${r.world} found")
    }

    /** A bonus world's straw dummy: its notice on black, then the item's banner. */
    private fun trained(r: Run, b: Point): Taken {
        val ctx = r.ctx
        note(r, "chest", b)
        dismissBanner(ctx)
        var got = ctx.readText()
        val until = System.currentTimeMillis() + 3000
        while (got.none { "obtained" in Ocr.norm(it.text) } && System.currentTimeMillis() < until) { ctx.wait(0.5); got = ctx.readText() }
        if (got.any { "obtained" in Ocr.norm(it.text) }) { noteItem(r, got); r.chests++; ctx.count("chests") }
        dismissBanner(ctx)
        return Taken.SOME
    }

    /** After a tap that wasn't an item/stamp/menu: did we leave the world (or the dimension)? */
    private fun afterLeaving(r: Run, tapped: Point? = null): Taken {
        val out = watchLeaving(r, tapped)
        // the memory moves on as soon as the party does, also when this run stops before it reads the new world
        if (out == Taken.LEFT) known = knownAfter(r.routes, r.nextArrival, r.nextTitle, System.currentTimeMillis())
        if (out == Taken.END) known = null
        return out
    }

    private fun watchLeaving(r: Run, tapped: Point?): Taken {
        val ctx = r.ctx
        MacroLog.i("World ${r.world}: not an item, stamp or menu: watching for a new world")
        r.nextTitle = ""
        r.nextArrival = ""
        val end = System.currentTimeMillis() + 25_000
        var faded = false
        while (System.currentTimeMillis() < end) {
            ctx.refresh()
            val lines = ctx.readText()
            val all = lines.joinToString(" ") { Ocr.norm(it.text) }
            if ("congratulations" in all || "obtained dungeon items" in all) return Taken.END
            if ("autosaving" in all) { MacroLog.i("autosave: a new world"); ctx.wait(1.5); return Taken.LEFT }
            if ("trained" in all && tapped != null) return trained(r, tapped)
            if (lines.any { Ocr.norm(it.text) == "another dungeon" }) return Taken.END
            // a late item or stamp banner (it hides the field's buttons, so no new world would ever be seen)
            val banner = bannerIn(all)
            if (banner != null) {
                if (banner == Banner.ITEM) { noteItem(r, lines); r.chests++; ctx.count("chests") } else r.stamps++
                dismiss(ctx)
                if (!faded) {
                    MacroLog.i("World ${r.world}: a late banner: ${lines.joinToString(" | ") { it.text }.take(80)}")
                    return Taken.SOME
                }
                // a banner right after the screen went dark (a bonus world's "You got 20 stamps"): the arrival in a new world
                MacroLog.i("a new world (its banner: ${lines.joinToString(" | ") { it.text }.take(80)})")
                r.nextArrival = all
                ctx.wait(1.0)
                return Taken.LEFT
            }
            if (dark(ctx)) { faded = true; r.fadeSeen = true }
            else if (faded) {
                // the new world's title banner shows (and hides the field's buttons) right after the fade
                val title = lines.filter { it.center.y < 0.3 && it.center.x in 0.1..0.9 && Ocr.norm(it.text) != "am" }.joinToString(" ") { it.text.trim() }
                if (Ocr.norm(title).length > Ocr.norm(r.nextTitle).length) r.nextTitle = title
            }
            if (faded && !dark(ctx) && ctx.find("field_menu_button") != null) {
                MacroLog.i("a new world")
                ctx.wait(1.0)
                return Taken.LEFT
            }
            if (!faded && ctx.find("field_menu_button") != null && System.currentTimeMillis() > end - 20_000) return Taken.NONE
            ctx.wait(0.7)
        }
        return Taken.NONE
    }

    /** Congratulations → autosave → the Another Dungeon map: tap through and close it. */
    private fun finish(r: Run): String {
        val ctx = r.ctx
        known = null
        repeat(20) {
            val lines = ctx.readText()
            if (lines.any { Ocr.norm(it.text) == "another dungeon" } && lines.any { Ocr.norm(it.text) == "hollow" }) {
                ctx.tapExact(AD_CLOSE); ctx.wait(2.0)
                return "Phantom Crystal Dimension done"
            }
            ctx.refresh()
            if (ctx.find("field_menu_button") != null && lines.none { Ocr.norm(it.text).contains("congratulations") }) return "Phantom Crystal Dimension done"
            ctx.tap(Point(0.5, 0.25)); ctx.wait(2.0)
        }
        return "Phantom Crystal Dimension: finished, but stuck on the screens after it"
    }

    // --- helpers ------------------------------------------------------------------------
    private fun noteItem(r: Run, lines: List<Ocr.Line>) {
        // OCR can split the count off the name ("Obtained <item>" | "x3."): join them back
        val texts = mutableListOf<String>()
        for (l in lines) {
            // ...or the word "Obtained" off its item ("Obtained" | "High Class Scroll x2.", 2026-11-23)
            if (texts.isNotEmpty() && Ocr.norm(texts.last()) == "obtained") texts[texts.size - 1] = texts.last() + " " + l.text
            else if (texts.isNotEmpty() && Regex("""^\s*[x×X]\s*[0-9OoIl]""").containsMatchIn(l.text) &&
                !Regex("""[x×X]\s*[0-9OoIl,]+\.?\s*$""").containsMatchIn(texts.last())) texts[texts.size - 1] = texts.last() + " " + l.text
            else texts += l.text
        }
        r.loot += Ocr.norm(texts.joinToString(" "))
        for (t in texts) {
            Regex("""^\s*([0-9,OoIl]+)\s*Git obtained""").find(t)?.let { m ->
                m.groupValues[1].replace(Regex("[Oo]"), "0").replace(Regex("[Il]"), "1").replace(",", "").toIntOrNull()?.let { r.items["Git"] = (r.items["Git"] ?: 0) + it }
            }
            Regex("""^\s*Obtained\s*([A-Za-z'.\- ]+?)\s*[x×X]\s*([0-9OoIl,]+)""").find(t)?.let { m ->
                val n = m.groupValues[2].replace(Regex("[Oo]"), "0").replace(Regex("[Il]"), "1").replace(",", "").toIntOrNull() ?: return@let
                val name = m.groupValues[1].trim()
                r.items[name] = (r.items[name] ?: 0) + n
                if (name.contains("Broken Club") || name.contains("Medium Class")) r.cape = true
            }
        }
    }

    /** An item or stamp banner at the top of the screen. */
    private fun bannerOpen(ctx: Context): Boolean {
        val top = ctx.readText(Region(0.15, 0.0, 0.7, 0.25)).joinToString(" ") { Ocr.norm(it.text) }
        return "obtained" in top || "stamp" in top
    }

    // the item and stamp popups are a banner at the top: a tap on the banner closes it (a tap low on
    // the screen can leave it open)
    private fun dismiss(ctx: Context) { MacroLog.i("closing the banner"); ctx.tap(Point(0.5, 0.11)); ctx.wait(1.2) }

    /** Close a banner by tapping the banner itself (a tap on the field would walk the party). */
    private fun dismissBanner(ctx: Context) { ctx.tap(Point(0.5, 0.11)); ctx.wait(2.0) }

    private fun walk(ctx: Context, dir: Double, ms: Long) {
        Stick.walk(ctx, dir, ms)
        ctx.wait(0.5)
    }

    /** A hold of [ms] from rest, counted for the draft route. */
    private fun walk(r: Run, dir: Double, ms: Long) {
        walk(r.ctx, dir, ms)
        r.pos += dir * r.walkTable.distance(ms.toDouble())
    }

    /** Walk back to where the route's steps started: the net of its L/R holds, the other way. False when the route has a `wall` step (no such net). */
    private fun walkBack(r: Run, steps: List<String>): Boolean {
        if (steps.any { it.substringBefore(' ').lowercase() == "wall" }) return false
        var net = 0.0
        for (s in steps) {
            val p = s.split(Regex("\\s+"))
            val ms = p.getOrNull(1)?.toDoubleOrNull() ?: 500.0
            when (p[0].lowercase()) { "r" -> net += ms; "l" -> net -= ms }
        }
        if (net == 0.0) return true
        MacroLog.status("Phantom Crystal Dimension: world ${r.world}: walking back to the arrival spot")
        walk(r, if (net > 0) -1.0 else 1.0, kotlin.math.abs(net).toLong())
        return true
    }

    /** A short look-around step: false when the party didn't move (a wall); only a move counts for the draft route. */
    private fun stride(r: Run, dir: Double, ms: Long): Boolean {
        var before = view(r.ctx)
        walk(r.ctx, dir, ms)
        var moved = moved(r.ctx, before)
        // an item or stamp banner left open holds the party still: close it and step again (2026-11-25: most likely
        // a stamp banner made three steps "walls" in a row, and the run stopped with "no way out")
        if (!moved && bannerOpen(r.ctx)) {
            MacroLog.i("World ${r.world}: a banner held the party: closing it")
            dismiss(r.ctx)
            before = view(r.ctx)
            walk(r.ctx, dir, ms)
            moved = moved(r.ctx, before)
        }
        if (moved) r.pos += dir * r.walkTable.distance(ms.toDouble())
        return moved
    }

    /**
     * The route step `wall L|R`: hold [dir] in short steps until the party stops against the world's edge (the view no
     * longer moves). That edge is a physical anchor: the route's offset is reset, so holds after it start from a known place.
     */
    private fun wallHold(r: Run, dir: Double) {
        MacroLog.status("World ${r.world}: walking ${if (dir < 0) "left" else "right"} to the wall")
        var holds = 0
        while (holds < WALL_MAX_HOLDS) {
            holds++
            if (!stride(r, dir, WALL_HOLD_MS)) {
                MacroLog.i("World ${r.world}: wall ${if (dir < 0) "left" else "right"} reached after $holds hold(s) of $WALL_HOLD_MS ms: the party stands at the wall (offset reset)")
                r.offset = 0.0
                return
            }
        }
        MacroLog.i("World ${r.world}: wall ${if (dir < 0) "left" else "right"}: the party still moved after $WALL_MAX_HOLDS holds; went on from here (offset reset)")
        r.offset = 0.0
    }

    private const val WALL_HOLD_MS = 700L
    private const val WALL_MAX_HOLDS = 10

    /**
     * What a world gave against what it holds: [reward] from the `rewards:` data, else the chests its [route] stores
     * (and, in a bonus world, its cats: each gives an item). The missing items are named when [loot] makes it certain.
     */
    internal fun worldItemsNote(name: String, taken: Int, route: WorldRoute?, stamped: Boolean = true,
                                reward: WorldReward? = null, loot: List<String> = emptyList()): String {
        val expected = reward?.count
            ?: route?.steps?.count { val w = it.substringBefore(' ').lowercase(); w == "chest" || (route.bonus && w == "cat") }
        val items = when {
            expected == null -> "$name $taken (world not identified: count unknown)"
            taken >= expected -> "$name $taken/$expected"
            else -> {
                val names = reward?.let { missingNames(it.items, loot, taken) }
                "$name $taken/$expected MISSING ${expected - taken}" + (names?.let { " (${it.joinToString()})" } ?: "")
            }
        }
        // a numbered world whose route has a cat gives one stamp; a bonus world's cats are counted as items above
        val cat = route != null && !route.bonus && route.steps.any { it.substringBefore(' ').lowercase() == "cat" }
        return if (cat && !stamped) "$items NO CAT STAMP" else items
    }

    private fun noteWorldItems(r: Run) {
        r.noted = true
        // a dry run takes nothing
        if (r.dry) return
        val reward = rewardFor(r.rewards, r.current, r.title, r.last, r.cape)
        val name = if (r.bonus) (r.current?.title ?: "bonus world") else "world ${r.world}"
        val note = worldItemsNote(name, r.chests - r.chestsAtStart + r.takenEarlier, r.current,
            r.stamps > r.stampsAtStart || r.catEarlier, reward, r.loot)
        r.worldItems += note
        MacroLog.i("Items taken: $note")
    }

    /** A draft route step: the walk since the last one (as one hold from rest), then [kind] at the "!" [b]. */
    private fun note(r: Run, kind: String, b: Point) {
        val d = r.pos - r.mark
        if (abs(d) > r.walkTable.minWalk) r.draft += "${if (d > 0) "R" else "L"} ${(r.walkTable.holdMs(abs(d)) / 50).roundToLong() * 50}"
        r.draft += "$kind ${"%.2f".format(java.util.Locale.US, b.x)} ${"%.2f".format(java.util.Locale.US, b.y)}"
        r.mark = r.pos
    }

    /** A swept world's draft route, ready for the macro's `worlds:` data (walls make it approximate: check it on the phone). */
    private fun logDraft(r: Run) {
        if ((r.routed && !r.fell) || r.draft.isEmpty()) return
        r.drafted++
        // a routed world that fell back: the draft is what was walked from the arrival, ending at the exit spot found
        val text = "{title: \"${worldName(r.title)}\", route: [${r.draft.joinToString(", ")}]}"
        MacroLog.i("route draft for world ${r.world}${if (r.routed) " (the fixed route fell back; walked from arrival, ends at the exit spot found)" else ""}: $text")
        Trail.event(r.ctx, "route_draft", "world" to r.world, "fixed_route_fell_back" to r.routed, "draft" to text)
    }

    private fun dark(ctx: Context): Boolean {
        val g = ctx.frame?.gray ?: return false
        val m = Core.mean(g).`val`[0]
        return m < 18 || m > 240 // the fade between worlds: black or white
    }

    private fun view(ctx: Context): Mat {
        val g = ctx.refresh().gray
        val small = Mat()
        Imgproc.resize(g.submat(0, (g.rows() * 0.8).toInt(), 0, (g.cols() * 0.85).toInt()), small, Size(120.0, 54.0), 0.0, 0.0, Imgproc.INTER_AREA)
        return small
    }

    private fun moved(ctx: Context, before: Mat): Boolean {
        val after = view(ctx)
        val d = Mat(); Core.absdiff(before, after, d)
        val m = Core.mean(d).`val`[0]
        listOf(before, after, d).forEach { it.release() }
        return m > 3.0
    }

    private val cache = HashMap<String, Mat>()

    private fun icon(ctx: Context, name: String): Mat = cache.getOrPut(name) {
        runCatching { ctx.assets.open("$ICONS$name.png").use { it.readBytes() } }.getOrNull()
            ?.let { Imgcodecs.imdecode(MatOfByte(*it), Imgcodecs.IMREAD_GRAYSCALE) } ?: Mat()
    }

    /** Every place [t] shows on [g], over several sizes (the worlds are drawn at different zooms). */
    private fun findAll(full: Mat, t: Mat, scales: List<Double>, min: Double): List<Point> {
        if (t.empty()) return emptyList()
        // at half size: full size takes seconds per look
        val g = Mat(); Imgproc.resize(full, g, Size(0.0, 0.0), HALF, HALF, Imgproc.INTER_AREA)
        val hits = ArrayList<Pair<Double, Point>>()
        for (k in scales) {
            val s = Mat(); Imgproc.resize(t, s, Size(0.0, 0.0), k * HALF, k * HALF, Imgproc.INTER_AREA)
            if (s.rows() >= g.rows() || s.cols() >= g.cols()) { s.release(); continue }
            val res = Mat(); Imgproc.matchTemplate(g, s, res, Imgproc.TM_CCOEFF_NORMED)
            repeat(10) {
                val mm = Core.minMaxLoc(res)
                if (mm.maxVal < min) return@repeat
                hits += mm.maxVal to Point((mm.maxLoc.x + s.cols() / 2.0) / g.cols(), (mm.maxLoc.y + s.rows() / 2.0) / g.rows())
                Imgproc.rectangle(res, org.opencv.core.Point(mm.maxLoc.x - s.cols() / 2.0, mm.maxLoc.y - s.rows() / 2.0),
                    org.opencv.core.Point(mm.maxLoc.x + s.cols() / 2.0, mm.maxLoc.y + s.rows() / 2.0), Scalar(-1.0), -1)
            }
            s.release(); res.release()
        }
        g.release()
        val out = ArrayList<Point>()
        for ((_, p) in hits.sortedByDescending { it.first }) if (out.none { abs(it.x - p.x) < 0.02 && abs(it.y - p.y) < 0.03 }) out += p
        return out
    }

    private const val HALF = 0.5

    /** A cat's "!" sits at y ~0.29, a person's higher (smaller y): a still "!" lower on screen than this is taken for a cat. */
    private const val CAT_MIN_Y = 0.275

    /**
     * Above this a "!" is the stairs out (stairs ~0.234, the Sensationalist ~0.26, the cat ~0.30).
     */
    private const val STAIRS_MAX_Y = 0.248

    /** The "!" bubbles on screen (not under the app's own buttons on the right, not in the top row of item icons). */
    private fun bubbles(ctx: Context, f: Frame, top: Double): List<Point> =
        findAll(f.gray, icon(ctx, "field_interact_bubble"), listOf(0.8, 0.9, 1.0, 1.2, 1.35), 0.7).filter { it.x < 0.92 && it.y >= top }

    /**
     * How high a "!" may sit. A numbered world on its route keeps clear of the top edge; a bonus world or a
     * world being looked around has "!"s right up there.
     */
    private val Run.bubbleTop: Double get() = if (current == null || current?.bonus == true || fell) 0.04 else 0.15

    /**
     * Closed treasure chests in view: the dark red, the brightly lit red and gold, and the blue-grey
     * metal kind (one template doesn't match another kind).
     */
    internal fun closedChests(ctx: Context): List<Point> {
        val g = ctx.frame?.gray ?: ctx.refresh().gray
        val all = findAll(g, icon(ctx, "closed_chest"), listOf(0.7, 0.8, 0.9, 1.0), 0.68) +
            findAll(g, icon(ctx, "closed_chest_gold"), listOf(0.8, 0.9, 1.0, 1.1), 0.75) +
            findAll(g, icon(ctx, "closed_chest_blue"), listOf(0.7, 0.8, 0.9, 1.0), 0.75) +
            findAll(g, icon(ctx, "closed_chest_wood"), listOf(0.9, 1.0, 1.1), 0.86)
        return all.filter { it.y > 0.3 }
    }

    private fun waitForWorld(ctx: Context, seconds: Int): Boolean {
        val end = System.currentTimeMillis() + seconds * 1000
        while (System.currentTimeMillis() < end) {
            ctx.refresh()
            if (ctx.find("field_menu_button") != null && !dark(ctx)) return true
            ctx.wait(1.0)
        }
        return false
    }
}
