package anothermacro.logic

import macroforge.*
import macroforge.logic.MapSweep
import macroforge.logic.ViewShift

/**
 * Every World Map trip, the step of the basic macro `teleport` (macros/basic/teleport.yaml):
 * Map → the era's tab → (Expand → the continent's entry) → the place's label, found by OCR and
 * by panning the map → the destination in the panel a label can open → Yes → the field.
 *
 * Other macros run it with [via] (`ctx.runBasic`): the cat scratchbook (CatDaily.kt) and the way
 * to the Another Dungeon door (DungeonDoor.kt). Where it can't find the place, it tries the map the
 * era tab shows and then every entry of the Expand list, and remembers the continent it found
 * the place on ([KnownPlaces]). The places: docs/knowledge-base/world-map.md.
 */
object Teleport {
    /** The basic macro that runs [go]. */
    const val MACRO = "teleport"

    /** How [go]'s stop reason starts when the party is at the place. */
    const val ARRIVED = "arrived at "

    /**
     * Where to: [era] = the era tab, [place] = the map label ("<label>, <continent>" names the
     * continent too), [continent] = the Expand entry to open first (null: learned, else searched),
     * [destination] = the entry to pick when the label opens a panel of destinations, [area] =
     * the label whose panel or mini map holds [place] (null: the islands' list, see [regionOf]).
     */
    data class Trip(val era: String, val place: String, val continent: String? = null, val destination: String = "", val area: String? = null) {
        fun params() = mapOf("era" to era, "place" to place, "continent" to (continent ?: ""), "destination" to destination, "area" to (area ?: ""))

        companion object {
            /** The teleport macro's options. */
            fun of(params: Map<String, String>) = Trip(
                params["era"]?.trim().orEmpty(), params["place"]?.trim().orEmpty(),
                params["continent"]?.trim()?.takeIf { it.isNotEmpty() }, params["destination"]?.trim().orEmpty(),
                params["area"]?.trim()?.takeIf { it.isNotEmpty() })
        }
    }

    /** How an arrival's stop reason ends when the place wasn't where it was remembered and was searched for. */
    const val SEARCHED = " (searched the World Map: "

    /** Why the last trip by [via] had to search the World Map ([SEARCHED]), or null: the caller's outcome names it. */
    var lastSearch: String? = null
        private set

    private val searches = ArrayList<String>()

    /** The trips since the last call that had to search the World Map (no fixed path), for the run outcome; empties the list. */
    @Synchronized
    fun takeSearches(): List<String> = searches.toList().also { searches.clear() }

    /** How an arrival's stop reason ends when the label gave no travel dialog and the trip went through another place first. */
    const val HOPPED = " (hopped via "

    /** The place the last trip by [via] hopped through ([HOPPED]) and why, or null. */
    var lastHop: String? = null
        private set

    /** Run the basic macro teleport for [trip] inside the calling macro: true when it got there. */
    fun via(ctx: Context, trip: Trip): Boolean {
        val why = ctx.runBasic(MACRO, trip.params())
        lastSearch = searchOf(why)
        lastSearch?.let {
            MacroLog.status("teleport to ${trip.place}: searched the World Map ($it)")
            searches += "${trip.place} ($it)"
            Trail.fallback(ctx, "World Map trip to ${trip.place} (no fixed path)", mapOf("place" to trip.place, "era" to trip.era, "why" to it))
        }
        lastHop = hopOf(why)
        lastHop?.let { MacroLog.status("teleport to ${trip.place}: hopped via $it") }
        if (lastSearch == null && why.startsWith(ARRIVED)) Trail.fixed(ctx, "World Map trip to ${trip.place} (no fixed path)")
        Trail.event(ctx, "teleport", "place" to trip.place, "era" to trip.era, "searched" to lastSearch, "hop" to lastHop, "arrived" to why.startsWith(ARRIVED))
        return why.startsWith(ARRIVED).also { if (!it) MacroLog.i("teleport to ${trip.place}: $why") }
    }

    /** The search note of an arrival's stop reason ("not on Garulea Continent; found on ..."), or null. */
    internal fun searchOf(why: String): String? =
        if (why.startsWith(ARRIVED) && SEARCHED in why) why.substringAfter(SEARCHED).removeSuffix(")") else null

    /** The hop note of an arrival's stop reason ("Nagsham: no travel dialog at Specter Palace"), or null. */
    internal fun hopOf(why: String): String? =
        if (why.startsWith(ARRIVED) && HOPPED in why) why.substringAfter(HOPPED).removeSuffix(")") else null

    private val MAP_BUTTON = Point(0.385, 0.917)
    private val CLOSE = Point(0.88, 0.03)
    private val PANEL_CLOSE = Point(0.825, 0.10) // the X of an island's panel on the world map
    // the era tabs' top half (a tap on their lower edge can land on a place label under it);
    // "???" is the fourth tab, right of Future
    internal val ERA = mapOf("Antiquity" to Point(0.1525, 0.135), "Present" to Point(0.2283, 0.135), "Future" to Point(0.3029, 0.135),
        "???" to Point(0.378, 0.15))
    internal val EXPAND = Point(0.844, 0.935)
    /** Mean grey change (0-255) above which a world-map drag moved the view. */
    internal const val MAP_MOVED = 4.0

    /** Places on islands that the Expand view lists apart from the continents. */
    private val REGIONS = mapOf(
        "Snake Bone Island" to listOf("Snake Tail Corabel", "Snake Spine Gabaraki", "Konium", "Konium Bridge", "Snake Liver Damaku",
            "Snake Neck Igoma", "Snake Dream", "Snake Skull Mescita"),
        "Astra Island" to listOf("Astra Pier", "Astra Forest", "Resttin", "Astra Mountains", "Astral Ruins", "Astrarium", "Astra Woodlands"),
        "Remulia" to listOf("Floating City - Remulia", "Corridor of Time Water", "Ark Exterior", "Ark Interior"),
    )
    /** Expand entries besides "... Continent" (searched when a place isn't where it was looked for). */
    private val REGION_NAMES = REGIONS.keys + listOf("Snake Bone", "Astra", "Ogres Spike", "Illusion World", "Underworld")
    private val CONTINENT_NAMES = listOf("Migleina", "Garulea", "Zerberiya", "Kiliphe")
    /** The islands' continents (Expand entries). */
    private val ISLAND_CONTINENT = mapOf("Snake Bone Island" to "Migleina Continent")

    /** The island a place is on (its label on the continent map opens a panel of its places), or null. */
    internal fun regionOf(place: String) = REGIONS.entries.firstOrNull { (_, places) -> places.any { Ocr.norm(it) == Ocr.norm(place) } }?.key

