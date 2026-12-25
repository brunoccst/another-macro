package anothermacro.logic

import macroforge.MacroLog
import macroforge.Match
import macroforge.Ocr
import macroforge.Point
import kotlin.math.abs

/**
 * The plain parts of the Ruins of Rucyana run (the steps "rucyana_entrance" and "rucyana", driven by [AnotherDungeon]):
 * the data of the one map's layouts, what a box or a spot means, which layout and corner a spot is, and what blocks a
 * walk. Why: docs/knowledge-base/dungeons/ruins-of-rucyana.md.
 */
object Rucyana {
    /** The parts `from` / `to` name. */
    val PARTS = listOf(listOf("entrance"), listOf("teleporter"), listOf("chests"), listOf("back"), listOf("inscription"), listOf("treasure"), listOf("picture"), listOf("exit"))

    /**
     * One layout of the map (`layouts:`): its streets and outer chests as [map] holds them, in area-map screen fractions
     * (`arrival` is the middle teleporter, `exit` the exit door, `ways` the four corner teleporters); per corner the
     * stored order of the chests (numbers from 1); the spots where an enemy stands in a street until fought; and the
     * spots some exit conditions take the party to (`switches:`, `rollers:`).
     */
    data class Variant(val id: Int, val map: AnotherDungeon.MapSpec, val tours: List<List<Int>>, val blockers: List<Point> = emptyList(),
                       val switches: List<Point> = emptyList(), val rollers: List<Point> = emptyList(),
                       /** The orders planned with each item's stairs (`tours_<item>:`), and the ones without any. */
                       val shortcutTours: Map<String, List<List<Int>>> = emptyMap(), val ordinaryTours: List<List<Int>> = tours,
                       /**
                        * The statues the Picture Room's portraits take their pictures from (`statues:`), and the orders over
                        * chests and statues together (`picture_tours:`): a number past the last chest is a statue.
                        */
                       val statues: List<Point> = emptyList(), val pictureTours: List<List<Int>> = emptyList(),
                       val shortcutPictureTours: Map<String, List<List<Int>>> = emptyMap(), val ordinaryPictureTours: List<List<Int>> = pictureTours) {
        /** The layout with the stairs of the [owned] items and the orders planned with them. */
        fun owning(owned: Set<String>): Variant =
            copy(map = map.owning(owned), tours = shortcutTours.entries.firstOrNull { it.key in owned }?.value ?: tours,
                pictureTours = shortcutPictureTours.entries.firstOrNull { it.key in owned }?.value ?: pictureTours)

        /**
         * The stops of the outer tour from [corner] in walking order, with the statues when [withStatues]; [ordinary] =
         * the order planned without any item's stairs. Null when no order is stored.
         */
        fun tour(corner: Int, withStatues: Boolean, ordinary: Boolean = false): List<Stop>? {
            val orders = if (withStatues) (if (ordinary) ordinaryPictureTours else pictureTours) else (if (ordinary) ordinaryTours else tours)
            val n = map.chests.size
            return orders.getOrNull(corner)?.map { if (it <= n) Stop(map.chests[it - 1], false) else Stop(statues[it - n - 1], true) }
        }
    }

    /** A stop of the outer tour: a chest to open, or a statue to memorize. */
    data class Stop(val at: Point, val statue: Boolean)

    /** What the exit's inscription asks for; [OPEN] once it reads as unlocked. */
    enum class Condition { OPEN, UNDEAD, SWITCHES, CHESTS, MIMICS, ROLLERS, DARKNESS, UNKNOWN }

    /** How many Ruins Undead the inscription's condition takes. */
    const val UNDEAD_NEEDED = 3

    /** A corner of a layout: [layout] is its place in the list, [corner] its place in the layout's `gears:`. */
    data class Corner(val layout: Int, val corner: Int)

    /** An enemy to fight on a walk: where it stands and the way the walk comes to it (+1 east, -1 west). */
    data class Blocker(val at: Point, val dir: Double)

    /** What a box that opened after a "!" is. */
    enum class Box { ENTRANCE, DESTINATION, CONDITION, OTHER }

    private val CONDITION_WORDS = listOf("switch", "chest", "treasure", "mimic", "roller", "darkness", "open the", "defeat", "activate",
        "eliminate", "unlock the exit", "unlocked", "undead")
    private val CORNER_NAMES = setOf("northwest", "northeast", "southwest", "southeast")
    private val CENTRE_NAMES = setOf("center", "centre")

