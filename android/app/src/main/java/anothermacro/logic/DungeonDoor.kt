package anothermacro.logic

import macroforge.*
import macroforge.logic.MapLocate
import macroforge.logic.MapSweep
import macroforge.logic.ViewShift
import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings

/**
 * The way into every dungeon macro's run (AnotherDungeon.kt, PhantomCrystal.kt): the basic macro
 * `dungeon-door`, run with [via]. It ends with the dungeon's panel open on the Another Dungeon map.
 *
 * With the `go_to_door` option on (the default, and when a macro doesn't declare it) a run
 * started anywhere on the field gets to the door by itself: the basic macro teleport to the Spacetime
 * Rift ("???" tab, Illusion World; Teleport.kt), then a walk left from the arrival point until the
 * door's "!" shows near the middle. Off: the run must start next to the door. Then the door map:
 * the era tab ([EraTabs]), the continent and the area label when the dungeon's entry in the stored
 * door list ([KnownDoors]) says so, then the dungeon's own label. A label that isn't in the clear is
 * brought there by a pan straight to its map spot ([KnownPlaces], else the stored door's `map`, learned
 * when the label was found) or by the pan stored for it; only a label not found that way is searched for,
 * nearest parts first, and the stop reason ([SEARCHED]) and the run outcome say so. The places: docs/knowledge-base/dungeons/README.md.
 */
object DungeonDoor {
    /** The basic macro that runs [go]. */
    const val MACRO = "dungeon-door"

    /** The option every dungeon macro declares (default true). */
    const val OPTION = "go_to_door"

    /** The stop reason when the panel is open: `at <dungeon>'s door panel`. */
    const val ARRIVED = "at "
    private const val PANEL = "'s door panel"
    /** How the stop reason ends when the label had to be searched for. */
    const val SEARCHED = " (searched: "
    /** The stop reason when the "???" tab glows (a White Key is held) and the check is on. */
    const val HELD = "white key held"

    private const val BUBBLE = "field_interact_bubble"
    /** A "!" higher than this is over an NPC's head, not the door. */
    private const val DOOR_MIN_Y = 0.13
    private const val RIFT_STEP_MS = 350L
    /** A label of symbols higher than this is the era tab of the same name. */
    private const val SYMBOL_MIN_Y = 0.3
    /** How alike a line and another dungeon's label must read to be taken for that one. */
    private const val OTHER_LABEL = 0.85
    /** Drags toward a partly read label in one map search. */
    private const val MAX_CHASES = 3
    /** How long after a closed map the door's "!" may take to show. */
    private const val BUBBLE_MS = 4000L
    /** How high the middle of the door map's era tabs sits (the "???" tab has its own point). */
    private const val DOOR_TAB_Y = 0.23

    /**
     * One dungeon's door: [era] = the door map's era tab, [continent] = the Expand entry (null: the
     * tab's own view), [area] = the label whose map holds the dungeon, [label] = the dungeon's label when
     * it isn't its name, [maxX] = how far right the label may sit, [pan] = the pan that brings the label into the clear.
     */
    data class Door(val dungeon: String, val era: String, val continent: String? = null, val area: String? = null,
                    val label: String? = null, val maxX: Double? = null, val pan: List<MapSweep.Drag>? = null,
                    val unchecked: Boolean = false, val icon: String? = null, val locked: Boolean = false,
                    /** Behind an [icon] only: "Hard" or "Very Hard", set on the icon's switch (null: as it is). */
                    val difficulty: String? = null,
                    /** Where the label (the [area]'s, where there is one) sits on [mapContinent]'s map (null: not known yet). */
                    val map: Point? = null, val mapContinent: String? = null) {
        /** The options of the macro: the entries after `era` are only read when the stored list lacks the dungeon. */
        fun params(goToDoor: Boolean, whiteKeyCheck: Boolean) = mapOf(
            "mode" to "travel", "dungeon" to dungeon, OPTION to "$goToDoor", "white_key_check" to "$whiteKeyCheck",
            "era" to era, "continent" to (continent ?: ""), "area" to (area ?: ""), "label" to (label ?: ""),
            "difficulty" to (difficulty ?: ""))
    }

    /** What [via] got: the macro's stop reason, read. */
    class Via(val reason: String) {
        val ok get() = reason.startsWith(ARRIVED)
        val held get() = reason == HELD
        /** The search note ("door map searched for ..."), or null when every label was where it was stored. */
        val searched: String? get() = if (ok && SEARCHED in reason) reason.substringAfter(SEARCHED).removeSuffix(")") else null
        /** The dungeon's label wasn't on the map (the stop reason names the dungeon: "<dungeon> not on the ..."). */
        val notFound get() = reason.startsWith("failed:") && " not on the " in reason
    }

    private val searches = ArrayList<String>()

    /** The door searches since the last call (the labels that weren't where they were stored), for the run outcome; empties the list. */
    @Synchronized
    fun takeSearches(): List<String> = searches.toList().also { searches.clear() }

    /**
     * Run the basic macro dungeon-door for [door] inside the calling macro. [whiteKey]: stop with [HELD]
     * (the panel closed again) when the "???" tab glows. A failure is in [Via.reason] ("failed: ..."): the caller stops with it.
     */
    fun via(ctx: Context, door: Door, whiteKey: Boolean = true): Via {
        val v = Via(ctx.runBasic(MACRO, door.params(enabled(ctx.params), whiteKey)))
        v.searched?.let {
            MacroLog.status("Door map: ${door.dungeon}: searched ($it)")
            synchronized(this) { searches += "${door.dungeon} ($it)" }
        }
        if (!v.ok && !v.held) MacroLog.i("dungeon door for ${door.dungeon}: ${v.reason}")
        return v
    }

    /** Off only when the option says so: macros (and steps) that don't pass it travel too. */
    internal fun enabled(params: Map<String, String>): Boolean =
        params[OPTION]?.trim()?.lowercase()?.let { it !in setOf("0", "false", "no", "off", "n") } ?: true

