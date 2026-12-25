package anothermacro.logic

import macroforge.logic.Entry
import macroforge.logic.Parts

import macroforge.*

import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import kotlin.math.abs

/**
 * The whole daily Cat Scratchbook, unattended:
 *  1. open Diary → Cat Scratchbook and read today's clues with on-device OCR,
 *     matching them against the clue table (riddles.yaml);
 *  2. travel to the clue's place on the World Map: the fixed way from point zero where
 *     cat_spots.yaml has it (CatRoute), else era → find the place's label by OCR,
 *     panning and switching continents as needed → Yes;
 *  3. walk the spot's fixed path to the cat's start (CatRoute), else steer toward the
 *     feather on the area map (party marker vs feather icon); when the feather isn't seen,
 *     the quest "!" markers stand in for it;
 *     a spot with no fixed route is measured first (CatSurvey), so a later import routes it;
 *  4. hunt: walk in short steps and tap the cat's feather bubble (wider on each retry);
 *  5. back to the book (a found cat can leave a new clue) until all are found.
 */
object CatDaily {
    data class Clue(val key: String, val text: String, val location: String, val era: String)

    private val DIARY = Point(0.329, 0.922)
    private val CLOSE = Point(0.88, 0.03)
    // "found" messages that replace a clue once its cat is back home
    private val FOUND = listOf("So, you have returned", "Nya! I did think you would be returning", "You took so long", "I've been beside myself")

    /** The cat being looked for now ("cat 2 · Baruoki (Present)"), in front of each live log line. */
    private var cat = ""

    /** Spots measured this run for a fixed route (CatSurvey): the outcome names them. */
    private val surveyed = ArrayList<String>()

    /** Cats walked to by the area map instead of a fixed route (with why): the outcome names them. */
    private val looked = ArrayList<String>()

    /** Log a step and show it on the live log. */
    internal fun step(text: String) = MacroLog.status("cat-scratchbook: " + (if (cat.isEmpty()) "" else "$cat: ") + text)

    /** Show a step's progress on the live log only (no log line each time). */
    private fun progress(text: String) = MacroLog.show("cat-scratchbook: " + (if (cat.isEmpty()) "" else "$cat: ") + text)

    fun run(ctx: Context): String {
        cat = ""
        surveyed.clear()
        looked.clear()
        val riddles = loadRiddles(ctx)
        val failed = HashSet<String>()
        // why each missed cat was missed, in the order missed: the stop reason lists them, so a
        // run nobody watched still says which cats need work (Statistics page, macro_status)
        val missed = LinkedHashMap<String, String>()
        val done = ArrayList<String>()
        val skipped = HashSet<String>()
        // part run (from, to: macroforge.logic.Parts): only today's cats from the `from`-th to the `to`-th of the first read list
        var allowed: Set<String>? = null
        repeat(8) { round ->
            cat = ""
            step(if (round == 0) "reading today's clues" else "reading the clues again (${done.size} found so far)")
            ensureField(ctx)
            val (read, unknown) = readClues(ctx, riddles)
            if (round == 0) {
                val p = Parts.parse(ctx.params.filterKeys { it == "from" || it == "to" }, read.map { listOf(it.location, "${it.location} (${it.era})") })
                p.error?.let { ctx.stop("failed: $it") }
                p.range?.takeIf { it.partial }?.let { rg ->
                    allowed = read.filterIndexed { i, _ -> i in rg.from..rg.to }.map { it.key }.toSet()
                    MacroLog.i("part run: cats ${rg.from + 1}-${rg.to + 1} of ${read.size} (${read.slice(rg.from..rg.to).joinToString { it.location }})")
                }
            }
            val pending = allowed?.let { a -> read.filter { it.key in a } } ?: read
            MacroLog.i("clues: " + (pending.joinToString { "${it.location} (${it.era})" }.ifEmpty { "none left" }) +
                if (unknown.isNotEmpty()) "; unreadable: ${unknown.joinToString(" | ")}" else "")
            for (c in pending) if (!supported(c) && skipped.add(c.key)) {
                MacroLog.i("skipping the cat in ${c.location} (${c.era.ifEmpty { "no era" }}): " +
                    if (c.era !in Teleport.ERA) "its era isn't on the world map's era buttons" else "it can't be reached from the world map (not supported yet)")
                ctx.count("cats_skipped")
            }
            val next = pending.firstOrNull { it.key !in failed && supported(it) }
            if (next == null) {
                val left = pending.filter { it.key !in done }
                fun why(c: Clue) = when {
                    c.key in failed -> "missed"
                    !supported(c) -> "skipped: not reachable from the world map yet"
                    else -> "open"
                }
                val open = left.filter { it.key !in missed }
                return (if (left.isEmpty() && unknown.isEmpty()) "all cats found today (${done.size} this run)"
                else "found ${done.size}" + missedText(missed) +
                    (if (open.isNotEmpty()) "; still open: ${open.joinToString { "${it.location} (${why(it)})" }}" else "") +
                    (if (unknown.isNotEmpty()) "; unread clues: ${unknown.size}" else "")) + surveyText(surveyed) + lookedText(looked)
            }
            cat = "cat ${done.size + failed.size + 1} · ${next.location} (${next.era})"
            step("going there (clue: \"${next.text.take(60)}\")")
            val miss = go(ctx, next)
            if (miss == null) {
                done += next.key; ctx.count("cats_found")
                step("found! (${done.size} found this run)")
            } else {
                failed += next.key; ctx.count("cats_missed")
                missed[next.key] = "${next.location} (${next.era}): $miss"
                step("missed: $miss")
                MacroLog.i("MISSED cat: ${missed[next.key]}")
                // the next cat starts from the field, whatever the missed trip left open
                backToField(ctx)
            }
        }
        cat = ""
        return "stopped after 8 rounds; found ${done.size}" + missedText(missed) + surveyText(surveyed) + lookedText(looked)
    }

