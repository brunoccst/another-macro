package anothermacro.logic

import macroforge.*
import macroforge.logic.MapLocate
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
        "???" to Point(0.378, 0.15), "Hollow" to Point(0.46, 0.135))
    internal val EXPAND = Point(0.844, 0.935)
    /**
     * The "continent" of a map with no Expand entry: its fixed paths start at the top-left corner, where
     * the view is dragged to first ([openEntry]).
     */
    internal const val CORNER = "top-left corner"

    /** Open the view a fixed path on [name] starts from: the Expand entry, or the map's top-left corner ([CORNER]). */
    internal fun openEntry(ctx: Context, name: String): Boolean {
        if (name != CORNER) return openContinent(ctx, name)
        val view = MapView(ctx)
        var seen = view.read()
        for ((dx, dy) in listOf(minOf(0.6, MAP_SAFE.width * 0.8) to 0.0, 0.0 to minOf(0.4, MAP_SAFE.height * 0.8)))
            for (i in 0 until 40) {
                if (!MapSweep.pan(view, dx, dy, seen, MAP_SAFE) { MacroLog.i(it) }) break
                seen = view.read()
            }
        return true
    }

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
        if (KnownPlaces.locked(ctx, place, trip.era))
            return "$where: not unlocked yet, way not checked (once unlocked, run teleport in mode map_places)"
        if (!waitForField(ctx, 20)) return "not on the field"
        if (!openWorldMap(ctx, trip.era)) return "the world map didn't open"
        val known = trip.continent ?: continentFor(ctx, trip.place, trip.era)
        if (known != null) {
            MacroLog.i("$place: on $known")
            // the era tab can open on that continent already: one look before Expand
            labelInView(ctx, place)?.let { return settle(ctx, trip, goVia(ctx, it, place, sub), place, where, "", hopped) }
            // the view located by its labels pans straight to the place: no Expand, no stored path
            seek(ctx, trip, known, place, sub, region, 2)?.let { return settle(ctx, trip, it, place, where, "", hopped) }
            var opened = openEntry(ctx, known)
            if (!opened) {
                // the era tab tap may not have switched the tab (the map was still opening): again
                MacroLog.i("no '$known' in the Expand list: the ${trip.era} tab again")
                closeExpand(ctx)
                tapEra(ctx, trip.era)
                labelInView(ctx, place)?.let { return settle(ctx, trip, goVia(ctx, it, place, sub), place, where, "", hopped) }
                opened = openEntry(ctx, known)
            }
            if (opened) {
                seek(ctx, trip, known, place, sub, region, 1)?.let { return settle(ctx, trip, it, place, where, "", hopped) }
                // else the fixed path: the pans learned for this label, no searching
                val target = region ?: place
                var why = "no fixed path to $target yet"
                // a stored path starts from the view the continent opens on by itself: not from one around the party
                var fromDefault = atDefaultView(ctx, trip.era, known)
                if (KnownPlaces.path(ctx, target, trip.era, known) != null && fromDefault) {
                    step("going to $target by its fixed path")
                    followPath(ctx, trip.era, known, place, sub, region)?.let { return settle(ctx, trip, it, place, where, "", hopped) }
                    why = "the fixed path to $target didn't reach its label"
                    MacroLog.i("$place: $why; searching ($known opened again)")
                    openEntry(ctx, known)
                    fromDefault = atDefaultView(ctx, trip.era, known)
                }
                step("looking for $place on $known")
                searchAndGo(ctx, place, sub, region, Rec(trip.era, known, fromDefault))?.let {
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
            searchAndGo(ctx, place, sub, region, Rec(trip.era, name, atDefaultView(ctx, trip.era, name)))?.let {
                KnownPlaces.learn(ctx, place, trip.era, name)
                return settle(ctx, trip, it, place, where, SEARCHED + "$why; found on $name, remembered)", hopped)
            }
        }
        closeMap(ctx)
        return "couldn't find $place on the world map (not unlocked yet?)"
    }

    /**
     * Locate the view by the labels known on [continent] and pan straight to [place] (or its
     * [region]'s label), then travel: the outcome, or null when that didn't work.
     */
    private fun seek(ctx: Context, trip: Trip, continent: String, place: String, sub: String, region: String?, minNames: Int): Outcome? {
        val target = KnownPlaces.map(ctx, region ?: place, trip.era) ?: return null
        val labels = KnownPlaces.labels(ctx, trip.era, continent)
        step("going to ${region ?: place} from where the view is")
        fun there(lines: List<Ocr.Line>) =
            if (region == null) lines.any { it.center.y > 0.12 && isPlace(it, place) && !nearButtons(it.center) }
            // an island at the map's edge stays by the side buttons however far the view is panned: only Expand's corner is out
            else regionLabel(lines, region)?.takeIf { !(it.center.x > 0.7 && it.center.y > 0.75) } != null
        val view = MapView(ctx)
        val wrapped = MapLocate.Tracked(object : MapSweep.View by view {
            override fun read() = withWrapped(view.read())
        }, labels, minNames, log = { MacroLog.i(it) })
        MapLocate.approach(wrapped, labels, target, safe = MAP_SAFE, minNames = minNames, log = { MacroLog.i(it) }) { l -> Unit.takeIf { there(l) } }
            ?: return null.also { MacroLog.i("${region ?: place}: not reached by the view's labels") }
        wrapped.startOffset?.let { from ->
            val needed = MapLocate.pans(from, target)
            if (wrapped.drags > maxOf(needed, 1)) {
                MacroLog.i("world map: ${wrapped.drags} drags to ${region ?: place} where $needed are enough")
                Trail.fallback(ctx, "World Map trip took more drags than needed", mapOf("place" to place, "drags" to wrapped.drags, "needed" to needed))
            }
        }
        return reach(ctx, null, place, sub, region) { noteSpot(ctx, trip.era, continent, region ?: place, it) }
    }

    /** Remember where [name]'s label sits on the map, told by the other labels in view ([at] = its spot on screen). */
    private fun noteSpot(ctx: Context, era: String, continent: String, name: String, at: Point) {
        if (KnownPlaces.map(ctx, name, era) != null) return
        val others = KnownPlaces.labels(ctx, era, continent).filter { Ocr.norm(it.name) != Ocr.norm(name) }
        val fix = MapLocate.locate(withWrapped(ctx.readText()), others) ?: return
        KnownPlaces.learnMap(ctx, name, era, continent, Point(at.x - fix.offset.x, at.y - fix.offset.y))
    }

    /**
     * Whether the view is the one [continent] opens on by itself (a stored path is only good from
     * there). A view with no known labels counts only on a map with none to tell it by.
     */
    private fun atDefaultView(ctx: Context, era: String, continent: String): Boolean {
        val labels = KnownPlaces.labels(ctx, era, continent)
        if (labels.isEmpty()) return true
        val fix = MapLocate.locate(withWrapped(ctx.readText()), labels, minNames = 1) ?: return false
        return Math.abs(fix.offset.x) <= MapLocate.TOLERANCE && Math.abs(fix.offset.y) <= MapLocate.TOLERANCE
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
    internal fun tapEra(ctx: Context, era: String): Boolean {
        // the marker over the tab says it is open even when the view looks the same (Hollow has none read)
        val marker: (() -> Boolean?)? = if (era == "Hollow") null else ({ tabSelected(ctx, ERA[era]?.x ?: ERA.getValue("???").x) })
        val port = EraTabs.WorldMapPort(ctx, era, selected = marker, orMoved = true, tapTab = {
            ctx.tap(ERA.getValue(era)); ctx.wait(2.0)
        }, openEra = { other ->
            // from a view with no continent to hop through (the "???" map), another era's tab opens first
            ctx.tap(ERA.getValue(other)); ctx.wait(2.0)
            sayNo(ctx)
            tabSelected(ctx, ERA.getValue(other).x) == true
        }, taken = {
            // a label under the tab took the tap: No to the trip it offers, and move it off the tab
            sayNo(ctx).also {
                if (it) {
                    MacroLog.i("the $era tab tap opened a trip prompt: No, then the map moved off the tab")
                    moveOffTabs(ctx)
                }
            }
        }, alreadyOnEra = {
            KnownPlaces.inView(ctx, ctx.readText().filter { placeLike(it) }.map { it.text })?.takeIf { it.era.equals(era, true) }
                ?.also { MacroLog.i("the $era tab is open already (the labels in view are on ${it.continent})") } != null
        })
        return EraTabs.switch(port, era)
    }

    /** Drag the map so a label under the era tabs leaves them: down, else (at the edge) to a side. */
    private fun moveOffTabs(ctx: Context) {
        val view = MapView(ctx)
        val seen = view.read()
        for ((dx, dy) in listOf(0.0 to 0.25, 0.3 to 0.0, -0.3 to 0.0))
            if (MapSweep.pan(view, dx, dy, seen, MAP_SAFE) { MacroLog.i(it) }) return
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
            val finger = Point(to.x - from.x, to.y - from.y)
            last = if (change >= MAP_MOVED) MapLocate.plausible(runCatching { ViewShift.measure(before, after, MAP_SAFE, finger) }.getOrNull(), finger) else null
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
    internal class Rec(val era: String, val continent: String, val fromDefault: Boolean)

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
                openEntry(ctx, continent)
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

    /** Look through the map, nearest parts first, for [place]'s label; tap it and confirm the trip. */
    internal fun searchAndGo(ctx: Context, place: String, sub: String, region: String? = null, record: Rec? = null): Outcome? {
        var went: Outcome? = null
        val rec = MapSweep.Recording(MapView(ctx))
        // once known labels are in view the place's stored spot is gone to straight
        val at = record?.let { KnownPlaces.map(ctx, region ?: place, it.era) }
        val labels = record?.let { KnownPlaces.labels(ctx, it.era, it.continent) } ?: emptyList()
        val view = MapLocate.Tracked(object : MapSweep.View by rec {
            override fun read() = withWrapped(rec.read())
        }, labels, log = { MacroLog.i(it) })
        var straight = false
        MapSweep.explore(view, MAP_SAFE, log = { MacroLog.i(it) }) { first ->
            var read = first
            var inPanel = false
            MacroLog.i("map labels: " + read.filter { it.center.y > 0.12 }.joinToString { it.text }.take(300))
            fun placeLabel() = withWrapped(read).firstOrNull { it.center.y > 0.12 && isPlace(it, place) }
            var label = placeLabel()
            val from = view.offset
            if (label == null && !straight && at != null && from != null && (region == null || regionLabel(read, region) == null)) {
                straight = true
                MapLocate.approach(view, labels, at, safe = MAP_SAFE, log = { MacroLog.i(it) }, start = from) { l ->
                    Unit.takeIf { l.any { it.center.y > 0.12 && isPlace(it, place) } || (region != null && regionLabel(l, region) != null) }
                }
                read = ctx.readText()
                label = placeLabel()
            }
            if (label == null && region != null) {
                // an area (an island) is one label on the map: it opens a panel or mini map of its places
                val island = regionLabel(read, region)
                if (island != null) {
                    // the fixed path to the island's label, for the next trip
                    record?.let {
                        if (it.fromDefault) KnownPlaces.learnPath(ctx, region, it.era, it.continent, netPath(rec), island.center)
                        noteSpot(ctx, it.era, it.continent, region, island.center)
                    }
                    MacroLog.i("opening $region")
                    ctx.tap(island.center); ctx.wait(2.0)
                    read = ctx.readText()
                    label = placeLabel()
                    inPanel = true
                    panelOpen = true
                    if (label == null) { MacroLog.i("$place not in the $region panel: ${read.joinToString { it.text }.take(200)}"); ctx.tap(PANEL_CLOSE); ctx.wait(1.5); panelOpen = false; inPanel = false }
                }
            }
            if (label == null) return@explore false
            if (needsDrag(label.center, inPanel)) {
                // too close to Expand / the era icons / the side buttons: drag it to the middle first
                // (the drag starts in the safe area beside the labels, never on this label: the map moves wherever it starts)
                val map = rec
                for (attempt in 0 until 2) {
                    val dx = (0.45 - label!!.center.x).coerceIn(-0.7, 0.7)
                    val dy = (0.55 - label.center.y).coerceIn(-0.45, 0.45)
                    MapSweep.pan(map, dx, dy, read, MAP_SAFE) { MacroLog.i(it) }
                    read = ctx.readText()
                    label = placeLabel() ?: return@explore false
                    if (!nearButtons(label.center)) break
                }
                if (nearButtons(label!!.center)) { MacroLog.i("$place: the label stays near the map's buttons"); return@explore false }
            }
            if (!inPanel) record?.let {
                if (it.fromDefault) KnownPlaces.learnPath(ctx, place, it.era, it.continent, netPath(rec), label!!.center, region)
                noteSpot(ctx, it.era, it.continent, place, label!!.center)
            }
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

    /** A place label read while sweeping: how often, and the pans to the first view it sat clear of the buttons in. */
    private class Seen(val name: String) {
        var count = 0
        var short: List<MapSweep.Drag>? = null
        var full: List<MapSweep.Drag>? = null
        var spot: Point? = null
    }

    /** A place as mapped: [path] and [spot] only when replaying the path showed the label again. */
    internal data class Mapped(val name: String, val path: List<MapSweep.Drag>?, val spot: Point?, val area: String? = null, val noShort: Boolean = false)

    /** The key a label is collected under: the spelling already known, when the read only differs by a swapped letter. */
    internal fun canonical(text: String, known: Collection<String>): String {
        val n = Ocr.norm(text)
        return known.firstOrNull { it == n } ?: known.firstOrNull { MapSweep.looseSimilarity(it, n) >= 0.9 } ?: n
    }

    /** [m] as a line for known_places.yaml. */
    internal fun seedLine(m: Mapped, era: String, continent: String): String {
        fun num(d: Double) = "%.3f".format(java.util.Locale.ROOT, d)
        fun q(t: String) = "\"" + t.replace("\\", "").replace("\"", "'") + "\""
        val parts = mutableListOf("era: ${q(era)}", "continent: ${q(continent)}")
        m.area?.let { parts += "area: ${q(it)}" }
        m.path?.let { p -> parts += "path: [" + p.joinToString(", ") { "[${num(it.from.x)}, ${num(it.from.y)}, ${num(it.to.x)}, ${num(it.to.y)}]" } + "]" }
        m.spot?.let { parts += "spot: [${num(it.x)}, ${num(it.y)}]" }
        return "${q(m.name)}: {${parts.joinToString(", ")}}"
    }

    /**
     * Mode map_places: for each era tab (the option `map_era` for one), each entry of its Expand list
     * (the option `continent` for one): a full sweep, then every path is replayed from the freshly
     * opened continent, and an island's panel is opened for the places in it. Each map is saved as it
     * is done: into [KnownPlaces], and as known_places.yaml lines in the saved list "Map: <era> / <entry>".
     * No label of a place is tapped (only island labels, which open a panel). The stop reason sums it up.
     */
    fun mapPlaces(ctx: Context): String {
        if (!waitForField(ctx, 20)) return "not on the field"
        val onlyEra = ctx.params["map_era"]?.trim().orEmpty().takeIf { it.isNotEmpty() && !it.equals("all", true) }
        val onlyEntry = ctx.params["continent"]?.trim().orEmpty()
        val eras = ERA.keys.filter { onlyEra == null || it.equals(onlyEra, true) }
        if (eras.isEmpty()) return "failed: no era tab '$onlyEra'"
        var maps = 0
        var places = 0
        var fixed = 0
        val skipped = ArrayList<String>()
        if (!openWorldMap(ctx, eras.first())) return "the world map didn't open"
        for (era in eras) {
            step("opening the $era tab")
            if (!openEraTab(ctx, era)) { skipped += "$era (tab didn't open)"; continue }
            val entries = expandEntries(ctx).filter { onlyEntry.isEmpty() || Ocr.similarity(it, onlyEntry) >= 0.8 }
            MacroLog.i("map_places: $era: ${entries.joinToString().ifEmpty { "no Expand entries" }}")
            if (entries.isEmpty() && onlyEntry.isNotEmpty()) { skipped += "$era (no $onlyEntry)"; continue }
            // a map with no Expand entry is mapped from its top-left corner
            for (name in entries.ifEmpty { listOf(CORNER) }) {
                if (!openEntry(ctx, name)) { skipped += "$era / $name (not opened)"; continue }
                val mapped = mapOneMap(ctx, era, name)
                maps++; places += mapped.size; fixed += mapped.count { it.path != null || it.area != null }
            }
        }
        closeMap(ctx)
        return "mapped $places places on $maps maps, $fixed with a checked way" +
            (if (skipped.isEmpty()) "" else "; skipped: ${skipped.joinToString()}") + " (saved lists \"Map: ...\")"
    }

    /** [era]'s tab open and confirmed; false leaves the map on another era, which must not be swept as this one. */
    private fun openEraTab(ctx: Context, era: String): Boolean {
        // Hollow only shows once unlocked; its label can read with the "new" mark in front ("OHollow")
        if (era == "Hollow" && ctx.readText().none { it.center.y < 0.28 && "hollow" in Ocr.norm(it.text) }) return false
        return tapEra(ctx, era) || tabSelected(ctx, ERA.getValue(era).x) == true
    }

    /** Every entry of the Expand list, scrolled both ways when it is longer than the screen. The list is closed again. */
    private fun expandEntries(ctx: Context): List<String> {
        fun entries() = ctx.readText().filter { it.center.y > 0.12 && isExpandEntry(it.text) }.map { it.text }
        fun tapExpand() {
            val expand = ctx.readText().firstOrNull { Ocr.norm(it.text) == "expand" && it.center.y > 0.75 }
            ctx.tap(expand?.center ?: EXPAND); ctx.wait(2.0)
        }
        tapExpand()
        var first = entries()
        if (first.isEmpty()) { tapExpand(); first = entries() }
        val all = LinkedHashSet(first)
        if (all.isNotEmpty()) for (to in listOf(0.7, 0.3, 0.3)) {
            ctx.drag(Point(0.5, 1.0 - to), Point(0.5, to), 500); ctx.wait(1.0)
            all += entries()
        }
        closeExpand(ctx)
        return all.toList()
    }

    /**
     * For a label that only sat by the map's buttons: sweep from the opened view until it shows, drag it to
     * the middle, and take the pans and the spot from there into [s].
     */
    private fun findClear(ctx: Context, era: String, name: String, label: String, k: String, known: List<String>, s: Seen) {
        step("mapping $era / $label: moving ${s.name} clear of the buttons")
        if (!openEntry(ctx, name)) return
        val rec = MapSweep.Recording(MapView(ctx))
        sweep(ctx, rec) { first ->
            var read = first
            fun line() = withWrapped(read).firstOrNull { placeLike(it) && canonical(it.text, known) == k }
            var found = line() ?: return@sweep false
            for (attempt in 0 until 2) {
                if (!nearButtons(found.center)) break
                MapSweep.pan(rec, (0.45 - found.center.x).coerceIn(-0.7, 0.7), (0.55 - found.center.y).coerceIn(-0.45, 0.45), read, MAP_SAFE) { MacroLog.i(it) }
                read = ctx.readText()
                found = line() ?: return@sweep false
            }
            if (!nearButtons(found.center)) { s.short = netPath(rec); s.full = rec.drags.toList(); s.spot = found.center }
            true
        }
    }

    /** Sweep the map shown (the freshly opened entry [name]), check the paths, open the islands, save. */
    private fun mapOneMap(ctx: Context, era: String, name: String): List<Mapped> {
        val label = name
        step("mapping $era / $label: sweeping")
        val known = KnownPlaces.names(ctx, era)
        val seen = LinkedHashMap<String, Seen>()
        val rec = MapSweep.Recording(MapView(ctx))
        sweep(ctx, rec) { read ->
            for (l in withWrapped(read).filter { placeLike(it) }.distinctBy { canonical(it.text, known) }) {
                val s = seen.getOrPut(canonical(l.text, known)) { Seen(l.text.trim()) }
                s.count++
                if (s.spot == null && !nearButtons(l.center)) { s.short = netPath(rec); s.full = rec.drags.toList(); s.spot = l.center }
            }
            false
        }
        // a known place (or one read twice) that never sat clear of the buttons: find it and drag it to the middle
        for ((k, s) in seen) if (s.spot == null && (s.count >= 2 || k in known)) findClear(ctx, era, name, label, k, known, s)
        // a wrapped label is also read as its two halves: keep the joined one
        fun half(k: String) = seen.keys.any { it != k && it.length > k.length && it.contains(k) && k !in known }
        val labels = seen.filterKeys { !half(it) }

        // a path is only kept when the label shows again after it, from the freshly opened entry
        val checked = HashMap<String, Pair<List<MapSweep.Drag>, Point>>()
        val long = HashSet<String>()
        for (round in 0..1) {
            val left = labels.filter { (k, s) -> k !in checked && s.spot != null && (round == 0 || s.full != s.short) }
            val groups = left.entries.groupBy { if (round == 0) it.value.short!! else it.value.full!! }
            for ((path, group) in groups) {
                if (group.all { it.key in checked }) continue
                step("mapping $era / $label: checking the way to ${group.first().value.name}")
                if (!openEntry(ctx, name)) break
                MapSweep.replay(MapView(ctx), path)
                val view = withWrapped(ctx.readText()).filter { placeLike(it) && !nearButtons(it.center) }
                // every label still unchecked that shows here takes this path: one replay checks several
                for ((k, s) in labels) if (k !in checked && s.spot != null) {
                    val line = view.firstOrNull { canonical(it.text, listOf(k)) == k } ?: continue
                    checked[k] = path to line.center
                    if (round == 1) long += k
                }
            }
        }
        // an unknown label read once that the check didn't show again is a misread
        val mapped = labels.filter { (k, s) -> s.count >= 2 || k in checked || k in known }.map { (k, s) ->
            Mapped(s.name, checked[k]?.first, checked[k]?.second, noShort = k in long)
        }.toMutableList()
        val dropped = labels.filter { (k, s) -> s.count < 2 && k !in checked && k !in known }.values.map { it.name }
        if (dropped.isNotEmpty()) MacroLog.i("read once, not kept: ${dropped.joinToString(" | ")}")

        for (island in mapped.toList()) {
            val region = REGIONS.keys.firstOrNull { Ocr.similarity(it, island.name) >= 0.8 } ?: continue
            val path = island.path ?: continue
            step("mapping $era / $label: the places in $region")
            if (!openEntry(ctx, name)) break
            MapSweep.replay(MapView(ctx), path)
            val before = withWrapped(ctx.readText())
            val line = regionLabel(before, region) ?: continue
            ctx.tap(line.center); ctx.wait(2.0)
            if (sayNo(ctx)) continue
            val old = before.map { Ocr.norm(it.text) }.toSet()
            val inside = withWrapped(ctx.readText()).filter { placeLike(it) && Ocr.norm(it.text) !in old }
                .map { canonical(it.text, known) to it.text.trim() }.distinctBy { it.first }
            MacroLog.i("$region: ${inside.joinToString(" | ") { it.second }.ifEmpty { "no panel places read" }}")
            for ((_, place) in inside.filter { (k, _) -> inside.none { (o, _) -> o != k && o.contains(k) && k !in known } })
                mapped += Mapped(place, null, null, area = region)
            ctx.tap(PANEL_CLOSE); ctx.wait(1.5)
        }

        for (m in mapped) {
            KnownPlaces.learn(ctx, m.name, era, name, m.area, quiet = true)
            if (m.path != null && m.spot != null)
                KnownPlaces.learnPath(ctx, m.name, era, name, m.path, m.spot, quiet = true, noShort = m.noShort)
        }
        val title = "Map: $era / $label"
        SavedLists.put(ctx.store, title, mapped.map { SavedLists.Item(seedLine(it, era, name), null) })
        MacroLog.i("MAPPED $era / $label: ${mapped.joinToString(" | ") { it.name + if (it.path == null && it.area == null) " (no checked way)" else "" }}")
        return mapped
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
     * The entry of a panel of destinations to tap: the one that names [sub] (an entry can carry the place's
     * name in front: "<place> - <sub>"), else the one that reads like [sub], else like [place].
     */
    internal fun destinationEntry(entries: List<Ocr.Line>, sub: String, place: String): Ocr.Line? {
        fun best(want: String) = entries.maxByOrNull { Ocr.similarity(it.text, want) }?.takeIf { Ocr.similarity(it.text, want) > 0.7 }
        val named = Ocr.norm(sub).takeIf { it.isNotEmpty() }?.let { want ->
            entries.filter { " ${Ocr.norm(it.text)}".endsWith(" $want") }.minByOrNull { it.text.length }
        }
        return named ?: (if (sub.isNotEmpty()) best(sub) else null) ?: best(place)
    }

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
            val entry = destinationEntry(entries, sub, place)
            if (entry != null) { ctx.tap(entry.center); ctx.wait(2.0); lines = ctx.readText() }
        }
        val yes = lines.firstOrNull { isYes(it) }
            ?: if (lines.any { it.text.startsWith("Moving to") }) Ocr.Line("Yes", Region(0.54, 0.53, 0.1, 0.08)) else null
        if (yes == null) {
            MacroLog.i("$place: no travel dialog (already here, or not a travel point)")
            return Outcome.NO_DIALOG
        }
        // only the box's own words: the map behind it has labels of its own
        val asked = lines.filter { it.center.x in 0.2..0.8 && it.center.y in 0.25..0.75 }.joinToString(" ") { it.text }
        if (Price.refuses(asked)) {
            lines.firstOrNull { Ocr.norm(it.text) == "no" }?.let { ctx.tap(it.center) }
            ctx.stop("safety stop: the trip to $place asks for a cost, answered No: '${asked.take(120)}'")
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
                     val noShort: Boolean = false,
                     /** `unlocked: false`: a place of the game this account doesn't have yet; its way was never checked. */
                     val locked: Boolean = false,
                     /** Where the label sits on the map, seen from the view the continent opens on ([MapLocate]). */
                     val map: Point? = null)

    /**
     * The stored flag "its short form missed". A new name since the shift measure takes the finger's drag
     * as a hint: a flag written with the old measure is ignored, so that path gets one more try.
     */
    private const val NO_SHORT_KEY = "no_short_v2"

    /**
     * The version of the learned entries in the phone's file. Paths saved before it could be measured
     * from a view around the party, so they are not read.
     */
    private const val VERSION = 2

    private var cache: MutableMap<String, Entry>? = null

    private fun file(ctx: Context) = java.io.File(ctx.debugDir.parentFile, "known_places.json")

    private fun key(place: String, era: String) = Ocr.norm(place) + "|" + era.lowercase()

    internal fun entry(v: Any?): Entry? {
        val e = v as? Map<*, *> ?: return null
        val era = e["era"]?.toString()?.trim().orEmpty()
        val continent = e["continent"]?.toString()?.trim().orEmpty()
        if (era.isEmpty()) return null
        return Entry(era, continent, e["area"]?.toString()?.trim()?.takeIf { it.isNotEmpty() }, pathOf(e["path"]), pointOf(e["spot"]), pathOf(e["old_path"]), e[NO_SHORT_KEY] == true,
            e["unlocked"] == false, pointOf(e["map"]))
    }

    /** `[x, y]` as a point, or null. */
    internal fun pointOf(v: Any?): Point? {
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
                    var e = Entry(j.getString("era"), j.optString("continent"), j.optString("area").takeIf { it.isNotEmpty() },
                        j.optJSONArray("path")?.let { a -> pathOf((0 until a.length()).map { i -> a.getJSONArray(i).let { r -> (0 until r.length()).map { r.getDouble(it) } } }) },
                        j.optJSONArray("spot")?.let { a -> pointOf((0 until a.length()).map { a.getDouble(it) }) },
                        j.optJSONArray("old_path")?.let { a -> pathOf((0 until a.length()).map { i -> a.getJSONArray(i).let { r -> (0 until r.length()).map { r.getDouble(it) } } }) },
                        j.optBoolean(NO_SHORT_KEY, false),
                        map = j.optJSONArray("map")?.let { a -> pointOf((0 until a.length()).map { a.getDouble(it) }) })
                    // files written before one entry per era: the key is the place alone
                    val at = if ('|' in k) k else key(k, e.era)
                    val seed = m[at]?.takeIf { it.continent == e.continent }
                    if (j.optInt("v") < VERSION) e = e.copy(path = seed?.path, spot = seed?.spot, old = null, noShort = false)
                    if (e.map == null) e = e.copy(map = seed?.map)
                    m[at] = e
                }
            }
        }.onFailure { MacroLog.e("known places file unreadable", it) }
        cache = m
    }

    fun continent(ctx: Context, place: String, era: String): String? = all(ctx)[key(place, era)]?.continent?.takeIf { it.isNotEmpty() }

    /** The places known on [continent] in [era] other than [except], in the order learned. */
    fun near(ctx: Context, era: String, continent: String, except: String): List<String> =
        all(ctx).entries.filter { (k, e) -> !e.locked && e.era.equals(era, true) && e.continent == continent && k.substringBefore('|') != Ocr.norm(except) }
            .map { it.key.substringBefore('|') } // normalised (lower case): the label search compares normalised text

    fun area(ctx: Context, place: String, era: String): String? = all(ctx)[key(place, era)]?.area

    fun map(ctx: Context, place: String, era: String): Point? = all(ctx)[key(place, era)]?.map

    /** The continents of [era] with a map spot known. */
    fun continents(ctx: Context, era: String): List<String> =
        all(ctx).values.filter { it.era.equals(era, true) && it.map != null }.map { it.continent }.distinct()

    /** The places of [continent] in [era] whose map spot is known, to locate a view by. */
    fun labels(ctx: Context, era: String, continent: String): List<MapLocate.Known> =
        all(ctx).entries.filter { it.value.era.equals(era, true) && it.value.continent.equals(continent, true) }
            .mapNotNull { (k, e) -> e.map?.let { MapLocate.Known(k.substringBefore('|'), it) } }

    /** Remember where [place]'s label sits on [continent]'s map; a spot already known stays. */
    @Synchronized
    fun learnMap(ctx: Context, place: String, era: String, continent: String, at: Point) {
        val m = all(ctx)
        val k = key(place, era)
        val old = m[k]
        if (old?.map != null) return
        m[k] = old?.takeIf { it.continent == continent }?.copy(map = at) ?: Entry(era, continent, old?.area, map = at)
        save(ctx, m)
        MacroLog.i("learned where $place is on the $continent ($era) map")
    }

    fun locked(ctx: Context, place: String, era: String): Boolean = all(ctx)[key(place, era)]?.locked == true

    /** The names (normalised) of the places known on [era]'s maps. */
    fun names(ctx: Context, era: String): List<String> =
        all(ctx).entries.filter { it.value.era.equals(era, true) }.map { it.key.substringBefore('|') }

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
            old?.old.takeIf { old?.continent == continent }, old?.noShort == true && old.continent == continent,
            map = old?.map.takeIf { old?.continent == continent })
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
        val e = Entry(era, continent, area ?: m[k]?.area, path, spot, old, noShort,
            map = m[k]?.takeIf { it.continent == continent }?.map)
        if (m[k] == e) return
        m[k] = e
        save(ctx, m)
        if (!quiet) MacroLog.i("learned the fixed path to $place on $continent ($era): ${path.size} pans")
    }

    private fun save(ctx: Context, m: Map<String, Entry>) {
        val o = org.json.JSONObject()
        // a locked mark stays the pack's: a later pack that unlocks the place must win
        m.filterValues { !it.locked }.forEach { (k, e) ->
            o.put(k, org.json.JSONObject().put("era", e.era).put("continent", e.continent).put("v", VERSION).also { j ->
                e.map?.let { j.put("map", org.json.JSONArray(listOf(it.x, it.y))) }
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