    /** The door of [dungeon]: its entry in the stored list, else the options the caller gave (null: neither). */
    internal fun doorFor(ctx: Context, dungeon: String): Door? {
        KnownDoors.find(ctx, dungeon)?.let { return it }
        val p = ctx.params
        fun opt(k: String) = p[k]?.trim()?.takeIf { it.isNotEmpty() }
        val era = opt("era") ?: return null
        return Door(dungeon, era, opt("continent"), opt("area"), opt("label"))
    }

    /** The macro's step: open the panel of the dungeon in the options, or (mode map_doors) check every stored door. */
    fun go(ctx: Context): String {
        if (ctx.params["mode"] == "map_doors") return mapDoors(ctx)
        if (ctx.params["mode"] == "survey") return survey(ctx)
        val dungeon = ctx.params["dungeon"]?.trim().orEmpty()
        val door = doorFor(ctx, dungeon) ?: return "failed: no door entry for '$dungeon': add it to the stored door list (known_doors.yaml)"
        return openPanel(ctx, door, ctx.bool("white_key_check"))
    }

    // --- the door map ------------------------------------------------------------------------
    private fun openPanel(ctx: Context, door: Door, whiteKey: Boolean): String {
        if (door.locked && door.era.isEmpty()) return "failed: ${door.dungeon} is not unlocked yet (not on the door map when surveyed)"
        openDoor(ctx)?.let { return it }
        if (whiteKey && AnotherDungeon.phantomTabGlows(ctx)) {
            ctx.tap(AnotherDungeon.AD_CLOSE); ctx.wait(1.5)
            return HELD
        }
        if (door.icon != null) return openIcon(ctx, door)
        val blocked = !switchEra(ctx, door.era)
        // not unlocked yet: one look at the tab, no search (the label shows once the quest is done)
        if (door.locked && !inView(ctx, listOfNotNull(door.dungeon, door.label).toTypedArray())) {
            return "failed: ${door.dungeon} is not unlocked yet (not on the ${door.era} map when surveyed)"
        }
        val notes = ArrayList<String>()
        val wants = listOfNotNull(door.dungeon, door.label).toTypedArray()
        // a view that opens on the continent of its last trip: Expand, then the dungeon's continent
        if (door.continent != null && !inView(ctx, door.area?.let { arrayOf(it) } ?: wants)) {
            MacroLog.status("Door map: ${door.continent}")
            MacroLog.i("no ${door.dungeon} in view: Expand -> ${door.continent}")
            openContinent(ctx, door.continent)
            // this label shows only with a White Key: with the continent open and no label there is none to search for
            if (door.dungeon == PHANTOM && !inView(ctx, wants) && run { ctx.wait(1.5); !inView(ctx, wants) })
                return "failed: ${door.dungeon} not on the ${door.era} map: ${seen(ctx)}"
        }
        // a dungeon inside a place of the era's map: open that place's map first (a box over the
        // map; the label can sit right of the middle there)
        if (door.area != null) {
            MacroLog.status("Door map: opening ${door.area}")
            // (0.8: how far left the Present map can pan that label)
            // (the stored pan is the area label's: the dungeon's own label sits inside the area's map)
            val a = mapLabel(ctx, arrayOf(door.area), 0.8, door.pan, place = door, target = door.area)
            if (a.line == null) return "failed: ${door.area} not on the ${door.era} map: ${seen(ctx)}"
            if (a.searched) {
                notes += "door map searched for ${door.area}"
                if (a.keepPan) KnownDoors.learnPan(ctx, door, a.net ?: ((door.pan ?: emptyList()) + a.drags))
            }
            ctx.wait(1.5)
        }
        MacroLog.status("Door map: ${door.dungeon}'s panel")
        val f = mapLabel(ctx, wants, door.maxX ?: if (door.area != null) 0.85 else 0.62, if (door.area != null) null else door.pan,
            // a label inside a place's box can sit near its top
            if (door.area != null) 0.12 else 0.2, door.takeIf { door.area == null }, door.label ?: door.dungeon)
        if (f.line == null) {
            return "failed: ${door.dungeon} not on the ${door.era} map${door.area?.let { " ($it)" } ?: ""}" +
                (if (blocked) " (the ${door.era} tab stayed blocked after trying other continents)" else "") + ": ${seen(ctx)}"
        }
        if (f.searched) {
            notes += "door map searched for ${wants.last()}"
            if (door.area == null && f.keepPan) KnownDoors.learnPan(ctx, door, f.net ?: ((door.pan ?: emptyList()) + f.drags))
        }
        ctx.wait(2.0)
        return "$ARRIVED${door.dungeon}$PANEL" + (if (notes.isEmpty()) "" else "$SEARCHED${notes.joinToString("; ")})")
    }

    /**
     * A dungeon behind one of the door map's icons (Sealed Realm, Otherlands; shown on every era tab): the
     * icon, the Hard / Very Hard switch when the option `difficulty` asks for one, then the region tile when
     * [Door.area] names one. It ends with the dungeon's tile in view (not tapped: the tile is what asks for the key).
     */
    private fun openIcon(ctx: Context, door: Door): String {
        val icon = door.icon!!
        MacroLog.status("Door map: $icon")
        // "Sealed Realm" is written on two lines: the lower word is the one to tap
        AnotherDungeon.tapText(ctx, icon.substringAfterLast(' '), exact = true, minY = 0.15)
            ?: return "failed: no $icon icon on the door map: ${seen(ctx)}"
        ctx.wait(2.0)
        (ctx.params["difficulty"]?.trim()?.takeIf { it.isNotEmpty() } ?: door.difficulty)?.let { want -> setDifficulty(ctx, want)?.let { return it } }
        door.area?.let {
            MacroLog.status("Door map: $it")
            AnotherDungeon.tapText(ctx, it, minY = 0.15) ?: return "failed: $it not under $icon: ${seen(ctx)}"
            ctx.wait(2.0)
        }
        if (!inView(ctx, arrayOf(door.label ?: door.dungeon))) return "failed: ${door.dungeon} not under $icon: ${seen(ctx)}"
        return "$ARRIVED${door.dungeon}$PANEL"
    }