    /**
     * Trip check: travel to every cat spot in cat_spots.yaml (place, panel entry, door, walk-in)
     * without hunting, and list which arrived and which failed. Starts and ends on the field.
     */
    fun tripCheck(ctx: Context): String {
        cat = ""
        looked.clear()
        val skills by lazy { Battle.Setup.from(ctx.innerOptions("battle"), "skill_") }
        val fight = { Battle.fight(ctx) { skills }.also { if (it == Battle.Outcome.LOST) ctx.stop(Battle.DEFEATED) } == Battle.Outcome.WON }
        // option `spots`: only the spots whose name contains one of these comma-separated words (empty = all)
        val only = ctx.params["spots"].orEmpty().split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val spots = CatRoute.spots(ctx).filter { (name, _) -> only.isEmpty() || only.any { name.contains(it, ignoreCase = true) } }
        val arrived = ArrayList<String>()
        val failed = LinkedHashMap<String, String>()
        for ((name, spot) in spots) {
            cat = "trip ${arrived.size + failed.size + 1}/${spots.size} · $name"
            ensureField(ctx)
            step("travelling")
            // a stop request must end the whole check; any other error only fails this trip
            val why = try { arrive(ctx, Clue(name, "", name, spot.era), spot, fight, flickEnter = true) }
                catch (e: StopScenario) { throw e }
                catch (e: Exception) { "error: ${e.message}" }
            if (why == null) {
                // the map the trip ended on, to check against the cat's map
                val title = mapTitle(ctx)
                arrived += if (title.isEmpty() || Teleport.sameMap(title, name)) name else "$name (on '$title')"
                MacroLog.i("TRIP ok: $name (on '${title.ifEmpty { "?" }}')")
            }
            else { failed[name] = why; MacroLog.i("TRIP FAILED: $name: $why") }
            backToField(ctx)
        }
        cat = ""
        val elsewhere = arrived.filter { it.contains(" (on '") }
        return "trip check: arrived ${arrived.size} of ${spots.size}" +
            (if (elsewhere.isEmpty()) "" else "; ended on another map: " + elsewhere.joinToString(", ")) +
            (if (failed.isEmpty()) "" else "; failed ${failed.size}: " + failed.entries.joinToString(", ") { "${it.key} (${it.value})" }) +
            lookedText(looked)
    }

    /** "; measured for a fixed route: Konium" or "" (the log has each spot's MEASURED line to import). */
    internal fun surveyText(spots: List<String>) =
        if (spots.isEmpty()) "" else "; measured for a fixed route: " + spots.joinToString()

    /** "; LOOKED AROUND (no fixed path) for: Konium (no fixed route)" or "" (every cat came by its fixed route). */
    internal fun lookedText(spots: List<String>) =
        if (spots.isEmpty()) "" else "; LOOKED AROUND (no fixed path) for: " + spots.joinToString()