    /** Area-map screen fractions walked in a second on this map (measured; docs/knowledge-base/dungeons/ruins-of-rucyana.md). */
    const val SPEED = 0.015
    /** The stair from the central room up to the middle teleporter, by screen x. */
    const val STAIR_X = 0.492

    /** How far off a stored teleporter the party's marker can be and still stand at it: exact, then with a margin. */
    private const val GEAR_DX = 0.022
    private const val GEAR_DX_WIDE = 0.045
    private const val GEAR_DY = 0.02
    /** A seen street's two ends fit a stored street within this much in all, and the next best fits worse by this much. */
    private const val WALLS_FIT = 0.025
    private const val WALLS_GAP = 0.012

    /** The condition the inscription's [text] states. Only [Condition.OPEN] and [Condition.UNDEAD] were seen on the phone. */
    fun condition(text: String): Condition {
        val t = Ocr.norm(text)
        return when {
            "unlocked" in t -> Condition.OPEN
            "darkness" in t -> Condition.DARKNESS
            "undead" in t -> Condition.UNDEAD
            "roller" in t -> Condition.ROLLERS
            "mimic" in t -> Condition.MIMICS
            "switch" in t -> Condition.SWITCHES
            "chest" in t -> Condition.CHESTS
            else -> Condition.UNKNOWN
        }
    }

    /** The spots of [v] the party goes to, one by one, to meet [condition] (the Ruins Undead are the `blockers:`). */
    fun stops(v: Variant, condition: Condition): List<Point> = when (condition) {
        Condition.SWITCHES -> v.switches
        Condition.ROLLERS -> v.rollers
        // a Mimic (a wooden box) was seen beside corner teleporters
        Condition.MIMICS -> v.map.ways
        else -> emptyList()
    }

    /** [text] read from a box; [currency] = the box names the dungeon's own currency (a trader). */
    fun box(text: String, currency: Boolean): Box {
        val t = Ocr.norm(text)
        return when {
            currency || t.isBlank() -> Box.OTHER
            "destination" in t -> Box.DESTINATION
            "to return" in t && "proceed" in t -> Box.ENTRANCE
            CONDITION_WORDS.any { it in t } -> Box.CONDITION
            else -> Box.OTHER
        }
    }

    /**
     * The button of the destination list to press, of the screen's [lines]: from the centre the one that names a corner,
     * from a corner the centre's. Never "Current Location", "Unknown Location" or "Cancel". Null when none shows.
     */
    fun destination(lines: List<String>, fromCentre: Boolean): String? {
        val wanted = if (fromCentre) CORNER_NAMES else CENTRE_NAMES
        return lines.firstOrNull { Ocr.norm(it) in wanted }
    }

    /** Whether [p] stands at one of [spots]. */
    fun at(spots: List<Point>, p: Point): Boolean = spots.any { abs(it.x - p.x) <= GEAR_DX_WIDE && abs(it.y - p.y) <= GEAR_DY }

    /** The corners of any layout whose teleporter the party at [p] stands by: the close ones, else those within a margin. */
    fun corners(layouts: List<Variant>, p: Point): List<Corner> {
        fun within(dx: Double) = layouts.indices.flatMap { l ->
            layouts[l].map.ways.indices.filter { c -> val g = layouts[l].map.ways[c]; abs(g.x - p.x) <= dx && abs(g.y - p.y) <= GEAR_DY }
                .map { Corner(l, it) }
        }
        return within(GEAR_DX).ifEmpty { within(GEAR_DX_WIDE) }
    }

    /** The layouts with a street under the party at [p]. */
    fun onStreet(layouts: List<Variant>, p: Point): List<Int> = layouts.indices.filter { l ->
        layouts[l].map.layout!!.segs.any { abs(it.y - p.y) <= GEAR_DY && p.x >= it.x1 - 0.01 && p.x <= it.x2 + 0.01 }
    }

    /**
     * The one of [candidates] whose teleporter's street ends where the walk found the walls ([left] and [right], screen
     * x). Null when none fits or two fit about as well.
     */
    fun byWalls(layouts: List<Variant>, candidates: List<Corner>, left: Double, right: Double): Corner? {
        val scored = candidates.mapNotNull { c ->
            val map = layouts[c.layout].map
            val gear = map.ways[c.corner]
            val seg = Route.segOf(map.layout!!, gear) ?: return@mapNotNull null
            c to abs(seg.x1 - left) + abs(seg.x2 - right)
        }.sortedBy { it.second }
        val best = scored.firstOrNull() ?: return null
        if (best.second > WALLS_FIT) return null
        val second = scored.getOrNull(1)
        return best.first.takeIf { second == null || second.second - best.second >= WALLS_GAP }
    }