    /** The switch at the top right of an icon's screen, which names the difficulty it shows. */
    internal fun difficultySwitch(lines: List<Ocr.Line>): Ocr.Line? = lines.firstOrNull { l ->
        l.center.y < 0.25 && l.center.x in 0.65..0.88 && switchLevel(l.text) != null
    }

    /** "Hard" or "Very Hard" as the switch names it (its arrows icon can read as a letter in front: "o Very Hard"). */
    internal fun switchLevel(text: String): String? {
        val words = Ocr.norm(text).split(' ')
        return when {
            words.joinToString("").endsWith("veryhard") -> "Very Hard"
            words.last() == "hard" -> "Hard"
            else -> null
        }
    }

    /** Tap the icon's switch until it names [want]; the failure reason, or null. */
    private fun setDifficulty(ctx: Context, want: String): String? {
        repeat(3) {
            val shown = difficultySwitch(ctx.readText()) ?: return "failed: no Hard / Very Hard switch: ${seen(ctx)}"
            if (switchLevel(shown.text) == switchLevel(want)) return null
            MacroLog.status("Door map: switching to $want")
            ctx.tapExact(shown.center); ctx.wait(2.0)
        }
        return "failed: the switch did not reach $want: ${seen(ctx)}"
    }

    /** The era's tab on the door map, another continent or era first when it ignores the tap; true when it is open. */
    private fun switchEra(ctx: Context, era: String): Boolean {
        MacroLog.status("Door map: $era tab")
        // the "???" tab has no text OCR can read: tap it by its place
        return EraTabs.switch(EraTabs.WorldMapPort(ctx, era, tapTab = {
            tapTabAt(ctx, era)
            ctx.wait(1.5)
        }, selected = if (era == "Hollow") null else ({ tabSelected(ctx, Teleport.ERA[era]?.x ?: AnotherDungeon.AD_OTHER_TAB.x) }),
            openEra = { other ->
                tapTabAt(ctx, other); ctx.wait(1.5)
                tabSelected(ctx, Teleport.ERA.getValue(other).x) == true
            }), era)
    }

    /** The era tab by its place: OCR can join its label with the next tab's, and a tap on that hits the wrong one. */
    private fun tapTabAt(ctx: Context, era: String) =
        ctx.tapExact(if (era == "???") AnotherDungeon.AD_OTHER_TAB else Point(Teleport.ERA.getValue(era).x, DOOR_TAB_Y))

    /** Is one of [wants] on screen as a label? */
    private fun inView(ctx: Context, wants: Array<String>): Boolean {
        val lines = ctx.readText()
        return lines.any { l ->
            val t = Ocr.norm(l.text)
            wants.any { w -> Ocr.similarity(l.text, w) >= 0.7 || (t.isNotEmpty() && t.startsWith(Ocr.norm(w))) }
        } || wrappedLabel(lines, wants, 0.12, 1.0, doorNames(ctx)) != null
    }

    /** A label the map writes on two lines, joined, that reads as one of [wants]. */
    internal fun wrappedLabel(lines: List<Ocr.Line>, wants: Array<String>, minY: Double, maxX: Double,
                              others: List<String> = emptyList()): Ocr.Line? =
        DoorSurvey.labels(lines, minY, continents = wants.any { "continent" in Ocr.norm(it) }).firstOrNull { l ->
            l.center.x <= maxX && l.center.y >= minY && wants.any { Ocr.similarity(l.text, it) >= 0.8 } &&
                !anothers(l.text, wants, others)
        }

    /**
     * Whether [text] reads more like another dungeon's label than like one of [wants]: names that differ by
     * one word ("... Continent: Crystal", "... Continent: Thunder") pass the similarity test for each other.
     */
    internal fun anothers(text: String, wants: Array<String>, others: List<String>): Boolean {
        val own = wants.maxOf { Ocr.similarity(text, it) }
        val wanted = wants.map { Ocr.norm(it) }
        return others.any { Ocr.norm(it) !in wanted && Ocr.similarity(text, it) > own }
    }

    private fun doorNames(ctx: Context) = KnownDoors.names(ctx).flatMap { listOf(it.key, it.value) }

    /** Tap one of [wants]' label, written on one line or two. */
    private fun tapLabel(ctx: Context, wants: Array<String>, minY: Double, maxX: Double, tries: Int, near: Point? = null): Ocr.Line? {
        if (!readable(wants)) return symbolLabel(ctx.readText(), wants, maxX, near)?.also { ctx.tapExact(it.center) }
        val others = doorNames(ctx)
        // the continent's banner reads almost like a label named after the continent: it lacks the door's own word
        val own = { l: Ocr.Line -> hasOwnWord(l.text, wants, others) }
        return AnotherDungeon.tapText(ctx, *wants, minY = minY, maxX = maxX, tries = tries, accept = own)
            ?: wrappedLabel(ctx.readText(), wants, minY, maxX, others)?.takeIf(own)?.also { ctx.tapExact(it.center) }
    }

    /** Whether [text] reads as one of [wants], and not as a sibling's label or a banner that reads almost like it. */
    internal fun isLabelOf(text: String, wants: Array<String>, others: List<String>) =
        wants.any { Ocr.similarity(text, it) >= 0.8 } && !anothers(text, wants, others) && hasOwnWord(text, wants, others)

    /**
     * The words of the wanted label ([words]) that none of its sibling names has. Siblings: the [others]
     * with at least half of those words (a name that only shares one, like another dungeon's "Crystal", is none).
     * All of [words] when there is no sibling.
     */
    internal fun ownWords(words: List<String>, wants: Array<String>, others: List<String>): List<String> {
        val wanted = wants.map { Ocr.norm(it) }
        val siblings = others.map { Ocr.norm(it) }.filter { it !in wanted }.map { it.split(" ") }
            .filter { theirs -> words.count { it in theirs } >= (words.size + 1) / 2 }
        return words.filter { w -> siblings.none { w in it } }
    }