    /**
     * "<label>, <continent>": the map label and that continent's Expand entry (null when the name
     * carries none).
     */
    internal fun splitPlace(place: String): Pair<String, String?> {
        val m = Regex("""^(.+),\s*([A-Za-z]+)$""").find(place.trim()) ?: return place to null
        val c = CONTINENT_NAMES.firstOrNull { it.equals(m.groupValues[2], true) } ?: return place to null
        return m.groupValues[1].trim() to "$c Continent"
    }

    /**
     * The continent (Expand entry) to open for [place], if known: named in it, learned for the
     * place itself, else for another place on the same island, else the island's own continent.
     */
    internal fun continentFor(ctx: Context, place: String, era: String): String? {
        splitPlace(place).second?.let { return it }
        KnownPlaces.continent(ctx, place, era)?.let { return it }
        val region = regionOf(place) ?: return null
        REGIONS[region].orEmpty().firstNotNullOfOrNull { KnownPlaces.continent(ctx, it, era) }?.let { return it }
        return ISLAND_CONTINENT[region]
    }

    // --- the step ---------------------------------------------------------------------------

    /** The whole trip, from the field; the stop reason ([ARRIVED] + the place, or why not). */
    fun go(ctx: Context, trip: Trip): String = go(ctx, trip, null).also {
        // a trip that didn't arrive leaves nothing open: the caller starts its next step from the field
        if (!it.startsWith(ARRIVED)) leaveMap(ctx)
    }

    /** Whether an island's panel is open on the World Map (so its X can be tapped to close it). */
    private var panelOpen = false

    /** Close the island panel and the World Map, and get the game back to the field (Back presses if it takes more). */
    internal fun leaveMap(ctx: Context) {
        if (panelOpen) { panelOpen = false; ctx.tap(PANEL_CLOSE); ctx.wait(1.5) }
        if (onWorldMap(ctx)) closeMap(ctx)
        if (!waitForField(ctx, 3)) {
            MacroLog.i("teleport: the field isn't showing after the trip: back-to-field")
            ctx.runBasic("back-to-field")
        }
    }

    /**
     * [hopped]: the place a first try went through because the label gave no travel dialog (then a
     * second "no dialog" ends the trip: one hop per trip).
     */
    private fun go(ctx: Context, trip: Trip, hopped: String?): String {
        if (trip.place.isEmpty()) return "no place to travel to"
        if (trip.era !in ERA) return "unknown era '${trip.era}' (one of ${ERA.keys.joinToString()})"
        val place = splitPlace(trip.place).first
        val sub = trip.destination
        val region = trip.area ?: KnownPlaces.area(ctx, place, trip.era) ?: regionOf(place)
        val where = place + if (sub.isNotEmpty()) " ($sub)" else ""
        if (!waitForField(ctx, 20)) return "not on the field"
        if (!openWorldMap(ctx, trip.era)) return "the world map didn't open"
        val known = trip.continent ?: continentFor(ctx, trip.place, trip.era)
        if (known != null) {
            MacroLog.i("$place: on $known")
            // the era tab can open on that continent already: one look before Expand
            labelInView(ctx, place)?.let { return settle(ctx, trip, goVia(ctx, it, place, sub), place, where, "", hopped) }
            // always through Expand: a fixed path starts from the view the continent opens on
            var opened = openContinent(ctx, known)
            if (!opened) {
                // the era tab tap may not have switched the tab (the map was still opening): again
                MacroLog.i("no '$known' in the Expand list: the ${trip.era} tab again")
                closeExpand(ctx)
                tapEra(ctx, trip.era)
                labelInView(ctx, place)?.let { return settle(ctx, trip, goVia(ctx, it, place, sub), place, where, "", hopped) }
                opened = openContinent(ctx, known)
            }
            if (opened) {
                // the fixed path first: the pans learned for this label, no searching
                val target = region ?: place
                var why = "no fixed path to $target yet"
                if (KnownPlaces.path(ctx, target, trip.era, known) != null) {
                    step("going to $target by its fixed path")
                    followPath(ctx, trip.era, known, place, sub, region)?.let { return settle(ctx, trip, it, place, where, "", hopped) }
                    why = "the fixed path to $target didn't reach its label"
                    MacroLog.i("$place: $why; searching ($known opened again)")
                    openContinent(ctx, known)
                }
                step("looking for $place on $known")
                searchAndGo(ctx, place, sub, region, Rec(trip.era, known))?.let {
                    return settle(ctx, trip, it, place, where, SEARCHED + "$why; searched $known, path recorded)", hopped)
                }
                MacroLog.i("$place wasn't on $known; searching")
            } else {
                MacroLog.i("$place: no '$known' in the Expand list; looking on this map")
                closeExpand(ctx)
            }
        }
        // a place with no continent is looked for on the map the tab shows (its usual way); one that
        // isn't where it was remembered, or isn't there, is searched for: the stop reason says so
        val why = if (known != null) "not on $known" else "not on the map the ${trip.era} tab shows"
        step("looking for $place on the map shown")
        if (ctx.readText().none { Ocr.norm(it.text) == "world map" }) return "the world map closed"
        searchAndGo(ctx, place, sub, region)?.let {
            return settle(ctx, trip, it, place, where, if (known != null) SEARCHED + "$why; found on the map the tab shows)" else "", hopped)
        }
        // not on this map: each entry of the Expand list
        ctx.tap(EXPAND); ctx.wait(2.0)
        val expandText = ctx.readText()
        val continents = expandText.filter { l -> l.text.contains("Continent", true) || REGION_NAMES.any { Ocr.similarity(l.text, it) >= 0.8 } }
            .sortedByDescending { l -> region != null && Ocr.similarity(l.text, region) >= 0.8 }.map { it.text }
        MacroLog.i("regions (want ${region ?: "?"}): ${continents.joinToString().ifEmpty { "none read; saw: " + expandText.joinToString { it.text }.take(200) }}")
        for (name in continents) {
            if (ctx.readText().none { l -> l.text == name }) { ctx.tap(EXPAND); ctx.wait(2.0) }
            val line = ctx.readText().firstOrNull { it.text == name } ?: continue
            step("looking for $place on $name")
            ctx.tap(line.center); ctx.wait(2.0)
            searchAndGo(ctx, place, sub, region, Rec(trip.era, name))?.let {
                KnownPlaces.learn(ctx, place, trip.era, name)
                return settle(ctx, trip, it, place, where, SEARCHED + "$why; found on $name, remembered)", hopped)
            }
        }
        closeMap(ctx)
        return "couldn't find $place on the world map (not unlocked yet?)"
    }