    /** "; missed: Zarbo (Present): couldn't travel there, ..." or "" when none was missed. */
    internal fun missedText(missed: Map<String, String>) =
        if (missed.isEmpty()) "" else "; missed ${missed.size}: " + missed.values.joinToString(", ")

    /**
     * Travel to the clue's cat and find it: the fixed way (cat_spots.yaml, CatRoute) where the spot
     * is measured, the searching way where it isn't or where the screen doesn't match the data.
     */
    /** null when found, else why it was missed. */
    private fun go(ctx: Context, clue: Clue): String? {
        val spot = CatRoute.spot(ctx, clue.location)
        // a battle on the fixed route (also asked when there may be none): the battle macro's step
        // with the skills this macro has for it (battle.skill_*), not plain auto attacks
        val skills by lazy { Battle.Setup.from(ctx.innerOptions("battle"), "skill_") }
        val fight = { Battle.fight(ctx) { skills }.also { if (it == Battle.Outcome.LOST) ctx.stop(Battle.DEFEATED) } == Battle.Outcome.WON }
        arrive(ctx, clue, spot, fight)?.let { return it }
        if (spot != null && spot.fixedWalk) {
            ctx.count("fixed_routes")
            step("following the fixed route to the cat")
            // the cat's bubble can show at the arrival: look before moving
            if (hunt(ctx, walks = 1, walk = {}, what = "checking for the cat's bubble at the arrival")) return null
            val range = CatRoute.walk(ctx, spot, fight)
            if (range != null) {
                val pacer = CatRoute.sweeper(ctx, spot, range, fight)
                if (hunt(ctx, walks = 16, walk = pacer, what = "looking for the cat at its spot, then a few steps each side")) {
                    // the cat wasn't at its start: keep where the party stood (the walk knows it) for the next import
                    if (spot.walkTo == null) CatSurvey.recordFoundAtKnown(ctx, clue.location, Point(pacer.x, range.third))
                    else CatSurvey.recordFoundAt(ctx, clue.location)
                    Trail.fixed(ctx, "cat at ${clue.location}: found a few steps from its stored spot")
                    return null
                }
            }
            MacroLog.i("${clue.location}: no cat on the fixed route${if (range == null) " (left the path)" else " after pacing each side of its spot"}: one look at the area map, then steering by it")
            ctx.count("fixed_route_fallbacks")
            looked += "${clue.location} (${if (range == null) "left the fixed route" else "cat not near its stored spot"}; map)"
            Trail.fallback(ctx, "cat at ${clue.location}: looked around (fixed route did not find it)", mapOf("spot" to clue.location, "leftRoute" to (range == null)))
        } else if (spot != null && spot.approachRoute) {
            // no area map to walk by: the approach ended by the cat, which wanders only a short way either side
            ctx.count("fixed_routes")
            step("sweeping the short range where the cat wanders")
            if (hunt(ctx, walks = 1, walk = {}, what = "checking for the cat's bubble at the arrival")) return null
            if (hunt(ctx, walks = 16, walk = CatRoute.msSweeper(ctx, spot, fight), what = "sweeping the cat's range for its bubble")) {
                CatSurvey.recordFoundAt(ctx, clue.location)
                return null
            }
            MacroLog.i("${clue.location}: no cat after sweeping its range (${spot.sweepMs}): looking around")
            ctx.count("fixed_route_fallbacks")
            looked += "${clue.location} (no cat along the fixed route)"
            Trail.fallback(ctx, "cat at ${clue.location}: looked around (no cat along the short range)", mapOf("spot" to clue.location))
        } else {
            MacroLog.i("${clue.location}: no fixed route yet (`another-macro cat-routes --todo`)")
            looked += "${clue.location} (no fixed route)"
            Trail.fallback(ctx, "cat at ${clue.location}: looked around (no fixed route yet)", mapOf("spot" to clue.location))
            // measure it now, before the hunt moves the party: the next import makes it a fixed route
            if (spot?.fixedWalk != true && CatSurvey.measure(ctx, clue.location, fight) != null) surveyed += clue.location
            // after the catch, the party stands at the cat's true spot: save it for the import
            return search(ctx).also { if (it == null) CatSurvey.recordFoundAt(ctx, clue.location) }
        }
        return search(ctx)
    }