    /**
     * Whether [text] has one of the words that tell the wanted label from its siblings (read roughly).
     * True for a door with a shorter map label, and when no word tells it apart.
     */
    internal fun hasOwnWord(text: String, wants: Array<String>, others: List<String>): Boolean {
        if (wants.map { Ocr.norm(it) }.distinct().size != 1) return true
        val words = longWords(wants.first())
        val own = ownWords(words, wants, others)
        if (own.isEmpty() || own.size == words.size) return true
        val read = Ocr.norm(text).split(" ")
        return own.any { w -> read.any { w in it || Ocr.similarity(it, w) >= 0.7 } }
    }

    private fun longWords(name: String) = Ocr.norm(name).split(" ").filter { it.length >= 4 }

    private fun expand(ctx: Context) {
        val expand = ctx.readText().firstOrNull { Ocr.norm(it.text) == "expand" && it.center.y > 0.75 }
        ctx.tapExact(expand?.center ?: Teleport.EXPAND); ctx.wait(2.0)
    }

    private fun openContinent(ctx: Context, continent: String) {
        expand(ctx)
        ctx.readText().firstOrNull { Ocr.norm(it.text) == Ocr.norm(continent) }?.let { ctx.tapExact(it.center); ctx.wait(2.0) }
    }

    /** A label found ([line], null: not found); [searched]: it took the search; [drags]: the search's pans, to be kept when [keepPan]. */
    private class Found(val line: Ocr.Line?, val searched: Boolean, val drags: List<MapSweep.Drag>, val net: List<MapSweep.Drag>? = null,
                        val keepPan: Boolean = false)

    /** A drag on the door map, its measured content shift added to [shifts] (null: not measured). */
    private fun measuredDrag(ctx: Context, from: Point, to: Point, shifts: MutableList<Point?>) {
        val before = ctx.refresh().gray.clone()
        ctx.drag(from, to, 700); ctx.wait(1.2)
        val after = ctx.refresh().gray
        val moved = Route.change(before, after) >= Teleport.MAP_MOVED
        val shift = if (moved) runCatching { ViewShift.measure(before, after, Teleport.MAP_SAFE, Point(to.x - from.x, to.y - from.y)) }.getOrNull() else Point(0.0, 0.0)
        before.release()
        val checked = MapLocate.plausible(shift, Point(to.x - from.x, to.y - from.y))
        shifts += checked
        macroforge.RunTrail.event("pan", mapOf("from" to listOf(from.x, from.y), "to" to listOf(to.x, to.y),
            "shift" to checked?.let { listOf("%.3f".format(it.x), "%.3f".format(it.y)) }))
    }

    /** The stored pan and the search's drags as one net pan (the same view in the fewest drags), else all of them in order. */
    private fun netPan(replayed: List<MapSweep.Drag>, searched: List<MapSweep.Drag>, shifts: List<Point?>): List<MapSweep.Drag> {
        val all = replayed + searched
        if (shifts.size != all.size) return all
        val net = MapSweep.shortPath(all, shifts, Teleport.MAP_SAFE) ?: return all
        MacroLog.i("door pan: ${all.size} drags measured, net ${net.size}")
        return net
    }

    /**
     * Locate the door map's view by the labels known on the World Map (both draw the same places the
     * same way) and pan straight to [target]; whether one of [wants] is then in the clear.
     */
    private fun approach(ctx: Context, door: Door, target: String, wants: Array<String>, minY: Double, maxX: Double): Boolean {
        // the World Map's spot for this label, else the one learned on the door map (none for a label of
        // symbols: a spot stored for one is not to be trusted)
        if (!readable(arrayOf(target))) return false
        val known = KnownPlaces.map(ctx, target, door.era)
        val at = known ?: door.map ?: return false
        val continent = (if (known == null) door.mapContinent else door.continent ?: KnownPlaces.continent(ctx, target, door.era)) ?: return false
        val view = object : MapSweep.View {
            private val shifts = ArrayList<Point?>()
            override fun read() = Teleport.withWrapped(ctx.readText())
            override fun shift() = shifts.lastOrNull()
            override fun drag(from: Point, to: Point): Boolean {
                measuredDrag(ctx, from, to, shifts)
                return shifts.last()?.let { it.x != 0.0 || it.y != 0.0 } ?: true
            }
        }
        fun there(lines: List<Ocr.Line>) = lines.any { l ->
            l.center.y >= minY && l.center.x <= maxX && wants.any { Ocr.similarity(l.text, it) >= 0.8 }
        }
        return MapLocate.approach(view, KnownPlaces.labels(ctx, door.era, continent), at, safe = Teleport.MAP_SAFE,
            log = { MacroLog.i(it) }) { l -> Unit.takeIf { there(l) } } != null
    }

    /**
     * Whether [wants] can be matched as words. A label of symbols only ("???") has none: read as words
     * it matches every line.
     */
    internal fun readable(wants: Array<String>) = wants.all { Ocr.norm(it).isNotEmpty() }

    /**
     * A label of symbols only, as written, below the era tabs (the "???" tab reads the same). The reader
     * misses on such a label, so where its spot is known ([near], on screen) a short reading with a
     * "?" there counts too: it is still found on screen before the tap.
     */
    internal fun symbolLabel(lines: List<Ocr.Line>, wants: Array<String>, maxX: Double, near: Point? = null): Ocr.Line? {
        val seen = lines.filter { it.center.y >= SYMBOL_MIN_Y && it.center.x <= maxX }
        seen.firstOrNull { l -> wants.any { l.text.trim() == it } }?.let { return it }
        val at = near ?: return null
        return seen.firstOrNull { l ->
            val t = l.text.trim()
            t.length in 1..4 && '?' in t && Math.abs(l.center.x - at.x) <= MapLocate.TOLERANCE && Math.abs(l.center.y - at.y) <= MapLocate.TOLERANCE
        }
    }