    /** What a tap on a place's label led to. */
    internal enum class Outcome {
        /** The trip was confirmed and the party is on the field there. */
        TRAVELLED,
        /** The label gave no travel dialog (the map is still open): already there, or not a travel point. */
        NO_DIALOG,
        /** The trip started but didn't finish. */
        FAILED,
    }

    /**
     * The stop reason for [outcome]. With no travel dialog: hop (travel through another place first,
     * see [hop]) and run the trip again, once per trip, so the trip always ends at the arrival point.
     */
    private fun settle(ctx: Context, trip: Trip, outcome: Outcome, place: String, where: String, note: String, hopped: String?): String {
        when (outcome) {
            Outcome.TRAVELLED -> { partyMap = place; return ARRIVED + where + note + (hopped?.let { "$HOPPED$it: no travel dialog at $place)" } ?: "") }
            Outcome.FAILED -> return "couldn't travel to $where"
            Outcome.NO_DIALOG -> {}
        }
        if (hopped != null) {
            closeMap(ctx)
            return "no travel dialog for $place even after a hop to $hopped (not a travel point?)"
        }
        val via = hop(ctx, trip, place)
        if (via == null) {
            closeMap(ctx)
            return "no travel dialog for $place and no other place to hop through"
        }
        MacroLog.i("$place: no travel dialog; hopped to $via, trying again")
        return go(ctx, trip, via)
    }

    /**
     * With the World Map still open after a label without a travel dialog: travel to another place
     * so the next trip starts from somewhere else. The labels in view first, farthest from the target first ([hopCandidates],
     * at most [HOP_TRIES]), then places known on the same era and continent. The place travelled to, or null.
     */
    private fun hop(ctx: Context, trip: Trip, place: String): String? {
        if (!onWorldMap(ctx)) return null
        step("no travel dialog for $place: hopping through another place")
        for (c in hopCandidates(withWrapped(ctx.readText()), place, lastTap, partyMap)) {
            MacroLog.i("hop: trying ${c.text}")
            if (!onWorldMap(ctx)) return null
            when (goVia(ctx, c, c.text, "")) {
                Outcome.TRAVELLED -> { partyMap = c.text; return c.text }
                Outcome.FAILED -> return null
                Outcome.NO_DIALOG -> {}
            }
        }
        val continent = continentFor(ctx, trip.place, trip.era) ?: return null
        for (name in KnownPlaces.near(ctx, trip.era, continent, place).take(HOP_TRIES)) {
            MacroLog.i("hop: looking for $name (known on $continent)")
            when (searchAndGo(ctx, name, "", KnownPlaces.area(ctx, name, trip.era))) {
                Outcome.TRAVELLED -> { partyMap = name; return name }
                Outcome.FAILED -> return null
                else -> {}
            }
        }
        return null
    }

    /** How many other labels a hop tries before using the known places. */
    internal const val HOP_TRIES = 3

    /**
     * The labels to hop through when [place] gave no travel dialog: place labels in [lines], not
     * [place] itself, not a name of its map and not the map the party is on ([party], when known:
     * a label of the map it stands on gives no dialog either), clear of the map's buttons, the
     * farthest from [from] (the target's label) first, at most [HOP_TRIES].
     */
    internal fun hopCandidates(lines: List<Ocr.Line>, place: String, from: Point?, party: String? = null): List<Ocr.Line> {
        val origin = from ?: Point(0.5, 0.55)
        fun d(l: Ocr.Line) = (l.center.x - origin.x).let { it * it } + (l.center.y - origin.y).let { it * it }
        return lines.filter {
            placeLike(it) && !nearButtons(it.center) && !isPlace(it, place) && !sameMap(it.text, place) &&
                (party.isNullOrEmpty() || !sameMap(it.text, party))
        }
            .sortedByDescending { d(it) }
            .distinctBy { Ocr.norm(it.text) }
            .take(HOP_TRIES)
    }

    /**
     * The map the party is on as far as this app knows: set when a trip arrives and when the area
     * map's title is read ([mapTitle]). Never read just to fill it; a stale value only skips a label.
     */
    private var partyMap: String? = null

    /** Where the last label was tapped (the hop picks the labels farthest from it). */
    private var lastTap: Point? = null

    private fun step(text: String) = MacroLog.status("teleport: $text")

    /** The field (or a battle that started on arrival: the caller fights it); taps through the title screen. */
    private fun waitForField(ctx: Context, seconds: Int): Boolean {
        val end = System.currentTimeMillis() + seconds * 1000
        while (System.currentTimeMillis() < end) {
            ctx.refresh()
            if (ctx.find("field_menu_button") != null || Battle.inBattle(ctx)) return true
            if (ctx.find("title_continue") != null) { ctx.tap(Point(0.5, 0.75)); ctx.wait(6.0) }
            ctx.wait(1.0)
        }
        return false
    }

    /** Open the World Map on [era]'s tab. A tap the Map button ignores is retried. */
    internal fun openWorldMap(ctx: Context, era: String): Boolean {
        step("opening the world map")
        for (attempt in 1..3) {
            if (attempt > 1) waitForField(ctx, 10)
            ctx.tap(MAP_BUTTON); ctx.wait(2.5)
            if (onWorldMap(ctx)) {
                step("on the world map: $era")
                tapEra(ctx, era)
                return true
            }
            ctx.wait(1.5)
            if (onWorldMap(ctx)) {
                step("on the world map: $era")
                tapEra(ctx, era)
                return true
            }
            MacroLog.i("world map didn't open (try $attempt/3)")
        }
        MacroLog.i("the world map never opened")
        return false
    }

    private fun onWorldMap(ctx: Context) = ctx.readText().any { Ocr.norm(it.text) == "world map" }

    /**
     * The [era] tab. A tab that is greyed out (the continent in view has no map in that era)
     * doesn't take the tap and the view stays the same: [EraTabs.switch] then tries continents
     * (Migleina first) before the tab, until the view changes. Unchanged view with the labels of
     * that era in view: the tab was open already, no continent detour.
     */
    internal fun tapEra(ctx: Context, era: String) {
        val port = EraTabs.WorldMapPort(ctx, era, tapTab = {
            ctx.tap(ERA.getValue(era)); ctx.wait(2.0)
            // a label under the tab took the tap: say No to the trip it offers
            if (sayNo(ctx)) {
                MacroLog.i("the $era tab tap opened a trip prompt: No")
                ctx.tap(ERA.getValue(era)); ctx.wait(2.0)
            }
        }, alreadyOnEra = {
            KnownPlaces.inView(ctx, ctx.readText().filter { placeLike(it) }.map { it.text })?.takeIf { it.era.equals(era, true) }
                ?.also { MacroLog.i("the $era tab is open already (the labels in view are on ${it.continent})") } != null
        })
        EraTabs.switch(port, era)
    }