    /** An enemy in the way costs about what walking this far does (the same choice as rucyana_tours.FIGHT_MS). */
    private const val ENEMY_COST = 12 * SPEED

    /**
     * Which of [gears] (by its place in the list) is the quickest to get to from [from]: the walk, and the enemies of
     * [alive] it runs into. Every corner teleporter leads back to the middle.
     */
    fun nearestGear(layout: AreaNav.Layout, from: Point, gears: List<Point>, alive: List<Point>): Int =
        gears.indices.minByOrNull { AreaNav.pathCost(layout, from, gears[it]) + ENEMY_COST * blocking(layout, from, gears[it], alive).size } ?: 0

    /**
     * The enemies of [alive] the shortest walk from [from] to [to] over [layout] runs into, in walking order: those on a
     * street the walk goes along, between where it comes onto it and where it leaves it (the goal included).
     */
    fun blocking(layout: AreaNav.Layout, from: Point, to: Point, alive: List<Point>): List<Blocker> {
        val moves = AreaNav.moves(layout, from, to) ?: return emptyList()
        val found = ArrayList<Blocker>()
        var pos = from
        for ((up, x) in moves) {
            if (up != null) {
                pos = Route.climbed(layout, Point(x, pos.y), up) ?: return found
                continue
            }
            val lo = minOf(pos.x, x)
            val hi = maxOf(pos.x, x)
            val dir = if (x >= pos.x) 1.0 else -1.0
            alive.filter { abs(it.y - pos.y) < 0.02 && it.x > lo + 0.004 && it.x < hi + 0.004 && found.none { f -> f.at == it } }
                .sortedBy { it.x * dir }.forEach { found += Blocker(it, dir) }
            pos = Point(x, pos.y)
        }
        return found
    }

    // --- the Treasure Room and the exit (the central room) ----------------------------

    /** What the steps below need of the run; [AnotherDungeon] gives it. */
    interface Host {
        fun task(text: String)
        /** Told in the run outcome. */
        fun note(text: String)
        /** Something expected is not on screen: reported with a screenshot. */
        fun missing(what: String)
        fun stuck(what: String): Nothing
        /** Holds the stick [dir] (-1 west, 1 east) for [ms], then fights what came. */
        fun walk(dir: Double, ms: Long)
        /** A flick up or down the stairs; false when the party's marker is not a street higher or lower after it. */
        fun flick(up: Boolean): Boolean
        /** Presses the "!" on screen, if any: the words of what opened. A box that gave an item is noted and closed. */
        fun press(): String?
        /** Closes a box without agreeing to anything. */
        fun close()
        /** The door sign on screen, below the party ([below], the way out of a room) or above it. */
        fun sign(below: Boolean, seconds: Double): Match?
        fun waitForField(seconds: Int)
        /** Answers the question about leaving the dungeon Yes; false when none shows. Any other question is answered No. */
        fun confirmLeave(): Boolean
        /** Every "!" on screen, left to right. */
        fun bubbles(): List<Match>
        /** Taps [mark] (a "!" or a door sign): the words of what opened. */
        fun open(mark: Match): String
        /** The words on screen now. */
        fun read(): String
        fun tap(p: Point)
        fun pause(seconds: Double)
        /** Closes a box by its Cancel button; false when it shows none. */
        fun cancel(): Boolean
        /** Whether the picture of the star is there to look for. */
        fun knowsStar(): Boolean
        /** The star on screen, beside one of a portrait box's pictures. */
        fun star(): Match?
        /** The next battle is the boss. */
        fun bossNext()
        /** Fights the battle on screen, if one is (a lost one stops the run); true when one was won. */
        fun fight(): Boolean
        /** Answers Yes to a question before a fight that names no cost; false when [words] are no such question. */
        fun confirmBoss(words: String): Boolean
    }

    /**
     * From the exit door: the two Ingot pots at the right end of the street, then the Treasure Room (its stair up, its door,
     * the chests and the pot inside); the party ends on the middle teleporter's street, or on the exit's when the stair was
     * not found. A door or stair that does not show is reported and the Treasure Room is left out.
     */
    fun treasure(h: Host) {
        h.task("Taking the Ingot pots by the exit")
        h.walk(1.0, END_HOLD)
        val pots = takeAll(h)
        if (pots < POTS) h.note("$pots of $POTS Ingot pots taken by the exit")
        h.task("Going to the Treasure Room")
        h.walk(1.0, END_HOLD)
        h.walk(-1.0, END_TO_STAIR)
        if (!stairs(h, up = true)) {
            h.missing("no stair up to the Treasure Room at the end of the exit's street")
            return
        }
        h.walk(1.0, STAIR_TO_ROOM)
        val door = seek(h, below = false)
        if (door != null) room(h, door) else h.missing("the Treasure Room's door did not show")
    }