    /**
     * Tap a place's label on the Another Dungeon map. The map keeps its last pan, so a label can sit
     * half hidden under the era icons at the top right or off the screen. With its spot on the map known,
     * the view is located by the labels in view and panned straight there; else the label's stored [pan]
     * brings it into the clear; only then is the map looked through, the nearest parts first.
     * Where it was found, its spot is remembered, so it isn't looked for again.
     */
    private fun mapLabel(ctx: Context, wants: Array<String>, maxX: Double, pan: List<MapSweep.Drag>?, minY: Double = 0.2,
                         place: Door? = null, target: String = wants.first()): Found {
        // the World Map's spot for this label, else the one stored for the door map (both draw the same places)
        val worldSpot = place?.takeIf { readable(arrayOf(target)) }?.let { KnownPlaces.map(ctx, target, it.era) }
        val at = worldSpot ?: place?.map
        val continent = place?.let { it.continent ?: KnownPlaces.continent(ctx, target, it.era) ?: it.mapContinent }
        // the door map may show door labels only: the doors' own stored spots locate its view too
        val labels = if (place == null || continent == null) emptyList()
            else KnownPlaces.labels(ctx, place.era, continent) + KnownDoors.spots(KnownDoors.doors(ctx), place.era, continent)
        val shifts = ArrayList<Point?>()
        // the last view read, to learn the spots of other doors it shows
        var seen: List<Ocr.Line> = emptyList()
        var seenAt: Point? = null
        lateinit var view: MapLocate.Tracked
        view = MapLocate.Tracked(object : MapSweep.View {
            override fun read() = Teleport.withWrapped(ctx.readText()).also { seen = it; seenAt = view.moved }
            override fun shift() = shifts.lastOrNull()
            override fun drag(from: Point, to: Point): Boolean {
                measuredDrag(ctx, from, to, shifts)
                return shifts.last()?.let { it.x != 0.0 || it.y != 0.0 } ?: true
            }
        }, labels, log = { MacroLog.i(it) })
        val doorOthers = doorNames(ctx)
        fun spotOnScreen() = view.offset?.let { o -> at?.let { Point(it.x + o.x, it.y + o.y) } }
        fun tap(tries: Int): Ocr.Line? = tapLabel(ctx, wants, minY, maxX, tries, spotOnScreen())
        fun there(lines: List<Ocr.Line>) =
            if (!readable(wants)) symbolLabel(lines, wants, maxX, spotOnScreen()) != null
            // a sibling's label reads almost like the wanted one: taking it for the wanted one stops the pan to it
            else doorOthers.let { others -> lines.any { l -> l.center.y >= minY && l.center.x <= maxX && isLabelOf(l.text, wants, others) } }

        /** A label found: its spot is kept for next time, and a trip that took more drags than needed is reported. */
        fun done(line: Ocr.Line, searched: Boolean, drags: List<MapSweep.Drag> = emptyList(), net: List<MapSweep.Drag>? = null): Found {
            val offset = view.offset ?: view.run { read(); offset }
            if (place != null && continent != null && worldSpot == null && offset != null)
                KnownDoors.learnMap(ctx, place, continent, spotAt(line.center, offset))
            val shown = seenAt
            val there = view.offset
            if (place != null && continent != null && shown != null && there != null && shown == view.moved)
                learnOthers(ctx, place, continent, seen, there)
            val from = view.startOffset
            if (at != null && from != null) {
                val needed = MapLocate.pans(from, at)
                if (view.drags > maxOf(needed, 1)) {
                    MacroLog.i("door map: ${view.drags} drags to ${wants.first()} where $needed are enough")
                    Trail.fallback(ctx, "door map took more drags than needed", mapOf("label" to wants.first(), "drags" to view.drags, "needed" to needed))
                }
            }
            // no spot could be told: the pan is kept then, so the next trip doesn't search again
            return Found(line, searched, drags, net, keepPan = searched && offset == null)
        }

        if (place != null) view.read()
        tap(2)?.let { return done(it, false) }
        // from where the last straight pan was tried, so a better reading of the view is tried again
        var triedFrom: Point? = null
        fun goStraight(): Boolean {
            if (at == null) return false
            val from = view.startOffset ?: return false
            triedFrom?.let { if (Math.abs(it.x - from.x) <= MapLocate.TOLERANCE && Math.abs(it.y - from.y) <= MapLocate.TOLERANCE) return false }
            triedFrom = from
            return MapLocate.approach(view, labels, at, safe = Teleport.MAP_SAFE, log = { MacroLog.i(it) }, start = view.offset) { l ->
                Unit.takeIf { there(l) }
            } != null
        }
        if (goStraight()) tap(1)?.let { return done(it, false) }
        val replayed = pan.orEmpty()
        if (!pan.isNullOrEmpty() && at == null) {
            MacroLog.i("${wants.first()} label not in the clear: the stored pan (${pan.size} drags)")
            for (d in pan) view.drag(d.from, d.to)
            tap(1)?.let { return done(it, false) }
            MacroLog.i("the stored pan didn't bring ${wants.first()} into the clear: searching the map")
        }
        val words = longWords(wants.first())
        val others = doorNames(ctx)
        // the nearest parts first; when part of the label reads, it is dragged to the middle, and once the
        // view is located the spot is gone to straight
        val swept = ArrayList<MapSweep.Drag>()
        val search = object : MapSweep.View by view {
            override fun drag(from: Point, to: Point) = view.drag(from, to).also { swept += MapSweep.Drag(from, to) }
        }
        var found: Ocr.Line? = null
        var chases = 0
        MacroLog.i("${wants.first()} label not in the clear: searching the map")
        MapSweep.explore(search, Teleport.MAP_SAFE, log = { MacroLog.i(it) }, hidden = { view.offset?.let { MapLocate.boxes(labels, it, at) } ?: emptyList() }) { lines ->
            found = tap(1)
            if (found == null && goStraight()) found = tap(1)
            val part = if (found == null && chases < MAX_CHASES) partOf(lines, words, wants, others) else null
            if (part != null) {
                chases++
                MacroLog.i("${wants.first()} label not in the clear (${part.text}): dragging it to the middle")
                // the drag starts in the map's safe area, off every label (the map moves wherever it starts)
                val dx = (0.45 - part.center.x).coerceIn(-0.4, 0.4)
                val dy = (0.5 - part.center.y).coerceIn(-0.3, 0.3)
                if (MapSweep.pan(search, dx, dy, lines, Teleport.MAP_SAFE) { MacroLog.i(it) }) found = tap(1)
            }
            found != null
        }
        val net = netPan(replayed, swept, shifts)
        found?.let { return done(it, true, swept, net) }
        return Found(null, true, swept, net)
    }