    /** "Moving to ...?" on screen: No. Whether it was there. */
    internal fun sayNo(ctx: Context): Boolean {
        val lines = ctx.readText()
        if (lines.none { it.text.startsWith("Moving to") }) return false
        val no = lines.firstOrNull { Ocr.norm(it.text) == "no" && it.center.y > 0.4 }
        ctx.tap(no?.center ?: Point(0.412, 0.568)); ctx.wait(1.0)
        return true
    }

    /** Expand → tap [continent]'s entry (by its text). */
    internal fun openContinent(ctx: Context, continent: String): Boolean {
        fun listShown(lines: List<Ocr.Line>) = lines.any { l -> l.text.contains("Continent", true) || REGION_NAMES.any { Ocr.similarity(l.text, it) >= 0.8 } }
        val expand = ctx.readText().firstOrNull { Ocr.norm(it.text) == "expand" && it.center.y > 0.75 }
        ctx.tap(expand?.center ?: EXPAND); ctx.wait(2.0)
        var read = ctx.readText()
        // no list after the tap: Expand folded a list that was open already: tap it again
        if (!listShown(read)) { ctx.tap(expand?.center ?: EXPAND); ctx.wait(2.0); read = ctx.readText() }
        // a list that shows other entries only (regions): its rest is above or below, so scroll it
        for (attempt in 0..2) {
            val line = read.firstOrNull { Ocr.similarity(it.text, continent) >= 0.8 }
            if (line != null) { ctx.tap(line.center); ctx.wait(2.0); return true }
            if (!listShown(read)) return false
            MacroLog.i("no '$continent' among: ${read.filter { it.center.y > 0.12 }.joinToString { it.text }.take(200)}")
            val up = attempt % 2 == 0
            ctx.drag(Point(0.5, if (up) 0.3 else 0.7), Point(0.5, if (up) 0.7 else 0.3), 500); ctx.wait(1.0)
            read = ctx.readText()
        }
        return false
    }

    /** A line of the open Expand list that names a continent or another of its entries. */
    internal fun isExpandEntry(text: String) = text.contains("Continent", true) || REGION_NAMES.any { Ocr.similarity(text, it) >= 0.8 }

    /** The Expand list left open (one of its entries shows): Expand again folds it. */
    internal fun closeExpand(ctx: Context) {
        val open = ctx.readText().any { l -> l.text.contains("Continent", true) || REGION_NAMES.any { Ocr.similarity(l.text, it) >= 0.8 } }
        if (!open) return
        val expand = ctx.readText().firstOrNull { Ocr.norm(it.text) == "expand" && it.center.y > 0.75 }
        ctx.tap(expand?.center ?: EXPAND); ctx.wait(1.5)
    }

    /** Close the World Map (after saying No to a trip prompt a stray tap opened). */
    internal fun closeMap(ctx: Context) {
        panelOpen = false
        sayNo(ctx)
        ctx.tap(CLOSE); ctx.wait(1.5)
    }

    /** [place]'s label in the view as it is (no panning), clear of the map's buttons. */
    private fun labelInView(ctx: Context, place: String): Ocr.Line? =
        withWrapped(ctx.readText()).firstOrNull { it.center.y > 0.12 && isPlace(it, place) }?.takeIf { !nearButtons(it.center) }

    private fun isPlace(l: Ocr.Line, place: String) =
        Ocr.norm(l.text) == Ocr.norm(place) || Ocr.similarity(l.text, place) >= 0.85 || MapSweep.looseSimilarity(l.text, place) >= 0.85

    /**
     * Where to tap a label: its middle, unless the map is at its edge and the label still sits
     * against Expand (bottom right); then the end of the label away from that button.
     */
    private fun tapPoint(l: Ocr.Line): Point {
        val b = l.box
        if (!(l.center.x > 0.7 && l.center.y > 0.75)) return l.center
        // the label's frame reaches a little past its text
        val left = Point(b.x + b.w * 0.1, b.y + b.h * 0.3)
        val right = Point(minOf(b.x + b.w + 0.03, 0.915), b.y + b.h * 0.3)
        fun d(p: Point) = (p.x - EXPAND.x).let { it * it } + (p.y - EXPAND.y).let { it * it }
        return if (d(right) > d(left)) right else left
    }

    /**
     * Whether a label at [p] must be dragged to the middle before it is tapped: not inside an island's
     * panel (it doesn't pan, so a drag moves nothing), only on the map itself.
     */
    internal fun needsDrag(p: Point, inPanel: Boolean) = !inPanel && nearButtons(p)

    /** Where to tap a label inside an island's panel: where it is, but never on the panel's own X. */
    internal fun panelTapPoint(l: Ocr.Line): Point {
        fun d(p: Point) = Math.hypot(p.x - PANEL_CLOSE.x, p.y - PANEL_CLOSE.y)
        if (d(l.center) > 0.06) return l.center
        val b = l.box
        return Point(b.x + b.w * 0.1, b.y + b.h * 0.5)
    }

    internal fun nearButtons(p: Point) = (p.x > 0.7 && p.y > 0.75) || p.x > 0.85 || (p.y < 0.28 && p.x < 0.52) || (p.x < 0.25 && p.y > 0.8)

    private fun isYes(l: Ocr.Line) = Ocr.norm(l.text) == "yes" && l.center.y > 0.4

    /**
     * Where World Map drags may start and end: below the top bar (about the top 150 px of the 461 px
     * screen, where a drag doesn't pan) and left of the floating buttons
     * (why: docs/knowledge-base/world-map.md).
     */
    internal val MAP_SAFE = MapSweep.Safe(xMin = 0.04, xMax = 0.9, yMin = 0.33, yMax = 0.9)

    /** The World Map as a [MapSweep.View]: a drag moved it when the picture changed. */
    private class MapView(val ctx: Context) : MapSweep.View {
        private var last: Point? = null
        override fun read() = ctx.readText()
        override fun shift() = last
        override fun drag(from: Point, to: Point): Boolean {
            val before = ctx.refresh().gray.clone()
            ctx.drag(from, to, 700); ctx.wait(1.0)
            val after = ctx.refresh().gray
            val change = Route.change(before, after)
            last = if (change >= MAP_MOVED) runCatching { ViewShift.measure(before, after, MAP_SAFE, Point(to.x - from.x, to.y - from.y)) }.getOrNull() else null
            before.release()
            return change >= MAP_MOVED
        }
    }