    /**
     * Travel to the clue's map and walk in to where its cat's map starts (the trip, the door or
     * stairs, the approach, the walk across); null when there, else why not. No hunting.
     */
    private fun arrive(ctx: Context, clue: Clue, spot: CatRoute.Spot?, fight: () -> Boolean, flickEnter: Boolean = false): String? {
        // "X (Enter from Y)": travel to Y, then walk across into X
        val via = ENTER_FROM.find(clue.location)
        // a spot with its own fixed way in (enter / approach) never walks across by looking around
        val walkTo = spot?.walkTo
            ?: if (spot != null && (spot.enter.isNotEmpty() || spot.approach.isNotEmpty())) null else via?.groupValues?.get(1)?.trim()
        val tripClue = when {
            via != null -> clue.copy(location = via.groupValues[2].trim())
            // the spot's travel point when the cat's map isn't one (walk_to, or a door: enter)
            spot != null && (spot.walkTo != null || spot.enter.isNotEmpty() || spot.approach.isNotEmpty()) -> clue.copy(location = spot.place)
            else -> clue
        }
        // the spot's own trip where cat_spots.yaml has it, else the clue's place (basic macro teleport)
        val arrived = Teleport.via(ctx, if (spot != null && spot.fixedTravel) CatRoute.trip(spot) else trip(tripClue))
        if (!arrived) return "couldn't travel there"
        Teleport.lastSearch?.let { looked += "${clue.location} (world map: $it)" }
        Teleport.takeSearches()
        if (spot != null && spot.enter.isNotEmpty() && (flickEnter || !spot.fixedWalk)) {
            // a door or stairs right at the arrival (the fixed route flicks these itself)
            for (up in spot.enter) {
                MacroLog.i("${clue.location}: flick ${if (up) "U" else "D"} from the arrival")
                AreaNav.flick(ctx, up)
                ctx.wait(2.5)
                waitForField(ctx, 15)
            }
        }
        if (spot != null && spot.approach.isNotEmpty()) {
            // the fixed way across maps that have no area map (their own moves, not the cat's path)
            step("walking the approach to ${clue.location}")
            if (!CatRoute.approach(ctx, spot, fight)) MacroLog.i("${clue.location}: the field isn't showing after the approach")
            val title = mapTitle(ctx)
            MacroLog.i("${clue.location}: after the approach on '${title.ifEmpty { "?" }}'")
            if (title.isNotEmpty() && !Teleport.sameMap(title, clue.location)) {
                looked += "${clue.location} (approach ended on '$title')"
            }
        }
        if (walkTo != null && !walkAcross(ctx, walkTo)) return "couldn't walk across to $walkTo"
        return null
    }

    private fun supported(c: Clue) = c.era in Teleport.ERA && !c.location.contains("quick destination")

    /** "<map> (Enter from <place>)": the cat is on a map the party walks to from a travel point. */
    private val ENTER_FROM = Regex("""^(.*?)\s*\(Enter from ([^)]*)\)""")

    // --- 1. clues ----------------------------------------------------------------
    @Suppress("UNCHECKED_CAST")
    fun loadRiddles(ctx: Context): List<Clue> = try {
        val text = ctx.assets.open("templates/cat_scratchbook/riddles.yaml").bufferedReader().use { it.readText() }
        val data = Load(LoadSettings.builder().build()).loadFromString(text) as Map<String, Map<String, Any?>>
        data.map { (k, v) -> Clue(k, v["text"].toString(), v["location"].toString(), v["era"]?.toString() ?: "") }
    } catch (e: Exception) {
        MacroLog.e("riddles.yaml unreadable", e); emptyList()
    }