    // --- the Picture Room ---------------------------------------------------------------

    /** Whether the run goes to the Picture Room: by the option (`picture_room`), what the exit [asked], or a part run from it. */
    fun wantsPicture(option: String, asked: Condition?, startsThere: Boolean = false): Boolean =
        option != "off" && (option == "always" || startsThere || asked == Condition.DARKNESS)

    /** Whether [text] is the box a portrait's "!" opens. */
    fun portraitBox(text: String): Boolean = Ocr.norm(text).let { "protruding" in it || "set it to" in it }

    /** What the Picture Room's door did when tapped. */
    private enum class Door { OPENED, LOCKED, NOT_SEEN }

    /**
     * On the middle teleporter's street: the Picture Room's door when it opens by itself (an owned key), else its four
     * portraits are set by their stars, then the door, the boss, the pot and out. A portrait without a star, or fewer
     * than four, leaves the room out. The door with all four set and the room behind it were never seen on the phone:
     * anything unexpected there stops the run.
     */
    fun picture(h: Host) {
        h.task("Walking to the Picture Room's door")
        h.walk(-1.0, GEAR_WALL)
        h.walk(1.0, WALL_TO_DOOR)
        when (tryDoor(h)) {
            Door.OPENED -> return boss(h)
            Door.NOT_SEEN -> h.missing("the Picture Room's door did not show left of the middle teleporter")
            Door.LOCKED -> {}
        }
        if (!h.knowsStar()) {
            h.missing("the star's picture (picture_star) is not on this phone: the Picture Room is left out")
            return
        }
        h.task("Setting the Picture Room's portraits")
        val left = portraits(h) ?: return
        h.walk(1.0, DOOR_TO_RIGHT)
        val right = portraits(h)
        h.walk(-1.0, DOOR_TO_RIGHT)
        if (right == null) return
        if (left + right < PORTRAITS) {
            h.missing("${left + right} of the $PORTRAITS portraits showed: the Picture Room is left out")
            return
        }
        if (tryDoor(h) != Door.OPENED) h.stuck("all $PORTRAITS portraits are set but the Picture Room's door did not open")
        boss(h)
    }

    private fun tryDoor(h: Host): Door {
        val sign = h.sign(below = false, seconds = 3.0) ?: return Door.NOT_SEEN
        val words = h.open(sign)
        if ("locked" in Ocr.norm(words)) {
            h.close()
            return Door.LOCKED
        }
        // a line before the room ("You used ...") is tapped past
        h.tap(Point(0.5, 0.85))
        h.pause(ROOM_FADE_S)
        h.waitForField(10)
        if (h.sign(below = true, seconds = 4.0) == null)
            h.stuck("the Picture Room's door did not lead into the room (it said \"${words.take(80)}\")")
        return Door.OPENED
    }

    /** Sets every portrait whose "!" is in view to its starred picture: how many. Null = one shows no star. */
    private fun portraits(h: Host): Int? {
        var set = 0
        for (spot in h.bubbles()) {
            // found again each time: nothing is tapped where no "!" shows
            val mark = h.bubbles().firstOrNull { abs(it.center.x - spot.center.x) < SAME_MARK && abs(it.center.y - spot.center.y) < SAME_MARK } ?: continue
            if (!portraitBox(h.open(mark))) {
                h.close()
                continue
            }
            val star = h.star()
            if (star == null) {
                if (!h.cancel()) h.stuck("a portrait's box shows no Cancel")
                h.missing("a portrait shows no star (its statue was not memorized): the Picture Room is left out")
                return null
            }
            h.tap(star.center)
            h.pause(1.0)
            // the picture already set cannot be picked again: the box stays
            if (portraitBox(h.read()) && !h.cancel()) h.stuck("a portrait's box did not close")
            set++
        }
        return set
    }