    /** The pans of [rec] to remember: the fewest drags with the same net effect, else every pan it made. */
    private fun netPath(rec: MapSweep.Recording): List<MapSweep.Drag> {
        val all = rec.drags.toList()
        val short = MapSweep.shortPath(all, rec.shifts.toList(), MAP_SAFE) ?: return all
        return if (short.size < all.size) short else all
    }

    /** A learned path longer than this many pans is shortened (measured) on its next successful trip. */
    private const val SHORT_PATH = 3

    /**
     * Sweep the map shown: this view first, then from the top-left corner row by row until the view
     * stops moving (any map size), calling [visit] with each view's text until it returns true (then true).
     */
    private fun sweep(ctx: Context, view: MapSweep.View = MapView(ctx), visit: (List<Ocr.Line>) -> Boolean): Boolean =
        MapSweep.sweep(view, MAP_SAFE, log = { MacroLog.i(it) }, visit = visit)

    /** Where a search's pans are learned from: the era and the continent the sweep started on (freshly opened by Expand). */
    internal class Rec(val era: String, val continent: String)

    /**
     * Follow the pans learned for [place]'s label (or its [region]'s label) from the freshly opened
     * continent, then tap what is there: the outcome, or null when the label isn't where the path
     * leads (the caller searches).
     */
    private fun followPath(ctx: Context, era: String, continent: String, place: String, sub: String, region: String?): Outcome? {
        val target = region ?: place
        val learned = KnownPlaces.path(ctx, target, era, continent) ?: return null
        // the stored path first; a shortened one that missed is followed by the longer path it replaced
        val trials = listOfNotNull(learned.path, learned.old)
        for ((n, path) in trials.withIndex()) {
            if (n > 0) {
                MacroLog.i("the short path to $target missed; trying the longer one it replaced (${path.size} pans) — reported so the path can be fixed")
                openContinent(ctx, continent)
            }
            val rec = MapSweep.Recording(MapView(ctx))
            val moved = MapSweep.replay(rec, path)
            MacroLog.i("fixed path to $target: ${path.size} pans, $moved moved the view")
            val out = reach(ctx, learned.spot, place, sub, region) { spot ->
                when {
                    n == 1 -> {
                        // the short path was wrong: back to the long one for good
                        KnownPlaces.learnPath(ctx, target, era, continent, path, spot, noShort = true)
                    }
                    learned.old != null -> KnownPlaces.learnPath(ctx, target, era, continent, path, spot, noShort = true, quiet = true)
                    path.size > SHORT_PATH && learned.noShort -> MacroLog.i("the path to $target is ${path.size} pans and stays long: its short form missed before")
                    path.size > SHORT_PATH -> {
                        // measured while it was followed: the same view by the net movement only
                        val short = MapSweep.shortPath(rec.drags.toList(), rec.shifts.toList(), MAP_SAFE)
                        if (short != null && short.size < path.size) {
                            MacroLog.i("the path to $target is ${path.size} pans; learning its short form (${short.size} pans)")
                            KnownPlaces.learnPath(ctx, target, era, continent, short, spot, old = path)
                        } else if (short == null) {
                            MacroLog.i("the path to $target is ${path.size} pans and stays long: ${rec.shifts.count { it == null }} of ${rec.shifts.size} pans could not be measured")
                        }
                    }
                }
            }
            if (out != null) return out
        }
        return null
    }

    /** At the view a path led to: tap the label (or the area's, then the place in its panel); null when it isn't there. [onFound] gets where the label sat. */
    private fun reach(ctx: Context, spot: Point?, place: String, sub: String, region: String?, onFound: (Point) -> Unit): Outcome? {
        var read = ctx.readText()
        fun near(l: Ocr.Line) = spot?.let { Math.hypot(l.center.x - it.x, l.center.y - it.y) } ?: 0.0
        if (region == null) {
            val label = withWrapped(read).filter { it.center.y > 0.12 && isPlace(it, place) }.minByOrNull { near(it) } ?: return null
            if (nearButtons(label.center)) return null
            onFound(label.center)
            return goVia(ctx, label, place, sub)
        }
        val island = regionLabel(read, region) ?: return null
        onFound(island.center)
        MacroLog.i("opening $region")
        ctx.tap(island.center); ctx.wait(2.0)
        read = ctx.readText()
        panelOpen = true
        val label = withWrapped(read).firstOrNull { it.center.y > 0.12 && isPlace(it, place) }
        if (label == null) {
            MacroLog.i("$place not in the $region panel: ${read.joinToString { it.text }.take(200)}")
            ctx.tap(PANEL_CLOSE); ctx.wait(1.5); panelOpen = false
            return null
        }
        return goVia(ctx, label, place, sub, true).also { if (it == Outcome.TRAVELLED) panelOpen = false }
    }

    /** The label of the area (an island) [region] among [read]. */
    private fun regionLabel(read: List<Ocr.Line>, region: String): Ocr.Line? = read.firstOrNull {
        it.center.y > 0.12 && (Ocr.similarity(it.text, region) >= 0.8 ||
            (Ocr.norm(it.text).length >= 8 && Ocr.norm(region).startsWith(Ocr.norm(it.text))))
    }

    /** Pan around the visible map looking for [place]'s label; tap it and confirm the trip. */
    internal fun searchAndGo(ctx: Context, place: String, sub: String, region: String? = null, record: Rec? = null): Outcome? {
        var went: Outcome? = null
        val rec = MapSweep.Recording(MapView(ctx))
        sweep(ctx, rec) { first ->
            var read = first
            var inPanel = false
            MacroLog.i("map labels: " + read.filter { it.center.y > 0.12 }.joinToString { it.text }.take(300))
            fun placeLabel() = withWrapped(read).firstOrNull { it.center.y > 0.12 && isPlace(it, place) }
            var label = placeLabel()
            if (label == null && region != null) {
                // an area (an island) is one label on the map: it opens a panel or mini map of its places
                val island = regionLabel(read, region)
                if (island != null) {
                    // the fixed path to the island's label, for the next trip
                    record?.let { KnownPlaces.learnPath(ctx, region, it.era, it.continent, netPath(rec), island.center) }
                    MacroLog.i("opening $region")
                    ctx.tap(island.center); ctx.wait(2.0)
                    read = ctx.readText()
                    label = placeLabel()
                    inPanel = true
                    panelOpen = true
                    if (label == null) { MacroLog.i("$place not in the $region panel: ${read.joinToString { it.text }.take(200)}"); ctx.tap(PANEL_CLOSE); ctx.wait(1.5); panelOpen = false; inPanel = false }
                }
            }
            if (label == null) return@sweep false
            if (needsDrag(label.center, inPanel)) {
                // too close to Expand / the era icons / the side buttons: drag it to the middle first
                // (the drag starts in the safe area beside the labels, never on this label: the map moves wherever it starts)
                val map = rec
                for (attempt in 0 until 2) {
                    val dx = (0.45 - label!!.center.x).coerceIn(-0.7, 0.7)
                    val dy = (0.55 - label.center.y).coerceIn(-0.45, 0.45)
                    MapSweep.pan(map, dx, dy, read, MAP_SAFE) { MacroLog.i(it) }
                    read = ctx.readText()
                    label = placeLabel() ?: return@sweep false
                    if (!nearButtons(label.center)) break
                }
                if (nearButtons(label!!.center)) { MacroLog.i("$place: the label stays near the map's buttons"); return@sweep false }
            }
            if (!inPanel) record?.let { KnownPlaces.learnPath(ctx, place, it.era, it.continent, netPath(rec), label!!.center, region) }
            went = goVia(ctx, label, place, sub, inPanel)
            if (went == Outcome.TRAVELLED) panelOpen = false
            true
        }
        return went
    }