    /** Open the book, OCR the three rows: (clues still to find, rows that matched nothing). */
    fun readClues(ctx: Context, riddles: List<Clue>): Pair<List<Clue>, List<String>> {
        ctx.tap(DIARY); ctx.wait(2.5)
        ctx.refresh()
        if (ctx.find("scratchbook_header") == null) { ctx.wait(1.5); ctx.refresh() }
        val lines = ctx.readText().filter { it.center.x in 0.33..0.72 && it.center.y in 0.15..0.62 }
        ctx.tap(CLOSE); ctx.wait(1.5)
        val rows = listOf(0.15..0.30, 0.30..0.45, 0.45..0.62).map { band ->
            lines.filter { it.center.y in band }.sortedBy { it.box.y }.joinToString(" ") { it.text }
        }.filter { it.isNotBlank() }
        val pending = ArrayList<Clue>()
        val unknown = ArrayList<String>()
        for (raw in rows) {
            // a found cat's row can carry the time left until the next clue ("4 hours left So, you have returned!")
            val row = raw.replace(Regex("""^\s*\d+\s*(hours?|minutes?|mins?)\s*left\s*""", RegexOption.IGNORE_CASE), "")
            if (FOUND.any { Ocr.similarity(row.take(it.length + 8), it) > 0.6 || Ocr.norm(row).startsWith(Ocr.norm(it)) }) continue
            val best = riddles.maxByOrNull { Ocr.similarity(row, it.text) }
            if (best != null && Ocr.similarity(row, best.text) >= 0.6) pending += best else unknown += row
        }
        return pending to unknown
    }

    // --- 2. world map travel: the basic macro teleport (Teleport.kt) ----------
    /** "<place> (<sub-location>)" / "<place> – <sub-location>": the trip to the clue's place. */
    internal fun trip(clue: Clue): Teleport.Trip {
        val place = clue.location.substringBefore(" (").substringBefore(" –").substringBefore(" -").trim()
        val sub = Regex("""\(([^)]*)\)|[–-] (.+)$""").find(clue.location)?.groupValues?.drop(1)?.firstOrNull { it.isNotBlank() }?.trim() ?: ""
        return Teleport.Trip(clue.era, place, destination = sub)
    }

    fun travel(ctx: Context, clue: Clue): Boolean = Teleport.via(ctx, trip(clue))

    internal fun closeMap(ctx: Context) = Teleport.closeMap(ctx)

    // --- 3. steer on the area map -------------------------------------------------
    private const val FEATHER_ICON = "templates/cat_scratchbook/map_feather_icon.png"

    /**
     * Walk to the cat's spot and hunt for its bubble there; null once found, else why not.
     * The spot is the feather on the area map; when a quest "!" marker hides the feather,
     * the markers are tried one by one. A walk that doesn't reach the spot still hunts from
     * where it stopped, and each later pass hunts wider.
     */
    /** Which side of the travel point leads to an "Enter from" map (-1 left, 1 right), measured on the phone. */
    private val ACROSS_SIDE = mapOf(
        Ocr.norm("Karek Swampland") to 1.0,   // its exit is at the east end
    )

    private fun mapTitle(ctx: Context): String = Teleport.mapTitle(ctx)

    private fun names(title: String, map: String) =
        title.isNotEmpty() && (Ocr.similarity(title, map) >= 0.8 || Ocr.norm(title).contains(Ocr.norm(map)))

    /**
     * From the travel point, walk off the map's side into [target] (a clue's "Enter from" map).
     * The side measured for [target] first (ACROSS_SIDE), else left, checking the area map's title
     * after each long hold; a different map than [target] means the wrong exit, so walk back
     * and try the right side.
     */
    internal fun walkAcross(ctx: Context, target: String): Boolean {
        step("walking across to $target")
        val origin = mapTitle(ctx)
        MacroLog.i("walking across from '${origin.ifEmpty { "?" }}' to $target")
        if (names(origin, target)) return true
        // no fixed way in for this map yet: said in the run outcome (LOOKED AROUND)
        looked += "$target (walked across: no fixed way in yet)"
        Trail.fallback(ctx, "cat map $target: walked across (no fixed way in yet)", mapOf("spot" to target))
        val first = ACROSS_SIDE[Ocr.norm(target)] ?: -1.0
        for (dir in listOf(first, -first)) {
            for (i in 1..6) {
                AreaNav.hold(ctx, dir, 0.3)           // about 11 s: the next exit or the map's end
                ctx.wait(2.5)                         // a map change fades out and in
                fightIfBattle(ctx)
                val title = mapTitle(ctx)
                MacroLog.i("walk ${if (dir < 0) "left" else "right"} $i: on '${title.ifEmpty { "?" }}'")
                if (names(title, target)) { MacroLog.i("reached $target"); return true }
                if (title.isNotEmpty() && origin.isNotEmpty() && !names(title, origin)) {
                    // another map: back through the same exit, then the other side
                    MacroLog.i("this side leads to '$title', not $target: walking back")
                    for (k in 1..3) {
                        AreaNav.hold(ctx, -dir, 0.15); ctx.wait(2.5); fightIfBattle(ctx)
                        if (names(mapTitle(ctx), origin)) break
                    }
                    break
                }
            }
        }
        MacroLog.i("no way across to $target found on either side")
        return false
    }