    /**
     * The other doors of [place]'s map whose label is in [lines] and whose spot isn't known yet: learned
     * with it (the view's [offset] is known), so they aren't searched for one by one.
     */
    private fun learnOthers(ctx: Context, place: Door, continent: String, lines: List<Ocr.Line>, offset: Point) {
        for (door in KnownDoors.doors(ctx)) {
            if (door.dungeon == place.dungeon || door.map != null || door.area != null || door.icon != null || door.locked) continue
            if (door.era != place.era || door.continent != continent) continue
            val name = Ocr.norm(door.label ?: door.dungeon)
            if (name.isEmpty() || KnownPlaces.map(ctx, door.label ?: door.dungeon, door.era) != null) continue
            // the whole name as read, so a name that starts alike isn't taken
            val line = lines.firstOrNull { Ocr.norm(it.text) == name } ?: continue
            KnownDoors.learnMap(ctx, door, continent, spotAt(line.center, offset))
        }
    }

    /** Where a label seen at [on] sits on the map, when the map's offset (screen = map + offset) is [offset]. */
    internal fun spotAt(on: Point, offset: Point) = Point(on.x - offset.x, on.y - offset.y)

    /**
     * The line that reads as part of the wanted label: most of its [words] are in it, and it is not the label of
     * another dungeon ([others]: every door's name and label), which a drag toward it would chase instead.
     */
    internal fun partOf(lines: List<Ocr.Line>, words: List<String>, wants: Array<String>, others: List<String>): Ocr.Line? {
        if (words.isEmpty()) return null
        val wanted = wants.map { Ocr.norm(it) }
        val foreign = others.filter { Ocr.norm(it) !in wanted }
        // names that start alike: only a line with a word of this one alone is dragged to
        val own = ownWords(words, wants, others)
        // a line of another dungeon's two-line label reads as part of the wanted one too
        val theirs = DoorSurvey.labels(lines, 0.0, continents = true)
            .filter { b -> lines.none { it.text == b.text } && anothers(b.text, wants, others) &&
                wants.none { Ocr.similarity(b.text, it) >= OTHER_LABEL } && others.any { Ocr.similarity(b.text, it) >= OTHER_LABEL } }
        return lines.firstOrNull { l ->
            if (theirs.any { b -> l.text in b.text && l.center.x in b.box.x..(b.box.x + b.box.w) && l.center.y in b.box.y..(b.box.y + b.box.h) })
                return@firstOrNull false
            val t = Ocr.norm(l.text)
            words.count { it in t } >= (words.size + 1) / 2 && (own.isEmpty() || own.any { it in t }) && foreign.none { Ocr.similarity(l.text, it) >= OTHER_LABEL }
        }
    }

    /**
     * Mode map_doors: open the panel of every stored door (no key spent, a White Key's "???" tab left
     * alone), close the map each time, and say which labels were found where they were stored, which
     * had to be searched for (their pan is stored now) and which weren't found.
     */
    private fun mapDoors(ctx: Context): String {
        val out = ArrayList<String>()
        var found = 0
        // entries nothing has confirmed on the phone yet are for the survey, not this check
        val doors = KnownDoors.doors(ctx).filterNot { it.unchecked }
        for (door in doors) {
            // Phantom Crystal Dimension shows only with a White Key: nothing to check without one
            if (door.dungeon == PHANTOM) continue
            MacroLog.status("Door map: checking ${door.dungeon}")
            val why = openPanel(ctx, door, false)
            if (why.startsWith(ARRIVED)) found++
            out += "${door.dungeon}: ${if (why.startsWith(ARRIVED)) "found" + (why.substringAfter(SEARCHED, "").takeIf { it.isNotEmpty() }?.let { ", searched (${it.removeSuffix(")")})" } ?: "") else why.take(120)}"
            AnotherDungeon.closePanel(ctx)
            // the field fades back in after the map closes, and the "!" shows a moment after it
            val onField = AnotherDungeon.waitForField(ctx, 8)
            if (why.startsWith("failed:") && TO_DOOR in why) {
                out += "stopped: the door could not be opened for ${door.dungeon}"
                break
            }
            if (!onField) {
                Trail.missing(ctx, "the field after closing the door map (${door.dungeon})")
                out += "stopped: no field after ${door.dungeon}"
                break
            }
            if (waitBubble(ctx) == null) {
                Trail.missing(ctx, "the door's \"!\" after closing the door map (${door.dungeon})")
                if (!enabled(ctx.params)) {
                    out += "stopped: no door \"!\" in view after ${door.dungeon}"
                    break
                }
                MacroLog.i("no door \"!\" after closing the map: going to the door again")
            }
        }
        return "doors found $found/${doors.count { it.dungeon != PHANTOM }}: ${out.joinToString("; ")}"
    }