    // --- mode map_places: every label of every map, into KnownPlaces --------------------------

    /** Text on the World Map that isn't a place: the era tabs, the title, the buttons. */
    private val NOT_PLACES = setOf("world map", "expand", "antiq", "pres", "fut", "hollow", "antiquity", "present", "future")

    /** Whether [l] can be a place's label (below the era tabs, not a button). */
    internal fun placeLike(l: Ocr.Line): Boolean {
        val n = Ocr.norm(l.text)
        if (l.center.y < 0.12 || (l.center.y < 0.28 && l.center.x < 0.52)) return false
        // the Expand button's label (read garbled as "Dxpand", "Ppand", ...) and the side buttons
        if ((l.center.x > 0.76 && l.center.y > 0.86) || l.center.x > 0.93) return false
        if (n.length < 3 || n in NOT_PLACES || n.all { it == '?' || it == ' ' }) return false
        return n.count { it.isLetter() } >= 3
    }

    /**
     * Every era tab, every entry of its Expand list, a full sweep of each map: each label read
     * at least twice is remembered with its era and continent ([KnownPlaces]) and logged as
     * "MAPPED <era> / <continent>: ...". Labels on the map only (an island's places are inside
     * its panel: not opened). The stop reason sums it up.
     */
    fun mapPlaces(ctx: Context): String {
        if (!waitForField(ctx, 20)) return "not on the field"
        var maps = 0
        var places = 0
        var opened = false
        for (era in ERA.keys) {
            if (!opened) { if (!openWorldMap(ctx, era)) return "the world map didn't open"; opened = true }
            else tapEra(ctx, era)
            val expand = ctx.readText().firstOrNull { Ocr.norm(it.text) == "expand" && it.center.y > 0.75 }
            ctx.tap(expand?.center ?: EXPAND); ctx.wait(2.0)
            val entries = ctx.readText().filter { l -> l.text.contains("Continent", true) || REGION_NAMES.any { Ocr.similarity(l.text, it) >= 0.8 } }.map { it.text }.distinct()
            MacroLog.i("map_places: $era: ${entries.joinToString().ifEmpty { "no Expand entries" }}")
            if (entries.isEmpty()) closeExpand(ctx)
            for (name in entries.ifEmpty { listOf("") }) {
                if (name.isNotEmpty()) {
                    if (ctx.readText().none { it.text == name }) {
                        val ex = ctx.readText().firstOrNull { Ocr.norm(it.text) == "expand" && it.center.y > 0.75 }
                        ctx.tap(ex?.center ?: EXPAND); ctx.wait(2.0)
                    }
                    val line = ctx.readText().firstOrNull { it.text == name } ?: continue
                    ctx.tap(line.center); ctx.wait(2.0)
                }
                step("mapping $era / ${name.ifEmpty { "the map shown" }}")
                val counts = LinkedHashMap<String, Pair<String, Int>>()
                // the pans from the opened continent to the first view where a label sits clear of the buttons
                val paths = LinkedHashMap<String, Pair<List<MapSweep.Drag>, Point>>()
                val rec = MapSweep.Recording(MapView(ctx))
                sweep(ctx, rec) { read ->
                    for (l in withWrapped(read)) if (placeLike(l)) {
                        val k = Ocr.norm(l.text)
                        counts[k] = (counts[k]?.first ?: l.text.trim()) to ((counts[k]?.second ?: 0) + 1)
                        if (k !in paths && !nearButtons(l.center)) paths[k] = netPath(rec) to l.center
                    }
                    false
                }
                // a wrapped label is also read as its two halves: keep the joined one
                val found = counts.values.filter { it.second >= 2 }.map { it.first }
                val kept = found.filterNot { a -> found.any { b -> b != a && Ocr.norm(b).length > Ocr.norm(a).length && Ocr.norm(b).contains(Ocr.norm(a)) } }
                for (p in kept) {
                    KnownPlaces.learn(ctx, p, era, name, quiet = true)
                    // a map with no Expand entry has no fresh start: no fixed path
                    if (name.isNotEmpty()) paths[Ocr.norm(p)]?.let { (path, spot) -> KnownPlaces.learnPath(ctx, p, era, name, path, spot, quiet = true) }
                }
                MacroLog.i("MAPPED $era / ${name.ifEmpty { "-" }}: ${kept.joinToString(" | ")}")
                maps++; places += kept.size
            }
        }
        closeMap(ctx)
        return "mapped $places place labels on $maps maps (log: MAPPED lines)"
    }
    /**
     * [lines] plus each label that wraps onto a second line, joined into one line ("Nazrik, City of"
     * over "Shadows"): the second line starts right under the first and overlaps it across.
     */
    internal fun withWrapped(lines: List<Ocr.Line>): List<Ocr.Line> {
        val joined = ArrayList<Ocr.Line>()
        for (a in lines) for (b in lines) {
            if (a === b) continue
            val ab = a.box; val bb = b.box
            val gap = bb.y - (ab.y + ab.h)
            val overlap = minOf(ab.x + ab.w, bb.x + bb.w) - maxOf(ab.x, bb.x)
            if (gap < -ab.h * 0.3 || gap > ab.h * 0.8 || overlap < minOf(ab.w, bb.w) * 0.5) continue
            val x = minOf(ab.x, bb.x); val y = ab.y
            joined += Ocr.Line("${a.text} ${b.text}", Region(x, y, maxOf(ab.x + ab.w, bb.x + bb.w) - x, bb.y + bb.h - y))
        }
        return lines + joined
    }