    fun search(ctx: Context): String? {
        val ff = FeatherFinder.load(ctx)
        val tried = ArrayList<Point>()
        var lastWhy = "no cat found near the feather"
        for (pass in 0 until 3) {
            val spot = steer(ctx, tried)
            if (hunt(ctx, ff, span = 6 + 4 * pass, walks = if (pass == 0) 60 else 40)) return null
            if (spot == null) return "no feather on the area map and no cat around the arrival (the cat may be on another map " +
                "of this place, through a door or up stairs: map it by hand while its clue is still up)"
            if (spot.second) { tried += spot.first; lastWhy = "no cat at the quest markers that could hide the feather" }
            else lastWhy = "no cat found near the feather (searched ${pass + 1}x, wider each time)"
        }
        return lastWhy
    }

    /**
     * Walk toward the cat's spot on the area map (shared map walking: AreaNav).
     * Returns the spot and whether it is a quest marker standing in for a hidden feather,
     * or null when the map shows neither (the hunt then starts where the party stands).
     */
    fun steer(ctx: Context, skip: List<Point> = emptyList()): Pair<Point, Boolean>? {
        step("walking toward the feather on the area map")
        var spot: Pair<Point, Boolean>? = null
        val reached = AreaNav.steer(ctx, look = {
            // right after a trip the map may not open yet (area banner, fade-in): try a few times
            var view: AreaNav.View? = null
            for (attempt in 1..3) {
                // an encounter (frequent on field maps such as Karek Swampland) keeps the map shut:
                // fight it and wait for the field before opening the map
                waitForField(ctx, 15)
                var underMarker = false
                val v = AreaNav.look(ctx) { f ->
                    val (p, m) = catSpot(ctx, f, skip)
                    underMarker = m
                    listOfNotNull(p)
                }
                if (v.targets.isNotEmpty()) { view = v; spot = v.targets.first() to underMarker; break }
                MacroLog.i("feather not seen on the area map (try $attempt/3)")
                ctx.wait(2.5)
            }
            if (view == null) MacroLog.i("no feather on this map")
            view
        }, target = { it.targets.firstOrNull() }, onStep = { fightIfBattle(ctx) })
        if (spot != null && !reached) MacroLog.i("couldn't reach the spot on the area map; hunting from here")
        return spot
    }

    /**
     * Where the cat is on the open area map: the feather icon; else a feather partly hidden
     * by a quest "!" marker (a weaker match right by one); else a quest marker not tried yet
     * (true: it only may hide the feather).
     */
    private fun catSpot(ctx: Context, f: Frame, skip: List<Point>): Pair<Point?, Boolean> {
        AreaNav.findIcons(ctx, f, FEATHER_ICON).firstOrNull()?.let { return it to false }
        val bgr = ctx.colorMat() ?: return null to false
        val markers = AreaNav.findQuestMarkers(bgr)
        bgr.release()
        if (markers.isEmpty()) return null to false
        fun near(a: Point, b: Point) = abs(a.x - b.x) < 0.045 && abs(a.y - b.y) < 0.07
        val partial = AreaNav.findIcons(ctx, f, FEATHER_ICON, min = 0.5).firstOrNull { p -> markers.any { near(it, p) } }
        if (partial != null) {
            MacroLog.i("feather partly hidden by a quest marker at (${"%.2f".format(partial.x)}, ${"%.2f".format(partial.y)})")
            return partial to false
        }
        val left = markers.filter { m -> skip.none { near(it, m) } }
        val m = left.firstOrNull() ?: return null to false
        MacroLog.i("feather not seen; ${markers.size} quest marker(s) could hide it, trying the one at (${"%.2f".format(m.x)}, ${"%.2f".format(m.y)})")
        return m to true
    }

    private fun glide(ctx: Context, dx: Double, dy: Double, ms: Long) =
        ctx.drag(Stick.PRESS, Stick.end(dx, dy), ms)