    /**
     * Mode survey ([DoorSurvey]): every era tab (only the option `era` when set), every continent,
     * every label's panel; no key spent. The report goes to the log and to the saved list "Door survey".
     */
    private fun survey(ctx: Context): String {
        val names = KnownDoors.names(ctx).filterKeys { it != PHANTOM }
        val only = ctx.params["era"]?.trim().orEmpty()
        val eras = DoorSurvey.ERAS.filter { only.isEmpty() || it.equals(only, true) }
        if (eras.isEmpty()) return "failed: no era tab '$only'"
        var last = emptyList<String>()
        val screen = object : DoorSurvey.Screen {
            override fun read() = ctx.readText()
            override fun tap(at: Point) = ctx.tapExact(at)
            override fun back() = ctx.back()
            override fun pause(seconds: Double) = ctx.wait(seconds)
            override fun drag(from: Point, to: Point): Boolean {
                val before = ctx.refresh().gray.clone()
                ctx.drag(from, to, 700); ctx.wait(1.2)
                val moved = Route.change(before, ctx.refresh().gray) >= Teleport.MAP_MOVED
                before.release()
                return moved
            }
            override fun onField() = ctx.refresh().let { ctx.find("field_menu_button") != null }
            override fun openEra(era: String): Boolean {
                // from a fresh map every time: a place's own view has no era tabs
                if (!onField()) { AnotherDungeon.closePanel(ctx); AnotherDungeon.waitForField(ctx, 8) }
                // the field fades back in after the map closes: wait for the door's "!" before travelling to it
                ctx.wait(2.0)
                if (openDoor(ctx) != null) return false
                return switchEra(ctx, era)
            }
            override fun continents(): List<String> {
                expand(ctx)
                val entries = ctx.readText().filter { it.center.y in 0.2..0.93 && Teleport.isExpandEntry(it.text) }.map { it.text }.distinct()
                Teleport.closeExpand(ctx)
                return entries
            }
            override fun pickContinent(name: String) = openContinent(ctx, name)
            override fun purchaseHit(all: String) = AnotherDungeon.purchaseHit(ctx, all)
            override fun log(text: String) { MacroLog.i(text); if (text.startsWith("survey:")) MacroLog.status(text.take(90)) }
            override fun save(lines: List<String>) {
                last = lines
                SavedLists.put(ctx.store, "Door survey", lines.map { SavedLists.Item(it, null) })
            }
        }
        return try {
            val report = DoorSurvey.run(screen, names, eras)
            AnotherDungeon.closePanel(ctx)
            "door survey done: ${report.last()}"
        } catch (e: DoorSurvey.Abort) {
            "failed: ${e.message} (${last.size} lines saved)"
        }
    }

    /** Phantom Crystal Dimension's entry in the stored list. */
    const val PHANTOM = "Phantom Crystal Dimension"

    // --- the way to the door -----------------------------------------------------------------
    /** How the reasons of [openDoor] that no other dungeon's check would get past name the door. */
    private const val TO_DOOR = "Another Dungeon door"

    private fun waitBubble(ctx: Context): Point? {
        val end = System.currentTimeMillis() + BUBBLE_MS
        while (true) {
            bubble(ctx)?.let { return it }
            if (System.currentTimeMillis() >= end) return null
            ctx.wait(0.4)
        }
    }

    /** The "!" over the Another Dungeon door, not too far from the party (a "!" over an NPC sits higher). */
    fun bubble(ctx: Context): Point? {
        ctx.refresh()
        return ctx.find(BUBBLE)?.center?.takeIf { it.y > DOOR_MIN_Y }
    }

    /**
     * Open the Another Dungeon map from the field: tap the door's "!" (travelling to it first
     * when the option is on and none is in view, see [travel]). The failure reason, or null when the map is open.
     */
    private fun openDoor(ctx: Context): String? {
        val go = enabled(ctx.params)
        var travelled = false
        var door = bubble(ctx)
        if (door == null) {
            if (!go) return "failed: no \"!\" over the $TO_DOOR: start next to it (Spacetime Rift), or switch on \"go to door\""
            door = travel(ctx) ?: return "failed: couldn't get to the Another Dungeon door (Spacetime Rift): ${seen(ctx)}"
            travelled = true
        }
        if (tapDoor(ctx, door)) return null
        // the "!" in view was over something else (a chest, a sign) and the field is back: go to the door
        if (go && !travelled && AnotherDungeon.waitForField(ctx, 3)) {
            MacroLog.i("that \"!\" didn't open the Another Dungeon map: going to the door")
            door = travel(ctx) ?: return "failed: couldn't get to the Another Dungeon door (Spacetime Rift): ${seen(ctx)}"
            if (tapDoor(ctx, door)) return null
        }
        return "failed: the $TO_DOOR didn't open the map: ${seen(ctx)}"
    }

    /** Tap the "!" and give the Another Dungeon map a few reads to fade in. */
    private fun tapDoor(ctx: Context, door: Point): Boolean {
        ctx.tap(door); ctx.wait(2.5)
        for (i in 0 until 6) {
            if (ctx.readText().any { Ocr.norm(it.text) == "another dungeon" }) return true
            // the field is still there: that "!" was not the door
            ctx.refresh()
            if (i >= 2 && ctx.find("field_menu_button") != null) return false
            ctx.wait(1.0)
        }
        return false
    }

    /** The trip to the Spacetime Rift, for the basic macro teleport. */
    internal val RIFT = Teleport.Trip("???", "Spacetime Rift", "Illusion World")

    /**
     * The basic macro teleport to the Spacetime Rift ([RIFT]), then a walk left from the arrival
     * point until the door's "!" shows near the middle. The door's "!", or null if that didn't work.
     */
    internal fun travel(ctx: Context): Point? {
        MacroLog.status("Going to the Another Dungeon door (Spacetime Rift)")
        if (!Teleport.via(ctx, RIFT)) return null
        AnotherDungeon.waitForField(ctx, 5)
        ctx.wait(1.0)
        // the door is a short walk left of the arrival point
        repeat(16) {
            bubble(ctx)?.let { if (it.x in 0.25..0.75) { MacroLog.i("at the Another Dungeon door"); return it } }
            Stick.walk(ctx, -1.0, RIFT_STEP_MS)
            ctx.wait(0.5)
        }
        return null.also { MacroLog.i("walked left in the Rift and found no door \"!\"") }
    }

    private fun seen(ctx: Context) = ctx.readText().joinToString(" | ") { it.text }.take(300)
}

/**
 * Where each Another Dungeon sits on the door map (era, continent, area, label), so a run doesn't
 * search for it. Seeded from the pack (templates/another_dungeon/known_doors.yaml:
 * `<dungeon>: {era, continent, area, label, max_x, map}`); what the phone learns goes to the app's own
 * storage (files/known_doors.json) and wins over the seed: a label's spot when it was found, or, for a
 * view no label could locate, the pan that brought it into the clear.
 */
object KnownDoors {
    private var cache: MutableMap<String, DungeonDoor.Door>? = null
    private var cachedSeed: String? = null

    private fun file(ctx: Context) = java.io.File(ctx.debugDir.parentFile, "known_doors.json")

    private fun key(dungeon: String) = Ocr.norm(dungeon)