    /**
     * Where a world-map drag of ([dx], [dy]) starts: the middle, unless a place label from the last
     * read ([labels]) is there (a drag that starts on a label doesn't move the map).
     */
    internal fun dragStart(dx: Double, dy: Double, labels: List<Ocr.Line>): Point = dragStarts(dx, dy, labels).first()

    /**
     * Where a world-map drag of ([dx], [dy]) can start, best first: off every place label from the
     * last read ([labels]), with the whole drag on the map (below the era tabs, clear of the screen
     * edges). Labels sit thick on some maps, so starts across the width are tried.
     */
    internal fun dragStarts(dx: Double, dy: Double, labels: List<Ocr.Line>): List<Point> = MapSweep.dragStarts(dx, dy, labels, MAP_SAFE)

    /**
     * Tap a place's [label] on the world map, pick [sub] in its destinations panel if one opens, confirm the trip.
     * With no travel dialog the map stays open ([Outcome.NO_DIALOG]) for the caller to hop.
     */
    internal fun goVia(ctx: Context, label: Ocr.Line, place: String, sub: String, inPanel: Boolean = false): Outcome {
        lastTap = label.center
        ctx.tap(if (inPanel) panelTapPoint(label) else tapPoint(label)); ctx.wait(2.0)
        var lines = ctx.readText()
        if (lines.none { isYes(it) } && lines.none { it.text.startsWith("Moving to") }) {
            // some places open a panel of destinations
            val entries = lines.filter { it.center.x > 0.55 && it.center.y in 0.25..0.75 }
            val entry = (if (sub.isNotEmpty()) entries.maxByOrNull { Ocr.similarity(it.text, sub) }?.takeIf { Ocr.similarity(it.text, sub) > 0.7 } else null)
                ?: entries.maxByOrNull { Ocr.similarity(it.text, place) }?.takeIf { Ocr.similarity(it.text, place) > 0.7 }
            if (entry != null) { ctx.tap(entry.center); ctx.wait(2.0); lines = ctx.readText() }
        }
        val yes = lines.firstOrNull { isYes(it) }
            ?: if (lines.any { it.text.startsWith("Moving to") }) Ocr.Line("Yes", Region(0.54, 0.53, 0.1, 0.08)) else null
        if (yes == null) {
            MacroLog.i("$place: no travel dialog (already here, or not a travel point)")
            return Outcome.NO_DIALOG
        }
        ctx.tap(yes.center)
        ctx.count("trips")
        step("travelling to $place${if (sub.isNotEmpty()) " ($sub)" else ""}")
        return if (waitForField(ctx, 30)) Outcome.TRAVELLED else Outcome.FAILED.also { MacroLog.i("the field didn't come back after the trip") }
    }

    /** The area map's title (the map the party is on), or "" if the map didn't open. */
    internal fun mapTitle(ctx: Context): String =
        AreaNav.look(ctx, readText = true) { emptyList() }.text.filter { it.center.y < 0.12 }.joinToString(" ") { it.text }.trim()
            .also { if (it.isNotEmpty()) partyMap = it }

    /**
     * Whether an area map's [title] is [location]'s map: a "(...)" after the name is left out,
     * and either name may hold the other ("Zero Point" for "Zero Point - East").
     */
    internal fun sameMap(title: String, location: String): Boolean {
        val t = Ocr.norm(title)
        val l = Ocr.norm(location.substringBefore(" ("))
        return t.isNotEmpty() && l.isNotEmpty() && (Ocr.similarity(t, l) >= 0.8 || t.contains(l) || l.contains(t))
    }
}

/**
 * Where each place is on the World Map (era, the Expand entry, the area label whose panel holds
 * it), so a trip doesn't search every map. Seeded from the pack (templates/cat_scratchbook/
 * known_places.yaml: `<place>: {era, continent, area}` or a list of those, one per era); what
 * trips learn and the teleport's map_places mode finds goes to the app's own storage
 * (files/known_places.json) and wins over the seed. One entry per place and era.
 */
object KnownPlaces {
    /**
     * [path]: the pans from the view the continent opens on (Expand → its entry) to the view where the
     * place's label is, and [spot] where the label sat there (fractions of the screen); both null until learned.
     */
    data class Entry(val era: String, val continent: String, val area: String? = null,
                     val path: List<MapSweep.Drag>? = null, val spot: Point? = null,
                     /** The longer path [path] was shortened from, tried when the short one misses. */
                     val old: List<MapSweep.Drag>? = null,
                     /** The short form of the path missed once: leave the path as it is. */
                     val noShort: Boolean = false)

    /**
     * The stored flag "its short form missed". A new name since the shift measure takes the finger's drag
     * as a hint: a flag written with the old measure is ignored, so that path gets one more try.
     */
    private const val NO_SHORT_KEY = "no_short_v2"

    private var cache: MutableMap<String, Entry>? = null

    private fun file(ctx: Context) = java.io.File(ctx.debugDir.parentFile, "known_places.json")

    private fun key(place: String, era: String) = Ocr.norm(place) + "|" + era.lowercase()

    internal fun entry(v: Any?): Entry? {
        val e = v as? Map<*, *> ?: return null
        val era = e["era"]?.toString()?.trim().orEmpty()
        val continent = e["continent"]?.toString()?.trim().orEmpty()
        if (era.isEmpty()) return null
        return Entry(era, continent, e["area"]?.toString()?.trim()?.takeIf { it.isNotEmpty() }, pathOf(e["path"]), pointOf(e["spot"]), pathOf(e["old_path"]), e[NO_SHORT_KEY] == true)
    }

    /** `[x, y]` as a point, or null. */
    private fun pointOf(v: Any?): Point? {
        val l = (v as? List<*>)?.mapNotNull { (it as? Number)?.toDouble() ?: it?.toString()?.toDoubleOrNull() } ?: return null
        return if (l.size == 2) Point(l[0], l[1]) else null
    }

    /** `[[fromX, fromY, toX, toY], ...]` as pans, or null when it isn't that. */
    internal fun pathOf(v: Any?): List<MapSweep.Drag>? {
        val rows = (v as? List<*>) ?: return null
        val out = rows.map { r ->
            val l = (r as? List<*>)?.mapNotNull { (it as? Number)?.toDouble() ?: it?.toString()?.toDoubleOrNull() } ?: return null
            if (l.size != 4) return null
            MapSweep.Drag(Point(l[0], l[1]), Point(l[2], l[3]))
        }
        return out
    }