    /** Inside the Picture Room (never seen on the phone): the Darkness of Treasure, the pot, and out by the way in. */
    private fun boss(h: Host) {
        h.task("Fighting the Darkness of Treasure")
        h.note("the Darkness of Treasure was taken on in the Picture Room")
        h.bossNext()
        var won = h.fight()
        var pots = 0
        for (i in 0 until BOSS_TRIES) {
            if (won) break
            val words = h.press()
            if (words != null) {
                if ("obtained" in Ocr.norm(words)) pots++
                else if (h.confirmBoss(words)) h.pause(BOSS_FADE_S)
                else h.close()
            } else h.pause(1.0)
            won = h.fight()
        }
        if (!won) h.stuck("no boss fight came in the Picture Room")
        pots += takeAll(h)
        if (pots < 1) h.missing("the Picture Room's pot was not taken")
        val out = h.sign(below = true, seconds = 4.0) ?: h.stuck("the Picture Room's way out did not show")
        h.tap(out.center)
        h.pause(ROOM_FADE_S)
        h.waitForField(10)
    }

    /** The exit door's sign, walking a little to either side; then "Leave the dungeon?" Yes. */
    fun leave(h: Host) {
        h.task("Leaving by the exit door")
        val door = seek(h, below = false) ?: h.stuck("the exit's door sign did not show")
        h.tap(door.center)
        h.pause(1.5)
        repeat(LEAVE_BOXES) {
            if (h.confirmLeave()) return
            // the line before the question ("You can return ... from here") is tapped past
            h.tap(Point(0.5, 0.85))
            h.pause(1.0)
        }
        h.stuck("the question about leaving did not show")
    }

    private fun room(h: Host, door: Match) {
        h.task("Opening the Treasure Room")
        h.tap(door.center)
        h.pause(1.5)
        val said = h.read()
        MacroLog.i("the Treasure Room's door: ${said.take(120)}")
        if (said.isNotBlank() && "used" !in Ocr.norm(said)) {
            h.close()
            h.note("the Treasure Room stayed shut: \"${said.take(100)}\" (its key is in an outer chest)")
            return
        }
        h.tap(Point(0.5, 0.85))
        h.pause(ROOM_FADE_S)
        h.waitForField(10)
        if (h.sign(below = true, seconds = 4.0) == null) {
            h.missing("the Treasure Room did not open (no way out shows below the party)")
            return
        }
        h.task("Taking the Treasure Room's chests")
        val taken = takeAll(h)
        MacroLog.i("Treasure Room: $taken of $ROOM_STOPS taken")
        if (taken < ROOM_STOPS) h.missing("$taken of the Treasure Room's $ROOM_STOPS chests and pot were taken")
        val out = h.sign(below = true, seconds = 3.0) ?: h.stuck("the Treasure Room's way out did not show")
        h.tap(out.center)
        h.pause(ROOM_FADE_S)
        h.waitForField(10)
    }

    /** Every "!" in reach, one by one: how many gave an item. A box that gave none is closed. */
    private fun takeAll(h: Host): Int {
        var taken = 0
        for (i in 0 until PRESSES) {
            val words = h.press() ?: break
            if ("obtained" in Ocr.norm(words)) taken++ else h.close()
            h.pause(1.0)
        }
        return taken
    }

    private fun stairs(h: Host, up: Boolean): Boolean = NUDGES.any { nudge ->
        if (nudge != 0L) h.walk(if (nudge > 0) 1.0 else -1.0, abs(nudge))
        h.flick(up)
    }

    private fun seek(h: Host, below: Boolean): Match? = NUDGES.firstNotNullOfOrNull { nudge ->
        if (nudge != 0L) h.walk(if (nudge > 0) 1.0 else -1.0, abs(nudge))
        h.sign(below, 2.0)
    }

    /** A walk that ends against the street's right end wherever on the central street it starts. */
    private const val END_HOLD = 4500L
    private const val END_TO_STAIR = 700L
    private const val STAIR_TO_ROOM = 1200L
    private const val DOOR_STEP = 800L
    private val NUDGES = listOf(0L, 250L, -500L, 750L)
    private const val POTS = 2
    /** The Treasure Room's three chests and its pot. */
    private const val ROOM_STOPS = 4
    private const val PRESSES = 8
    private const val ROOM_FADE_S = 6.0
    private const val LEAVE_BOXES = 6
    /** Holds on the middle teleporter's street: to its left wall, from the wall to the door, from the door to the right portraits. */
    private const val GEAR_WALL = 6000L
    private const val WALL_TO_DOOR = 1100L
    private const val DOOR_TO_RIGHT = 900L
    private const val PORTRAITS = 4
    private const val SAME_MARK = 0.03
    private const val BOSS_TRIES = 6
    private const val BOSS_FADE_S = 4.0
}