    /** The version of the learned pans in the phone's file. */
    private const val VERSION = 2

    /** The seed's doors, by dungeon name as written. */
    internal fun parseSeed(text: String): List<DungeonDoor.Door> {
        val out = ArrayList<DungeonDoor.Door>()
        (Load(LoadSettings.builder().build()).loadFromString(text) as? Map<*, *>)?.forEach { (k, v) ->
            val e = v as? Map<*, *> ?: return@forEach
            fun s(n: String) = e[n]?.toString()?.trim()?.takeIf { it.isNotEmpty() }
            // a locked dungeon's era may be unknown
            val era = s("era") ?: if (e["locked"] == true) "" else return@forEach
            val map = KnownPlaces.pointOf(e["map"])
            out += DungeonDoor.Door(k.toString(), era, s("continent"), s("area"), s("label"),
                (e["max_x"] as? Number)?.toDouble(), KnownPlaces.pathOf(e["pan"]), e["unchecked"] == true,
                s("icon"), e["locked"] == true, s("difficulty"), map, s("continent").takeIf { map != null })
        }
        return out
    }

    /** Every dungeon of the seed with its map label (the name where none is stored), with or without an era. */
    internal fun parseNames(text: String): Map<String, String> =
        (Load(LoadSettings.builder().build()).loadFromString(text) as? Map<*, *>).orEmpty().entries.associate { (k, v) ->
            k.toString() to ((v as? Map<*, *>)?.get("label")?.toString()?.trim()?.takeIf { it.isNotEmpty() } ?: k.toString())
        }

    fun names(ctx: Context): Map<String, String> =
        parseNames(ctx.assets.open("templates/another_dungeon/known_doors.yaml").bufferedReader().use { it.readText() })

    @Synchronized
    private fun all(ctx: Context): MutableMap<String, DungeonDoor.Door> {
        // a newer seed (a macro pack downloaded while the app kept running) replaces the cached list
        val seed = runCatching { ctx.assets.open("templates/another_dungeon/known_doors.yaml").bufferedReader().use { it.readText() } }.getOrNull()
        cache?.let { if (seed == cachedSeed) return it }
        cachedSeed = seed
        return load(ctx, seed).also { cache = it }
    }

    private fun load(ctx: Context, seed: String?): MutableMap<String, DungeonDoor.Door> = LinkedHashMap<String, DungeonDoor.Door>().also { m ->
        runCatching {
            if (seed != null) parseSeed(seed).forEach { m[key(it.dungeon)] = it }
        }.onFailure { MacroLog.e("known doors seed unreadable", it) }
        runCatching {
            val f = file(ctx)
            if (f.exists()) {
                val o = org.json.JSONObject(f.readText())
                for (k in o.keys()) {
                    val j = o.getJSONObject(k)
                    // pans learned before the drags were checked against each other are not read
                    val pan = j.optJSONArray("pan")?.takeIf { j.optInt("v") >= VERSION }?.let { a ->
                        KnownPlaces.pathOf((0 until a.length()).map { i -> a.getJSONArray(i).let { r -> (0 until r.length()).map { r.getDouble(it) } } })
                    }
                    val map = j.optJSONArray("map")?.takeIf { it.length() == 2 }?.let { Point(it.getDouble(0), it.getDouble(1)) }
                    m[k]?.let {
                        m[k] = it.copy(pan = pan ?: it.pan, map = map ?: it.map,
                            mapContinent = if (map == null) it.mapContinent else j.optString("continent").takeIf { c -> c.isNotEmpty() })
                    }
                }
            }
        }.onFailure { MacroLog.e("known doors file unreadable", it) }
    }

    /** The stored door of [dungeon], or null. */
    fun find(ctx: Context, dungeon: String): DungeonDoor.Door? = all(ctx)[key(dungeon)]

    /** The [doors] of [continent]'s map in [era] whose label's spot is known, each as a label to locate the view by. */
    internal fun spots(doors: List<DungeonDoor.Door>, era: String, continent: String): List<MapLocate.Known> =
        doors.filter { it.era == era && it.mapContinent == continent }
            .mapNotNull { d -> d.map?.let { MapLocate.Known(d.area ?: d.label ?: d.dungeon, it) } }

    /** Every stored door, in the seed's order. */
    fun doors(ctx: Context): List<DungeonDoor.Door> = all(ctx).values.toList()

    /** Remember the pan that brought [door]'s label into the clear. */
    @Synchronized
    fun learnPan(ctx: Context, door: DungeonDoor.Door, pan: List<MapSweep.Drag>) {
        if (pan.isEmpty()) return
        val m = all(ctx)
        val k = key(door.dungeon)
        m[k] = (m[k] ?: door).copy(pan = pan)
        save(ctx, m)
        MacroLog.i("learned the fixed pan to ${door.dungeon}'s label: ${pan.size} drags")
    }

    /** Remember where [door]'s label sits on [continent]'s map; a newer reading replaces the old one. */
    @Synchronized
    fun learnMap(ctx: Context, door: DungeonDoor.Door, continent: String, at: Point) {
        val m = all(ctx)
        val k = key(door.dungeon)
        val old = m[k] ?: door
        m[k] = old.copy(map = at, mapContinent = continent)
        save(ctx, m)
        if (old.map == null) MacroLog.i("learned where ${door.dungeon}'s label is on the $continent (${door.era}) map")
    }

    private fun save(ctx: Context, m: Map<String, DungeonDoor.Door>) {
        val o = org.json.JSONObject()
        m.forEach { (name, d) ->
            if (d.pan == null && d.map == null) return@forEach
            val j = org.json.JSONObject()
            d.pan?.let { p -> j.put("v", VERSION).put("pan", org.json.JSONArray(p.map { x -> org.json.JSONArray(listOf(x.from.x, x.from.y, x.to.x, x.to.y)) })) }
            d.map?.let { j.put("map", org.json.JSONArray(listOf(it.x, it.y))).put("continent", d.mapContinent) }
            o.put(name, j)
        }
        runCatching { file(ctx).writeText(o.toString(1)) }.onFailure { MacroLog.e("could not save known doors", it) }
    }
}