    /** The seed's entries: `<place>: {era, continent, area}` or a list of them. */
    internal fun parseSeed(text: String): Map<String, Entry> {
        val m = LinkedHashMap<String, Entry>()
        (org.snakeyaml.engine.v2.api.Load(org.snakeyaml.engine.v2.api.LoadSettings.builder().build()).loadFromString(text) as? Map<*, *>)?.forEach { (k, v) ->
            val list = (v as? List<*>) ?: listOf(v)
            for (x in list) entry(x)?.let { m[key(k.toString(), it.era)] = it }
        }
        return m
    }

    @Synchronized
    private fun all(ctx: Context): MutableMap<String, Entry> = cache ?: LinkedHashMap<String, Entry>().also { m ->
        runCatching {
            m += parseSeed(ctx.assets.open("templates/cat_scratchbook/known_places.yaml").bufferedReader().use { it.readText() })
        }.onFailure { MacroLog.e("known places seed unreadable", it) }
        runCatching {
            val f = file(ctx)
            if (f.exists()) {
                val o = org.json.JSONObject(f.readText())
                for (k in o.keys()) {
                    val j = o.getJSONObject(k)
                    val e = Entry(j.getString("era"), j.optString("continent"), j.optString("area").takeIf { it.isNotEmpty() },
                        j.optJSONArray("path")?.let { a -> pathOf((0 until a.length()).map { i -> a.getJSONArray(i).let { r -> (0 until r.length()).map { r.getDouble(it) } } }) },
                        j.optJSONArray("spot")?.let { a -> pointOf((0 until a.length()).map { a.getDouble(it) }) },
                        j.optJSONArray("old_path")?.let { a -> pathOf((0 until a.length()).map { i -> a.getJSONArray(i).let { r -> (0 until r.length()).map { r.getDouble(it) } } }) },
                        j.optBoolean(NO_SHORT_KEY, false))
                    // files written before one entry per era: the key is the place alone
                    m[if ('|' in k) k else key(k, e.era)] = e
                }
            }
        }.onFailure { MacroLog.e("known places file unreadable", it) }
        cache = m
    }

    fun continent(ctx: Context, place: String, era: String): String? = all(ctx)[key(place, era)]?.continent?.takeIf { it.isNotEmpty() }

    /** The places known on [continent] in [era] other than [except], in the order learned. */
    fun near(ctx: Context, era: String, continent: String, except: String): List<String> =
        all(ctx).entries.filter { (k, e) -> e.era.equals(era, true) && e.continent == continent && k.substringBefore('|') != Ocr.norm(except) }
            .map { it.key.substringBefore('|') } // normalised (lower case): the label search compares normalised text

    fun area(ctx: Context, place: String, era: String): String? = all(ctx)[key(place, era)]?.area

    /** The learned pans to [place]'s label on [continent]'s map (null: none learned, or learned for another continent). */
    fun path(ctx: Context, place: String, era: String, continent: String): Entry? =
        all(ctx)[key(place, era)]?.takeIf { it.path != null && it.spot != null && it.continent.equals(continent, true) }

    /** The era and continent a map showing [labels] is, by the known places among them (see [viewOf]). */
    fun inView(ctx: Context, labels: List<String>): Entry? = viewOf(labels, all(ctx))

    /**
     * The era and continent whose known places most of [labels] are, or null when fewer than [MIN_MATCHES]
     * labels are known places or two eras/continents match equally often (the same names can be on
     * several eras' maps: that view isn't told apart). The Entry's area is not set.
     */
    internal fun viewOf(labels: List<String>, places: Map<String, Entry>): Entry? {
        val names = places.entries.map { it.key.substringBefore('|') to it.value }
        val count = HashMap<Pair<String, String>, Int>()
        for (label in labels.map { Ocr.norm(it) }.filter { it.length >= 3 }.distinct()) {
            val hits = names.filter { (n, _) -> n == label || Ocr.similarity(n, label) >= 0.85 }.map { it.second.era.lowercase() to it.second.continent }.distinct()
            for (h in hits) count[h] = (count[h] ?: 0) + 1
        }
        val ranked = count.entries.sortedByDescending { it.value }
        val best = ranked.firstOrNull() ?: return null
        if (best.value < MIN_MATCHES || (ranked.size > 1 && ranked[1].value == best.value)) return null
        return Entry(places.values.first { it.era.equals(best.key.first, true) }.era, best.key.second)
    }

    private const val MIN_MATCHES = 3

    @Synchronized
    fun learn(ctx: Context, place: String, era: String, continent: String, area: String? = null, quiet: Boolean = false) {
        val m = all(ctx)
        val k = key(place, era)
        val old = m[k]
        // a path is only good for the continent it was learned on
        val e = Entry(era, continent, area ?: old?.area, old?.path.takeIf { old?.continent == continent }, old?.spot.takeIf { old?.continent == continent },
            old?.old.takeIf { old?.continent == continent }, old?.noShort == true && old.continent == continent)
        if (m[k] == e) return
        m[k] = e
        save(ctx, m)
        if (!quiet) MacroLog.i("learned: $place is on $continent ($era)" + (e.area?.let { ", in $it" } ?: ""))
    }

    /** Remember the pans from the opened [continent] to [place]'s label and where it sat ([spot]). */
    @Synchronized
    fun learnPath(ctx: Context, place: String, era: String, continent: String, path: List<MapSweep.Drag>, spot: Point, area: String? = null, quiet: Boolean = false,
                  old: List<MapSweep.Drag>? = null, noShort: Boolean = false) {
        val m = all(ctx)
        val k = key(place, era)
        val e = Entry(era, continent, area ?: m[k]?.area, path, spot, old, noShort)
        if (m[k] == e) return
        m[k] = e
        save(ctx, m)
        if (!quiet) MacroLog.i("learned the fixed path to $place on $continent ($era): ${path.size} pans")
    }

    private fun save(ctx: Context, m: Map<String, Entry>) {
        val o = org.json.JSONObject()
        m.forEach { (k, e) ->
            o.put(k, org.json.JSONObject().put("era", e.era).put("continent", e.continent).also { j ->
                e.area?.let { j.put("area", it) }
                e.path?.let { p -> j.put("path", org.json.JSONArray(p.map { d -> org.json.JSONArray(listOf(d.from.x, d.from.y, d.to.x, d.to.y)) })) }
                e.spot?.let { j.put("spot", org.json.JSONArray(listOf(it.x, it.y))) }
                e.old?.let { p -> j.put("old_path", org.json.JSONArray(p.map { d -> org.json.JSONArray(listOf(d.from.x, d.from.y, d.to.x, d.to.y)) })) }
                if (e.noShort) j.put(NO_SHORT_KEY, true)
            })
        }
        runCatching { file(ctx).writeText(o.toString(1)) }.onFailure { MacroLog.e("could not save known places", it) }
    }
}