    // --- 4. hunt -------------------------------------------------------------------
    /**
     * Walk in short steps around here, up to [span] steps either side, and tap the feather
     * bubble; true once the book opens (found). [walk] (i-th walk) replaces the pulses left
     * and right, e.g. CatRoute's sweep of the cat's drift range.
     */
    fun hunt(ctx: Context, ff: FeatherFinder = FeatherFinder.load(ctx), span: Int = 6, walks: Int = 60,
             walk: ((Int) -> Unit)? = null, what: String = "looking for the cat's feather bubble"): Boolean {
        var dir = -1.0
        var pos = 0
        var taps = 0
        step(what)
        repeat(walks) { i ->
            progress("$what (walk ${i + 1}/$walks${if (taps > 0) ", $taps taps" else ""})")
            fightIfBattle(ctx) // first: it takes its own screenshots
            var f1 = ctx.refresh()
            var seenMs = System.currentTimeMillis()
            if (ctx.find("scratchbook_header") != null) return collect(ctx)
            if (ctx.find("field_menu_button") == null) {
                FieldCheck.clear(ctx, "cat hunt")
                leaveTalk(ctx); f1 = ctx.refresh(); seenMs = System.currentTimeMillis()
                if (bookShows(ctx)) return collect(ctx)
                if (Battle.inBattle(ctx)) return@repeat // the next walk fights it first
            }
            val (score, p1) = ff.find(f1)
            if (score >= FeatherFinder.MIN_SCORE) {
                val aim = ff.aim(ctx, p1, seenMs)
                ctx.tapExact(aim.at)
                ctx.count("bubble_taps")
                taps++
                MacroLog.i("tapped the feather bubble (tap $taps) at (${"%.3f".format(aim.at.x)}, ${"%.3f".format(aim.at.y)}), " +
                    "led ${"%.3f".format(aim.lead)}, ${System.currentTimeMillis() - seenMs} ms after it was first seen")
                val tapMs = System.currentTimeMillis()
                if (awaitBook(ctx)) return collect(ctx)
                MacroLog.i("no book ${System.currentTimeMillis() - tapMs} ms after the tap: looking for the bubble again")
                return@repeat
            }
            if (walk != null) { walk(i); ctx.wait(0.4); return@repeat }
            if (abs(pos + dir) > span) dir = -dir
            glide(ctx, dir, 0.0, 300)
            pos += dir.toInt()
            ctx.wait(0.4)
        }
        // one walk is the planned single look on arrival (the bubble can show before anything moves)
        if (walks == 1 && walk != null) MacroLog.i("arrival look: " + (if (taps > 0) "the tap didn't take" else "no feather bubble yet") + " (the sweep follows)")
        else MacroLog.i("no feather bubble within $span steps of here after $walks walks ($taps taps)")
        return false
    }

    /** What to do next after a tap on the cat's bubble ([afterTap]). */
    internal enum class AfterTap { FOUND, TALK, WAIT, MISSED }

    /** [fieldMs] = how long the field has shown without a break; [talked] = it was gone at least once since the tap. */
    internal fun afterTap(book: Boolean, field: Boolean, fieldMs: Long, talked: Boolean) = when {
        book -> AfterTap.FOUND
        !field -> AfterTap.TALK
        fieldMs >= (if (talked) FIELD_BACK_MS else NO_TALK_MS) -> AfterTap.MISSED
        else -> AfterTap.WAIT
    }

    /** The field never gone this long after a bubble tap: the tap missed. */
    internal const val NO_TALK_MS = 3_500L
    /** The field back this long after the cat's talk: no book is coming (it also shows briefly between the talk and the book). */
    internal const val FIELD_BACK_MS = 5_000L
    private const val AWAIT_BOOK_MS = 30_000L

    /**
     * After a tap on the cat's bubble: tap the cat's talk along until the book shows (true), so no
     * walk or area map look runs into it. False when the field stays (the tap missed) or a battle came.
     */
    private fun awaitBook(ctx: Context): Boolean {
        val until = System.currentTimeMillis() + AWAIT_BOOK_MS
        var fieldSince = System.currentTimeMillis()
        var talked = false
        while (System.currentTimeMillis() < until) {
            ctx.wait(0.5)
            ctx.refresh()
            val field = ctx.find("field_menu_button") != null
            if (!field && Battle.inBattle(ctx)) return false
            when (afterTap(bookShows(ctx), field, System.currentTimeMillis() - fieldSince, talked)) {
                AfterTap.FOUND -> return true
                AfterTap.TALK -> { talkStep(ctx); talked = true; fieldSince = System.currentTimeMillis() }
                AfterTap.MISSED -> return false
                AfterTap.WAIT -> {}
            }
        }
        return false
    }

    /**
     * The scratchbook on screen: its title, or the reward banner over it (which hides the title
     * template). Only the top of the screen is read for the title: the app's own log line names the macro too.
     */
    private fun bookShows(ctx: Context): Boolean =
        ctx.find("scratchbook_header") != null || ctx.find("found_obtained") != null ||
            ctx.readText().any { it.center.y < 0.12 && it.center.x in 0.35..0.65 && "scratchbook" in Ocr.norm(it.text) }

    /** One step through an open conversation: decline an offer, else the next line. */
    private fun talkStep(ctx: Context) {
        val decline = listOf("do not", "don t", "no", "cancel", "leave", "not now", "never mind")
        val lines = ctx.readText()
        // the login-bonus ad's "Don't Watch" is no conversation: it is watched
        if (FieldCheck.isLoginAd(lines.map { it.text })) { FieldCheck.clear(ctx, "cat talk"); return }
        val no = lines.firstOrNull { l -> val n = Ocr.norm(l.text); decline.any { n == it || n.startsWith("$it ") } }
        if (no != null) {
            MacroLog.i("a conversation is open: choosing '${no.text}'")
            ctx.tapExact(no.center)
        } else {
            ctx.tap(Point(0.5, 0.85)) // next line of the conversation
        }
        ctx.wait(1.5)
    }

    /**
     * Walking bumped into someone and a conversation opened: decline any offer
     * ("Do not participate", "No", ...) and tap through the lines until the field is back. A battle
     * that started is no conversation: left to the hunt, which fights it.
     */
    private fun leaveTalk(ctx: Context) {
        repeat(8) {
            ctx.refresh()
            if (ctx.find("field_menu_button") != null || bookShows(ctx) || Battle.inBattle(ctx)) return
            talkStep(ctx)
        }
    }

    /** Clear the reward banners over the book and close it. */
    private fun collect(ctx: Context): Boolean {
        step("cat found: collecting the rewards")
        // what the banner says ("Obtained ..."): only its own lines, not the book's other clue rows behind it
        val banner = ctx.readText().filter { l -> Ocr.norm(l.text).let { "obtain" in it || "received" in it } }
            .joinToString(" | ") { it.text }.take(200)
        if (banner.isNotBlank()) MacroLog.i("reward banner: $banner")
        repeat(4) { ctx.tap(Point(0.5, 0.65)); ctx.wait(1.2) }
        ctx.tap(CLOSE); ctx.wait(1.5)
        return true
    }

    // --- helpers -----------------------------------------------------------------
    private fun ensureField(ctx: Context) {
        if (!waitForField(ctx, 20)) {
            // a trip that failed can leave a panel or a map open: Back presses clear it; only a game that stays away stops the run
            MacroLog.i("cat-scratchbook: the field isn't showing: back-to-field")
            ctx.runBasic("back-to-field")
            if (!waitForField(ctx, 10)) ctx.stop("failed: not on the field (open the game on any map first)")
        }
    }

    /** The field again after a missed cat (quick when it is showing already). */
    private fun backToField(ctx: Context) {
        if (!waitForField(ctx, 3)) ctx.runBasic("back-to-field")
    }

    private fun waitForField(ctx: Context, seconds: Int): Boolean {
        val end = System.currentTimeMillis() + seconds * 1000
        while (System.currentTimeMillis() < end) {
            ctx.refresh()
            if (ctx.find("field_menu_button") != null) return true
            if (ctx.find("title_continue") != null) { ctx.tap(Point(0.5, 0.75)); ctx.wait(6.0) }
            fightIfBattle(ctx)
            ctx.wait(1.0)
        }
        return false
    }

    /** A random encounter on the way: the basic macro battle fights it (its skills). */
    private fun fightIfBattle(ctx: Context) {
        ctx.refresh()
        if (!Battle.inBattle(ctx)) return
        val why = ctx.runBasic("battle")
        if (why == Battle.DEFEATED) ctx.stop(why)
    }
}
