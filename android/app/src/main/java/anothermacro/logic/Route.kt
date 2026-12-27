package anothermacro.logic

import macroforge.*

import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import kotlin.math.abs
import kotlin.math.max

/**
 * Walking a dungeon map by its fixed path (the dungeon data's `path:`, made by
 * `another-macro dungeon-routes` from the layout) instead of looking at the area map.
 *
 * Steps: "R 1180" / "L 2950" hold right/left that many ms from rest; "U" / "D" flick
 * up/down at the stairs the party stands on. The party's position is followed on the
 * layout from where it arrived (the same rules as the planner, dungeon_routes.py):
 * a stored hold names a distance by the hold-time table (walk.yaml; the party accelerates,
 * so it isn't time × speed), the finger is held for the time the hold-time formula ([WalkModel])
 * gives for it, and the followed spot moves by what the formula gives for the time the finger
 * was really down, stopped by the street's end; a flick puts it on the other end of the stairs.
 *
 * A hold is watched while the finger is down: when a battle starts (the field's menu
 * button goes away) the finger lifts, the time held until the battle is turned into a
 * distance, the battle is fought, and the rest is held again from rest (the party
 * stands still after a battle, so the ramp-up applies again). Where the camera stops at the map's
 * edge while the party walks on, the rest of the hold is watched the same way.
 */
object Route {
    sealed class Step {
        data class Hold(val right: Boolean, val ms: Long) : Step() { override fun toString() = "${if (right) "R" else "L"} $ms" }
        data class Flick(val up: Boolean) : Step() { override fun toString() = if (up) "U" else "D" }
        /** Press the "!" here: the party is moved to [to]. Only planned at run time, never written in a macro file. */
        data class Warp(val to: Point) : Step() { override fun toString() = "!" }
    }

    /** One stop of a path: a chest ([chest], 0-based), a sparkle, a fish, a bait jar, a Horror (each 0-based) or the exit, and the steps to it. */
    data class Leg(val target: String, val chest: Int?, val steps: List<Step>, val sparkle: Int? = null, val fish: Int? = null, val jar: Int? = null, val horror: Int? = null, val boss: Int? = null,
                   /** The walk scale the steps' times were planned with, for a leg planned at run time; null: the map's own. */
                   val planScale: Double? = null)

    fun parseLeg(raw: List<*>): Leg {
        val target = raw.first().toString().trim()
        val chest = Regex("""^chest\s+(\d+)$""").find(target)?.groupValues?.get(1)?.toInt()?.minus(1)
        val sparkle = Regex("""^sparkle\s+(\d+)$""").find(target)?.groupValues?.get(1)?.toInt()?.minus(1)
        val fish = Regex("""^fish\s+(\d+)$""").find(target)?.groupValues?.get(1)?.toInt()?.minus(1)
        val jar = Regex("""^jar\s+(\d+)$""").find(target)?.groupValues?.get(1)?.toInt()?.minus(1)
        val horror = Regex("""^horror\s+(\d+)$""").find(target)?.groupValues?.get(1)?.toInt()?.minus(1)
        val boss = Regex("""^boss\s+(\d+)$""").find(target)?.groupValues?.get(1)?.toInt()?.minus(1)
        val steps = raw.drop(1).map { s ->
            val t = s.toString().trim().split(Regex("\\s+"))
            when (t[0]) {
                "R", "L" -> Step.Hold(t[0] == "R", t[1].toDouble().toLong())
                "U", "D" -> Step.Flick(t[0] == "U")
                else -> throw IllegalArgumentException("unknown path step '$s'")
            }
        }
        return Leg(target, chest, steps, sparkle, fish, jar, horror, boss)
    }

    /** walk.yaml: hold time from rest ↔ distance on the area map. */
    class Table(
        private val ms: DoubleArray, private val dist: DoubleArray, private val beyondPerS: Double,
        val minWalk: Double, val wallMargin: Double, val lagMs: Long, val flickChange: Double,
        val hudLagMs: Long = 150, val darkLevel: Double = 30.0, val stillChange: Double = 1.5,
        /** The area map's zoom against walk.yaml's (already in [dist]); the hold-time formula is scaled by it too. */
        val scale: Double = 1.0,
    ) {
        fun distance(holdMs: Double): Double {
            if (holdMs <= 0) return 0.0
            if (holdMs >= ms.last()) return dist.last() + (holdMs - ms.last()) / 1000 * beyondPerS
            val i = ms.indexOfFirst { it > holdMs }
            return dist[i - 1] + (dist[i] - dist[i - 1]) * (holdMs - ms[i - 1]) / (ms[i] - ms[i - 1])
        }

        fun holdMs(d: Double): Double {
            if (d <= 0) return 0.0
            if (d >= dist.last()) return ms.last() + (d - dist.last()) / beyondPerS * 1000
            val i = dist.indexOfFirst { it > d }
            return ms[i - 1] + (ms[i] - ms[i - 1]) * (d - dist[i - 1]) / (dist[i] - dist[i - 1])
        }
    }

    private var cached: Table? = null

    @Suppress("UNCHECKED_CAST")
    fun table(ctx: Context): Table = cached ?: run {
        val text = ctx.assets.open("templates/another_dungeon/walk.yaml").bufferedReader().use { it.readText() }
        val y = Load(LoadSettings.builder().build()).loadFromString(text) as Map<String, Any?>
        fun nums(k: String) = (y[k] as List<*>).map { (it as Number).toDouble() }.toDoubleArray()
        fun num(k: String, d: Double) = (y[k] as? Number)?.toDouble() ?: d
        Table(nums("hold_ms"), nums("distance"), num("beyond_per_s", 0.026), num("min_walk", 0.003), num("wall_margin", 0.008),
            num("battle_lag_ms", 0.0).toLong(), num("flick_change", 8.0),
            num("battle_hud_lag_ms", 150.0).toLong(), num("dark_level", 30.0), num("still_change", 1.5)).also { cached = it }
    }

    // --- following the party on the layout -------------------------------------------
    fun segOf(l: AreaNav.Layout, p: Point): AreaNav.Seg? = l.segs.filter { abs(it.y - p.y) < AreaNav.ROW_TOL * 1.5 && p.x > it.x1 - 0.04 && p.x < it.x2 + 0.04 }
        .minByOrNull { abs(it.y - p.y) + maxOf(0.0, it.x1 - p.x, p.x - it.x2) }

    /**
     * Fixed steps from [from] to [to] worked out at run time (the same rules as the planner,
     * dungeon_routes.py): holds by the hold-time table, flicks on the stairs, and a stop by a
     * street's end held into the wall. Null when the layout has no way there.
     */
    fun plan(l: AreaNav.Layout, t: Table, from: Point, to: Point, target: String): Leg? {
        val moves = AreaNav.route(l, from, to) ?: return null
        val steps = ArrayList<Step>()
        var pos = from
        for ((k, mv) in moves.withIndex()) {
            when (mv) {
                is AreaNav.Move.Climb -> {
                    steps += Step.Flick(mv.up)
                    pos = climbed(l, pos, mv.up) ?: return null
                }
                is AreaNav.Move.Warp -> { steps += Step.Warp(mv.to); pos = mv.to }
                is AreaNav.Move.Walk -> {
                    val x = mv.x
                    val s = segOf(l, pos)
                    var d = x - pos.x
                    if (k == moves.size - 1 && s != null) {
                        val end = if (d > 0) l.hi(s) else l.lo(s)
                        if (abs(end - x) <= WALL_SNAP && abs(end - pos.x) > t.minWalk) d = end - pos.x + (if (d > 0) t.wallMargin else -t.wallMargin)
                    }
                    if (abs(d) < t.minWalk) continue
                    val ms = (Math.round(t.holdMs(abs(d)) / 10.0) * 10)
                    steps += Step.Hold(d > 0, ms)
                    pos = walked(l, pos, d > 0, t.distance(ms.toDouble()))
                }
            }
        }
        return Leg(target, null, steps, planScale = t.scale)
    }
    private const val WALL_SNAP = 0.012

    /** How near a followed spot is to a street's end to be standing against it. */
    private const val AT_END = 0.003
    /** A map read this far (map x, on a map of scale 1) past a chest is the marker wobbling, not the party. */
    private const val WOBBLE = 0.01

    /** Whether [p] stands against the end of its street that lies [dir] (1 right, -1 left). */
    fun atEnd(l: AreaNav.Layout, p: Point, dir: Double): Boolean {
        val s = segOf(l, p) ?: return false
        return if (dir > 0) l.hi(s) - p.x <= AT_END else dir < 0 && p.x - l.lo(s) <= AT_END
    }

    /**
     * Whether a walk that snapped into the wall left [chest] out of reach: the party stands against a street's end and
     * the chest is further from it than its "!" reaches on a map of [t]'s scale (the reach at scale 1 is [WALL_SNAP]).
     * The step back to it starts from the wall, so it is exact.
     */
    fun chestOffWall(l: AreaNav.Layout, t: Table, party: Point, chest: Point): Boolean {
        if (!l.sameRoad(segOf(l, party), segOf(l, chest))) return false
        val d = chest.x - party.x
        return abs(d) > WALL_SNAP * t.scale && abs(d) <= WALL_SNAP + t.wallMargin && atEnd(l, party, -d)
    }

    /**
     * Whether a map read [d] short of or past a chest needs no walk: on it, or a little behind the way the party walked
     * ([lastDir]), which is the marker wobbling. Never the latter with the party against the end it walked into.
     */
    fun readAtChest(d: Double, lastDir: Double, scale: Double, againstEnd: Boolean): Boolean =
        abs(d) < 0.004 || (!againstEnd && lastDir != 0.0 && d * lastDir < 0 && abs(d) <= WOBBLE * scale)

    /** Where a walk of [d] right/left from [p] ends: stopped by the street's end. */
    fun walked(l: AreaNav.Layout, p: Point, right: Boolean, d: Double): Point {
        val s = segOf(l, p) ?: return Point(p.x + (if (right) d else -d), p.y)
        return l.snap(s, p.x + (if (right) d else -d))
    }

    private fun linkSeg(l: AreaNav.Layout, x: Double, y: Double) =
        l.segs.firstOrNull { abs(it.y - y) < 0.02 && x in it.x1 - 0.02..it.x2 + 0.02 }

    /** The far end of the stairs nearest [p] going up/down (within [tol]), or null. */
    /** Whether [k] is the stair between the spots [a] and [b]. */
    fun isLink(k: AreaNav.Link, a: Point, b: Point): Boolean = abs(k.x - a.x) < 0.012 &&
        (abs(k.y1 - a.y) < AreaNav.ROW_TOL && abs(k.y2 - b.y) < AreaNav.ROW_TOL || abs(k.y2 - a.y) < AreaNav.ROW_TOL && abs(k.y1 - b.y) < AreaNav.ROW_TOL)

    fun climbed(l: AreaNav.Layout, p: Point, up: Boolean, tol: Double = 0.02): Point? {
        val here = segOf(l, p) ?: return null
        var best: Pair<Double, Point>? = null
        for (ln in l.links) {
            val a = linkSeg(l, ln.x, ln.y1) ?: continue
            val b = linkSeg(l, ln.x, ln.y2) ?: continue
            val there = when (here) { a -> b; b -> a; else -> continue }
            if ((there.y < here.y) != up || abs(ln.x - p.x) > tol) continue
            if (best == null || abs(ln.x - p.x) < best.first) best = abs(ln.x - p.x) to Point(ln.x, there.y)
        }
        return best?.second
    }

    /**
     * Where the party is, read from the minimap ([MiniMap]) or, when that isn't clear, from the
     * area map ([areaMap], ~3 s). [near]: where it should be (fits far from these are left out).
     * With [MiniMap.compare] on, the area map is read too and both are logged (its read is used).
     */
    fun seen(ctx: Context, l: AreaNav.Layout, near: List<Point>, why: String, areaMap: () -> Point?): Point? {
        val t0 = System.currentTimeMillis()
        val mini = try { MiniMap.locate(ctx, l, near) } catch (e: Exception) { MacroLog.i("minimap: ${e.message}"); null }
        if (mini != null && !MiniMap.compare) {
            MacroLog.i("$why: the minimap shows (${"%.3f".format(mini.at.x)}, ${"%.3f".format(mini.at.y)}) (${System.currentTimeMillis() - t0}ms)")
            logRead(ctx, mini.at)
            return mini.at
        }
        val area = areaMap()
        logRead(ctx, area)
        if (MiniMap.compare) MacroLog.i("minimap check ($why): minimap ${mini?.let { "(${"%.3f".format(it.at.x)}, ${"%.3f".format(it.at.y)}) score ${"%.2f".format(it.score)}/${"%.2f".format(it.other)}" } ?: "none"}, " +
            "area map ${area?.let { "(${"%.3f".format(it.x)}, ${"%.3f".format(it.y)})" } ?: "none"}" +
            (if (mini != null && area != null) ", off by ${"%.3f".format(mini.at.x - area.x)}" else ""))
        return area // the check mode only compares: the minimap's read is never used
    }

    // --- doing it --------------------------------------------------------------------
    private val PRESS = Stick.PRESS

    /**
     * Frame-to-frame view change below this is a standing party; above [WALK_STEP] it walks.
     * Walking reads 10-24 a frame; the encounter's screen stays at 0-6.
     */
    private const val STILL_STEP = 7.0
    private const val WALK_STEP = 12.0
    /** Frames (about 40 ms each) of a still view, after walking, that end a hold to look for a battle. */
    private const val STILL_FRAMES = 6
    /** A still view this long (ms) after walking ends a hold to look for a battle. */
    private const val STILL_MS = 450L
    /**
     * The same where the camera lags ([cameraLags]): the dark view there can barely change for
     * moments in mid-walk, so a still view must last 1.5 s before it ends a hold.
     */
    private const val STILL_MS_LAGGING = 1500L
    /** Where the camera lags, a hold's last walking frame this long (ms) before its end is no early stop yet. */
    private const val EARLY_LAGGING_MS = 650L
    /** Below this share of the field's usual brightness (and [Table.darkLevel]) the screen is dark: an encounter. */
    private const val DARK_SHARE = 0.6
    /** A hold's first walking frame later than this (ms) means the party started late... */
    private const val LATE_START_MS = 1000L
    /** ...by its time less this (when the first walking frame usually shows). */
    private const val NORMAL_START_MS = 700L
    /**
     * A battle's flash with no walking frame seen at all (a dark scene): the party stopped about this
     * long (ms) before the flash, and it had started about [DARK_START_LAG_MS] after the hold began.
     * Measures: docs/knowledge-base/dungeons/sea-of-ice.md.
     */
    private const val FLASH_AFTER_STOP_MS = 2000L
    private const val DARK_START_LAG_MS = 1400L
    /** A hold's goal this close (map x) to a street's end is a wall stop, not a spot mid-street. */
    private const val MID_STREET_MARGIN = 0.004

    /**
     * A dark scene where the camera waits before following: the view can stand still for the first
     * second of a walk that started at once, so no late start is counted; a short hold may show no
     * walking frame at all, which is no sign of a battle there; and a still view must last longer
     * ([STILL_MS_LAGGING]) before it ends a hold.
     */
    @Volatile var cameraLags = false

    /**
     * Only a rough position is needed (clearing a map's enemies back and forth: the spot is read on the
     * map once afterwards): a hold that stood still with no battle doesn't look at the area map.
     */
    @Volatile var loose = false

    /**
     * Called when a hold stopped with no battle (something on the street may block it, e.g. weeds to cut):
     * true if it cleared the way, and the walk goes on. Given the spot where the party is thought to stand.
     */
    @Volatile var stallHook: ((Point) -> Boolean)? = null

    /** Set by [hold] when two holds in a row walked nothing though street is left: where the party stands (else null). */
    @Volatile var stuck: Point? = null

    /** Set by [stallHook] when what it opened is where the walk was going (the leg's chest): the walk ends there. */
    @Volatile var stopHere = false

    /** Less than this still to walk can't be told from standing still on the area map. */
    private const val STUCK_LEFT = 0.012

    /** True once if [stallHook] said the walk's goal is reached. */
    private fun reached(): Boolean = stopHere.also { stopHere = false }

    // --- a pause in a walk ------------------------------------------------------------
    /** This close (map x) to the layout's leftmost or rightmost street end the camera can stop while the party walks on. */
    private const val EDGE_ZONE = 0.06
    /** The wait after a hold's lift (ms), in which the view's scroll is still watched. */
    private const val AFTER_LIFT_MS = 400L

    /** Whether [x] is near the map's left or right edge. */
    fun nearEdge(l: AreaNav.Layout, x: Double): Boolean =
        l.segs.isNotEmpty() && (x < l.segs.minOf { l.lo(it) } + EDGE_ZONE || x > l.segs.maxOf { l.hi(it) } - EDGE_ZONE)

    /**
     * Whether a still view from [from] toward [goal] can be told from the camera stopping while the party walks on
     * (not at a map's edge, on a map whose camera follows at once).
     */
    fun pauseCheck(l: AreaNav.Layout, from: Double, goal: Double): Boolean =
        !cameraLags && !cameraEdge && !nearEdge(l, from) && !nearEdge(l, goal)

    // a camera that stops while the party walks on looks like a pause, so a still view is checked on the map before walking more
    /** Less than this (map x) left after a read is arrived: the minimap's own error. */
    private const val READ_THERE = 0.004
    /** A read may show this much (map x) more left than the still view took; more than that is not believed. */
    private const val READ_OVER = 0.02

    /**
     * The distance still to walk toward [goal] ([dir] 1 right, -1 left) when the view stood still for what it takes to walk
     * [lost], by the party [read] on the map: 0 when the party is there or past it (the camera stopped, not the party).
     * Null when there is no read or it shows more left than the stop can explain: then nothing is walked.
     */
    fun leftAfterStill(goal: Double, read: Double?, dir: Int, lost: Double): Double? {
        if (read == null) return null
        val left = (goal - read) * dir
        return when {
            left <= READ_THERE -> 0.0
            left > lost + READ_OVER -> null
            else -> left
        }
    }

    /** The view's scroll over one hold: a frame before it, one per watch call, and more after the lift. */
    private class Scroll(private val ctx: Context) {
        val meter = ScrollMeter(ScrollMeter.openCv)
        val track = ArrayList<Pair<Long, Double>>()

        fun frame(t: Long, gray: org.opencv.core.Mat) {
            meter.add(ScrollMeter.gray(gray))
            track += t to meter.walked
        }

        /** Stand still after the lift of a hold of [heldMs], watching the scroll: a walking view goes on a little. */
        fun afterLift(heldMs: Long) {
            val lift = System.currentTimeMillis()
            var passed = 0L
            while (passed < AFTER_LIFT_MS || (heldMs + passed < WalkModel.SEEN_BY_MS)) {
                ctx.wait(0.06)
                val gray = ctx.refresh().gray
                passed = System.currentTimeMillis() - lift
                frame(heldMs + passed, gray)
            }
        }

        /** The pauses of a hold to the right ([dir] 1) or left (-1), or null when the frames can't tell. */
        fun pauses(dir: Int, heldMs: Long): List<WalkModel.Still>? =
            if (WalkModel.unsure(track, heldMs, meter.confidence)) null else WalkModel.pauses(track, dir, heldMs)
    }

    // --- the time the finger was really down ------------------------------------------
    /**
     * The latest watched holds that ran their full time: the time asked, and how much longer the finger stayed
     * down. The lateness drifts during a run and differs between short and long holds.
     */
    private val lateBy = ArrayDeque<Pair<Long, Long>>()
    private const val LATE_KEPT = 12
    private const val LATE_LATEST = 5
    private const val LATE_NEEDED = 3
    /** Holds of a similar length (half to twice the time asked) needed to go by them. */
    private const val SIMILAR_NEEDED = 2
    /** Taken for a hold no longer than [SHORT_HOLD_MS] with too few short holds timed. */
    private const val SHORT_LATE_MS = 50L
    private const val SHORT_HOLD_MS = 1000L
    /** Taken for a longer hold until [LATE_NEEDED] holds were timed (the delay walk.yaml matches). */
    private const val USUAL_LATE_MS = 100L
    private const val LATE_MOST_MS = 600L
    /** A held time more than this (ms) over the asked one is not believed. */
    private const val HELD_OVER_MOST_MS = 1000L

    /**
     * The lateness of the finger's lift to expect of a hold of about [askMs], from [before] (asked to held less
     * asked, oldest first): the median of the latest holds of similar length; with too few of those,
     * [SHORT_LATE_MS] for a short hold, else the median of the latest ones.
     */
    fun usualLate(before: List<Pair<Long, Long>>, askMs: Long): Long {
        fun median(v: List<Long>) = v.sorted()[v.size / 2].coerceIn(0L, LATE_MOST_MS)
        val similar = before.filter { it.first >= askMs / 2 && it.first <= askMs * 2 }.takeLast(LATE_LATEST)
        return when {
            similar.size >= SIMILAR_NEEDED -> median(similar.map { it.second })
            askMs <= SHORT_HOLD_MS -> SHORT_LATE_MS
            before.size < LATE_NEEDED -> USUAL_LATE_MS
            else -> median(before.takeLast(LATE_LATEST).map { it.second })
        }
    }

    fun lateMs(askMs: Long): Long = usualLate(lateBy.toList(), askMs)

    private fun noteHeld(askedMs: Long, heldMs: Long) {
        lateBy.addLast(askedMs to heldMs - askedMs)
        while (lateBy.size > LATE_KEPT) lateBy.removeFirst()
    }

    /** The hold to ask a watched hold for, to walk [d] on the map of [t]. */
    fun askFor(t: Table, d: Double): Long = WalkModel.askMs(d, lateMs(WalkModel.askMs(d, 0L, t.scale)), t.scale)

    /** The same for one unwatched stroke ([Stick.walk]): its finger is down as long as asked. */
    private fun strokeFor(t: Table, d: Double): Long = WalkModel.askMs(d, 0L, t.scale)

    // --- what was followed, against what a map read shows ------------------------------
    private class Followed(val from: Point, val at: Point, val table: Point, val scale: Double, val battle: Boolean, val time: Long)
    @Volatile private var followed: Followed? = null
    /** A read this far (map x) from the followed spot is of something else: not logged. */
    const val LOG_REACH = 0.05

    /**
     * Log the first map [read] of the party after a hold: the followed spot (hold-time formula), the spot the walk.yaml
     * table would have followed, and the read, to judge the formula from the trail.
     */
    fun logRead(ctx: Context, read: Point?, reach: Double = LOG_REACH) {
        val f = followed ?: return
        if (read == null || abs(read.x - f.at.x) > reach || abs(read.y - f.at.y) > AreaNav.ROW_TOL) return
        followed = null
        MacroLog.i("position: followed x ${"%.3f".format(f.at.x)}, table x ${"%.3f".format(f.table.x)}, read x ${"%.3f".format(read.x)}" +
            (if (f.battle) " (after a battle)" else ""))
        Trail.event(ctx, "position_read", "followed" to listOf(f.at.x, f.at.y), "table" to listOf(f.table.x, f.table.y),
            "read" to listOf(read.x, read.y), "from" to listOf(f.from.x, f.from.y), "scale" to f.scale, "battle" to f.battle, "age_ms" to System.currentTimeMillis() - f.time)
    }

    /** A hold was cut short by a battle since this was last cleared: the position is less sure. */
    @Volatile var disturbed = false
    /**
     * Set on a map whose data says `camera_edge: true`: the view stops before the street's end while the party walks on, so a hold
     * into that end that stands still is walked on to it with no look at the area map.
     */
    @Volatile var cameraEdge = false
    /** The last hold ran its full time, but a battle was there right after it (not seen during it). */
    @Volatile var unseen = false
    /** The last hold ended with a read of the area map where it stopped (stood still): its spot is fresh. */
    @Volatile var readAtEnd = false

    /**
     * Hold right/left for [ms] from [from], watching for a battle. A battle that interrupts
     * the hold is fought with [fight] and the rest of the distance is held again from rest.
     * Returns where the party is now, by the table.
     */
    fun hold(ctx: Context, l: AreaNav.Layout, t: Table, from: Point, right: Boolean, ms: Long, fight: () -> Boolean): Point {
        stopHere = false
        followed = null
        val table = Shadow(from)
        val p = holdAt(ctx, l, t, from, right, ms, fight, 0, table)
        // a hold that ended with a read stands on the read spot: nothing followed to judge
        if (!readAtEnd) followed = Followed(from, p, table.at, t.scale, disturbed, System.currentTimeMillis())
        return p
    }

    /** Where the walk.yaml table alone would have the party (for the trail only). */
    private class Shadow(var at: Point)

    /**
     * [hold], [depth] 1 for the rest of a hold that the camera's stop cut off (it isn't cut off again). [ms] is in
     * walk.yaml's terms (the distance wanted); the finger is held for the formula's time for that distance.
     */
    private fun holdAt(ctx: Context, l: AreaNav.Layout, t: Table, from: Point, right: Boolean, ms: Long, fight: () -> Boolean, depth: Int, table: Shadow): Point {
        readAtEnd = false
        var p = from
        var left = t.distance(ms.toDouble())
        var holdMs = askFor(t, left)
        var cancels = 0
        // where the whole hold would end, unclamped: mid-street (not into a wall) when it's inside the street
        val goalRaw = from.x + (if (right) 1 else -1) * t.distance(ms.toDouble())
        val goalSeg = segOf(l, from)
        val goalMidStreet = goalSeg != null && goalRaw > l.lo(goalSeg) + MID_STREET_MARGIN && goalRaw < l.hi(goalSeg) - MID_STREET_MARGIN
        var press = PRESS
        var noEffect = 0
        // the distance a pause or a stop took was walked again: a second one is something in the way
        var walkedAgain = false
        val dir = if (right) 1 else -1
        repeat(10) {
            // a battle is told by its own look (the screen going dark for the encounter, the battle
            // HUD), never by the field's buttons (hidden while the party walks)
            var lastField = 0L
            var frames = 0
            var dark = 0
            // the encounter: the walking view (change 10-20 a frame) stops dead, then a white flash
            // (brightness ~65 → 139), then a still screen before the battle HUD shows. Stop on the flash,
            // or on a still view after walking
            var walking = false
            var still = 0
            var lastWalk = 0L
            var firstWalk = 0L
            var baseLevel = -1.0
            var why: String? = null
            var firstGray: org.opencv.core.Mat? = null
            var lastGray: org.opencv.core.Mat? = null
            // per frame: ms held, brightness, change from the frame before (logged when a battle
            // came that these checks missed, to learn what the encounter looks like)
            val trace = StringBuilder()
            var prevMs = -1000L
            // the watch's own clock: the held time the app gives back is capped at 500 ms over the asked time
            var watched = 0L
            val checkPause = pauseCheck(l, p.x, goalRaw)
            val scroll = if (checkPause) Scroll(ctx).also { it.frame(0, ctx.refresh().gray) } else null
            val res = ctx.hold(press, Point(press.x + Stick.REACH * (if (right) 1.0 else -1.0), press.y), holdMs) { held ->
                watched = held
                val f = ctx.refresh()
                scroll?.frame(held, f.gray)
                frames++
                // the first and the latest view: a hold that walked scrolls the view
                val step = lastGray ?: firstGray
                val stepChange = step?.let { change(it, f.gray) } ?: 0.0
                if (firstGray == null) firstGray = f.gray.clone() else { lastGray?.release(); lastGray = f.gray.clone() }
                val level = org.opencv.core.Core.mean(f.gray).`val`[0]
                if (held - prevMs >= 200) { trace.append(" ").append(held).append(":").append("%.0f".format(level)).append("/").append("%.0f".format(stepChange)).append(if (walking) "w" else "").append(still); prevMs = held }
                val darkAt = if (baseLevel > 0) minOf(t.darkLevel, baseLevel * DARK_SHARE) else t.darkLevel
                when {
                    Battle.inBattle(ctx) -> { why = "battle screen"; true }
                    // (relative too: a darker field dims a little in places without a battle)
                    level < darkAt -> { if (++dark >= 2) why = "dark screen (${"%.0f".format(level)})"; dark >= 2 }
                    baseLevel > 0 && level > 100 && level > baseLevel * 1.6 -> { why = "flash (${"%.0f".format(level)})"; true }
                    // by time, not frames: the capture sends few frames while the screen stands still
                    walking && stepChange < STILL_STEP && held - lastWalk >= (if (cameraLags) STILL_MS_LAGGING else STILL_MS) -> { why = "view stood still"; true }
                    else -> {
                        dark = 0
                        // (a single shimmer frame of 7-11 in the encounter's still screen doesn't restart the count)
                        // (the screen brightening toward the flash moves too: not walking)
                        // only a walking frame (>= WALK_STEP) marks where the party still walked: a shimmer or the
                        // brightening before the flash (7-11) can come after the party stopped
                        if (stepChange >= WALK_STEP && (baseLevel < 0 || level < baseLevel + 8)) { if (!walking) firstWalk = held; lastField = held; lastWalk = held; walking = true; still = 0 }
                        else if (stepChange < STILL_STEP) still++
                        baseLevel = if (baseLevel < 0) level else baseLevel * 0.9 + level * 0.1
                        false
                    }
                }
            }
            val upAt = System.currentTimeMillis()
            // standing still again before the next hold
            if (scroll != null) scroll.afterLift(maxOf(res.heldMs, watched).coerceAtMost(holdMs + HELD_OVER_MOST_MS)) else ctx.wait(AFTER_LIFT_MS / 1000.0)
            val moved = if (firstGray != null && lastGray != null) change(firstGray!!, lastGray!!) else -1.0
            firstGray?.release(); lastGray?.release()
            val interrupted0 = res.stoppedAtMs != null || res.cancelled
            if (!interrupted0 && holdMs >= 600 && moved in 0.0..t.stillChange && noEffect < 2) {
                // the view barely moved: check on the map whether the party walked at all (the view
                // also stands still where the camera stops at a map's edge)
                val seen = seen(ctx, l, listOf(p), "the view barely moved") { AreaNav.look(ctx, why = "the view barely moved: the minimap read was not clear") { emptyList() }.candidates.filter { segOf(l, it) != null }
                    .minByOrNull { abs(it.x - p.x) + 2 * abs(it.y - p.y) } }
                if (seen != null && abs(seen.x - p.x) < 0.006 && abs(seen.y - p.y) < AreaNav.ROW_TOL) {
                    // it didn't: something may block the street (weeds), else wait, press a little higher, hold again
                    if (stallHook?.invoke(seen) == true) { if (reached()) return seen; return@repeat }
                    noEffect++
                    if (noEffect >= 2 && left >= STUCK_LEFT) {
                        MacroLog.i("hold ${if (right) "R" else "L"} $holdMs walked nothing twice at map x ${"%.3f".format(seen.x)}: something is in the way")
                        stuck = segOf(l, seen)?.let { l.snap(it, seen.x) } ?: seen
                        return stuck!!
                    }
                    MacroLog.i("hold ${if (right) "R" else "L"} $holdMs walked nothing (view change ${"%.1f".format(moved)}, map x ${"%.3f".format(seen.x)}): again from (0.5, 0.55)")
                    press = Point(0.5, 0.55)
                    ctx.wait(1.0)
                    return@repeat
                }
                if (seen != null) {
                    val s = segOf(l, seen)!!
                    MacroLog.i("hold ${if (right) "R" else "L"} $holdMs: the view barely moved but the map shows x ${"%.3f".format(seen.x)}")
                    return l.snap(s, seen.x)
                }
            }
            val interrupted = interrupted0
            // the view stood still with the party already at the hold's goal (the street's end, a junction):
            // that's arriving, not an encounter, so no wait for a battle
            if (interrupted && why == "view stood still" && !fight()) {
                arrived(ctx, l, walked(l, p, right, left))?.let {
                    MacroLog.i("hold ${if (right) "R" else "L"} $holdMs: the view stood still at ${res.stoppedAtMs}ms with the party at its goal " +
                        "(minimap x ${"%.3f".format(it.x)}): arrived, no battle wait")
                    return it
                }
            }
            // the flash (or the dead stop before it) comes seconds before the battle screen: wait for it
            // rather than taking the quiet screen for "no battle" and holding on into the encounter
            val battle = interrupted && (fight() || ((why?.startsWith("flash") == true || why == "view stood still") && awaitBattle(ctx) && fight()))
            val lag = if (why == "battle screen") t.hudLagMs else t.lagMs
            val heldMs = maxOf(res.heldMs, watched).coerceAtMost(holdMs + HELD_OVER_MOST_MS)
            // the pauses the view's scroll shows; null near a map's edge and when the frames can't tell
            val spans = scroll?.pauses(dir, heldMs)
            // a late start is time not walked: by the scroll, else by the first walking frame (a walk shows by 0.5-0.9 s)
            val lateStart = if (spans != null) spans.firstOrNull { it.fromMs == 0L }?.toMs ?: 0L
                else if (!cameraLags && frames > 5 && firstWalk > LATE_START_MS) firstWalk - NORMAL_START_MS else 0L
            if (lateStart > 0) MacroLog.i("hold ${if (right) "R" else "L"} $holdMs: the party started walking late (${lateStart}ms not walked)")
            // a battle's flash with no walking frame seen (a dark scene): "0 ms walked" would walk it all again
            val estimated = battle && lastField == 0L && why?.startsWith("flash") == true && res.stoppedAtMs != null
            if (!interrupted) noteHeld(holdMs, heldMs)
            val walkedMs = when {
                !interrupted -> (heldMs - lateStart).coerceAtLeast(0L)
                estimated -> (res.stoppedAtMs!! - FLASH_AFTER_STOP_MS - DARK_START_LAG_MS).coerceIn(0L, holdMs)
                // the party stops when the battle starts: the last frame that still looked like the field
                battle -> (lastField - lag - lateStart).coerceIn(0L, holdMs)
                // a stop to be taken as a pause walked only to where the view still moved
                why == "view stood still" && spans != null -> (lastField - lag - lateStart).coerceIn(0L, holdMs)
                else -> res.heldMs.coerceAtMost(holdMs)
            }
            MacroLog.i("hold ${if (right) "R" else "L"} $holdMs: ${frames} frames, held ${heldMs}ms (up ${Battle.clock(upAt)}), moving ${firstWalk}-${lastWalk}ms, view change ${"%.1f".format(moved)}" +
                (if (res.stoppedAtMs != null) ", stopped at ${res.stoppedAtMs}ms: ${why ?: "?"}" else "") +
                (if (res.cancelled) ", gesture cancelled by the system" else "") +
                (if (interrupted) if (battle) ", battle fought" else ", no battle came" else ""))
            // what the screen did up to an encounter's flash (to learn why the dead stop before it wasn't caught)
            if (battle && why?.startsWith("flash") == true) MacroLog.i("hold trace (ms:brightness/change):$trace; view last moved at ${lastField}ms")
            // the stick slid over the whole asked time, however early the walk ended
            val paused = if (interrupted) emptyList() else spans.orEmpty()
            val d = if (!interrupted && spans != null) max(0.0, WalkModel.cut(heldMs, holdMs) - WalkModel.lost(spans, holdMs)) * t.scale
                else WalkModel.cut(walkedMs, holdMs) * t.scale
            val tableMs = t.holdMs(left).toLong()
            val tableBefore = table.at
            table.at = walked(l, table.at, right, t.distance((if (interrupted) walkedMs.coerceAtMost(tableMs) else (tableMs - lateStart).coerceAtLeast(0L)).toDouble()))
            val pBefore = p
            val leftBefore = left
            p = walked(l, p, right, d)
            left -= d
            if (!interrupted) {
                // a battle the screen checks missed: the party stopped somewhere along the way. Its
                // screen can take seconds to show (the flash comes ~2 s after the party stops dead):
                // wait until it does or the field's menu is back
                // (where the camera lags, a short hold that shows no walking frame is no early stop, and the
                // last walking frame comes early: there an early stop counts only from [EARLY_LAGGING_MS]
                // before the end)
                val earlyBefore = holdMs - if (cameraLags) EARLY_LAGGING_MS else 250L
                // (a hold whose view changed overall but never showed a walking frame, as on a map whose camera
                // barely moves, is no early stop either: waiting for a battle there only delays the next step)
                val stoppedEarly = frames > 5 && lastField < earlyBefore && !(cameraLags && lastField == 0L) &&
                    !(lastField == 0L && moved >= t.flickChange)
                if (stoppedEarly && !fight()) {
                    // the view's last walking frame came early, but the party is at the hold's goal: no encounter
                    // stopped it (the walk slows into its stop, the camera stops at a map's edge)
                    arrived(ctx, l, p)?.let {
                        MacroLog.i("hold ${if (right) "R" else "L"} $holdMs: the view last moved at ${lastField}ms, the minimap shows the party at its goal: no battle wait")
                        return it
                    }
                }
                val waitAt = System.currentTimeMillis()
                val came = fight() || (stoppedEarly && awaitBattle(ctx, 6.0) && fight())
                if (stoppedEarly && !came) {
                    MacroLog.i("hold ${if (right) "R" else "L"} $holdMs: the view last moved at ${lastField}ms; no battle came (waited ${System.currentTimeMillis() - waitAt}ms)")
                    val w = (lastField - t.lagMs - lateStart).coerceIn(0L, holdMs)
                    val dw = WalkModel.cut(w, holdMs) * t.scale
                    val stoodAt = walked(l, pBefore, right, dw)
                    table.at = walked(l, tableBefore, right, t.distance(w.coerceAtMost(tableMs).toDouble()))
                    if (stallHook?.invoke(stoodAt) == true) {
                        if (reached()) return stoodAt
                        // the way is clear: hold the rest from where the view stopped
                        p = stoodAt
                        left = leftBefore - dw
                        disturbed = true
                        if (left < t.minWalk) return p
                        holdMs = askFor(t, left)
                        return@repeat
                    }
                }
                if (came) {
                    MacroLog.i("hold trace (ms:brightness/change):$trace")
                    if (stoppedEarly) {
                        // the view stopped moving before the hold's end: that's where the encounter stopped the party
                        val w = (lastField - t.lagMs - lateStart).coerceIn(0L, holdMs)
                        val dw = WalkModel.cut(w, holdMs) * t.scale
                        p = walked(l, pBefore, right, dw)
                        table.at = walked(l, tableBefore, right, t.distance(w.coerceAtMost(tableMs).toDouble()))
                        left = leftBefore - dw
                        // (it can drift off the area map's after several battles in a row: stairs still read the map first)
                        disturbed = true
                        MacroLog.i("a battle came after ${w}ms of the ${holdMs}ms hold (the view stopped there); " +
                            "${"%.3f".format(left.coerceAtLeast(0.0))} left from (${"%.3f".format(p.x)}, ${"%.3f".format(p.y)})")
                        if (left < t.minWalk) return p
                        holdMs = askFor(t, left)
                        return@repeat
                    }
                    if (frames > 5) {
                        // the view moved to the hold's end: the battle came as it ended, the party is where the hold put it
                        MacroLog.i("a battle came right as the hold ended: keeping (${"%.3f".format(p.x)}, ${"%.3f".format(p.y)})")
                        return p
                    }
                    MacroLog.i("a battle came during the hold without being seen: the position is unknown")
                    disturbed = true; unseen = true
                }
                // the view stood still on the way, or started late: the party was paused, or only the camera. Toward a
                // spot mid-street (a walk into a wall stands still at its end as it should) the spot is read before
                // walking more, so a stopped camera doesn't walk the party past it
                val stood = lateStart > 0 || WalkModel.lost(paused, holdMs) * t.scale >= t.minWalk
                if (!came && stood && goalMidStreet && !loose && left >= t.minWalk) {
                    val goal = walked(l, pBefore, right, leftBefore)
                    val read = seen(ctx, l, listOf(p, goal), "the view stood still") { AreaNav.look(ctx, why = "the view stood still: the minimap read was not clear") { emptyList() }.candidates.filter { segOf(l, it) != null }
                        .minByOrNull { abs(it.x - p.x) + 2 * abs(it.y - p.y) } }
                    val rest = read?.takeIf { l.sameRoad(segOf(l, it), segOf(l, goal)!!) }
                        ?.let { leftAfterStill(goal.x, it.x, dir, abs(goal.x - p.x)) }
                    if (rest == null) {
                        // nothing to go by: walking more could overshoot, so the spot is left unsure (stairs read the map first)
                        MacroLog.i("hold ${if (right) "R" else "L"} $holdMs: the view stood still and the spot can't be read: not walking more")
                        disturbed = true
                        return goal
                    }
                    p = l.snap(segOf(l, read!!)!!, read.x)
                    if (rest < t.minWalk || walkedAgain) { readAtEnd = true; return p }
                    walkedAgain = true
                    MacroLog.i("hold ${if (right) "R" else "L"} $holdMs: the map shows ${"%.3f".format(rest)} still to walk after the still view")
                    left = rest
                    holdMs = askFor(t, left)
                    return@repeat
                }
                // only a rough position is needed: walk what the pause took, once, with no look
                if (!came && loose && WalkModel.lost(paused, holdMs) * t.scale >= t.minWalk && left >= t.minWalk) {
                    if (walkedAgain) return p
                    walkedAgain = true
                    holdMs = askFor(t, left)
                    return@repeat
                }
                // the party started walking late: that time was taken off the walk, so walk it now (no stop short)
                if (!came && lateStart > 0 && left >= t.minWalk) {
                    MacroLog.i("hold ${if (right) "R" else "L"} $holdMs: walking the ${lateStart}ms the late start took")
                    Stick.walk(ctx, if (right) 1.0 else -1.0, strokeFor(t, left))
                    table.at = walked(l, table.at, right, left)
                    ctx.wait(0.4)
                    if (fight()) { disturbed = true; unseen = true; return p }
                    return walked(l, p, right, left)
                }
                return p
            }
            // only a rough position is needed: a still view is taken as a pause once and the rest is held again with no
            // map look (else the map is read below, since a stopped camera looks the same)
            if (!battle && why == "view stood still" && spans != null && loose && !walkedAgain && left >= t.minWalk) {
                walkedAgain = true
                MacroLog.i("walk ${if (right) "right" else "left"} stood still after ${walkedMs}ms of $holdMs with no battle: " +
                    "walking the ${"%.3f".format(left)} left (rough position: no map look)")
                holdMs = askFor(t, left)
                return@repeat
            }
            if (!battle && why == "view stood still" && loose) {
                MacroLog.i("walk ${if (right) "right" else "left"} stood still after ${walkedMs}ms of $holdMs with no battle (rough position: no map look)")
                return p
            }
            if (!battle && why == "view stood still" && cameraEdge && !goalMidStreet && ctx.find("field_menu_button") != null) {
                stallHook?.invoke(p)
                if (reached() || left < t.minWalk) return p
                // the goal is the street's end, so holding past it does no harm: the late start's time on top
                MacroLog.i("walk ${if (right) "right" else "left"}: the view stopped at the map's edge; walking on to the street's end (${"%.3f".format(left)} left), no look")
                Stick.walk(ctx, if (right) 1.0 else -1.0, strokeFor(t, left) + NORMAL_START_MS)
                table.at = walked(l, table.at, right, left)
                ctx.wait(0.4)
                if (fight()) { disturbed = true; unseen = true; return p }
                return walked(l, p, right, left)
            }
            if (!battle && why == "view stood still") {
                // no battle: the party walked into a wall, or the camera stopped at the map's edge while
                // the party walks on. Read the spot on the map; hold on for the rest only when it's short
                val look = { seen(ctx, l, listOf(p), "stood still") { AreaNav.look(ctx, why = "stood still: the minimap read was not clear") { emptyList() }.candidates.filter { segOf(l, it) != null }
                    .minByOrNull { abs(it.x - p.x) + 2 * abs(it.y - p.y) } } }
                var seen = look()
                val cleared = stallHook?.invoke(seen ?: p) == true
                // no party marker: a battle that is starting hides it. Fight it first, then read again
                if (seen == null && fight()) {
                    MacroLog.i("walk ${if (right) "right" else "left"} stood still: no party marker, a battle was starting; fought it, reading the map again")
                    disturbed = true
                    seen = look()
                }
                MacroLog.i("walk ${if (right) "right" else "left"} stood still after ${walkedMs}ms of $holdMs with no battle; the map shows ${seen?.let { "x ${"%.3f".format(it.x)}" } ?: "no marker"}")
                if (seen == null) return p
                val s = segOf(l, seen)!!
                p = l.snap(s, seen.x)
                // the "!" the walk opened was the chest it was going to: no rest of the hold
                if (reached()) { readAtEnd = true; return p }
                val atEnd = !cleared && (if (right) p.x >= l.hi(s) - t.minWalk else p.x <= l.lo(s) + t.minWalk)
                if (atEnd) { readAtEnd = true; return p }
                // not at the street's end: the camera stopped, the party didn't; hold the rest, watching for a battle
                // like any other hold (a battle in this part is fought, and the spot after it is read, never assumed)
                val rest = restOfHold(t, ms, from, p)
                if (rest < t.minWalk || depth >= 1) { readAtEnd = true; return p }
                MacroLog.i("holding the rest (${"%.3f".format(rest)}) watched for a battle")
                return holdAt(ctx, l, t, p, right, t.holdMs(rest).toLong(), fight, depth + 1, table)
            }
            // a battle seen during the hold stopped the party where the view stopped: the spot is followed
            // well enough (see above); anything else leaves it less sure
            disturbed = true
            MacroLog.i("walk ${if (right) "right" else "left"} stopped after ${walkedMs}ms of $holdMs" +
                (if (battle) " (battle)" else if (res.cancelled) " (gesture cancelled)" else "") +
                "; ${"%.3f".format(left.coerceAtLeast(0.0))} left from (${"%.3f".format(p.x)}, ${"%.3f".format(p.y)})")
            if (!battle && res.cancelled && ++cancels >= 2) {
                // the system keeps cancelling the watched hold: hold the rest in one plain stroke
                if (left >= t.minWalk) {
                    Stick.walk(ctx, if (right) 1.0 else -1.0, strokeFor(t, left))
                    table.at = walked(l, table.at, right, left)
                    ctx.wait(0.4)
                    fight()
                    p = walked(l, p, right, left)
                }
                return p
            }
            if (estimated) {
                MacroLog.i("no walking frame before the flash at ${res.stoppedAtMs}ms: the walk is estimated at ${walkedMs}ms")
                if (goalMidStreet) {
                    // the goal is mid-street (a fish, a sparkle, a jar), not a wall that corrects an error: read the real spot once
                    val seen = seen(ctx, l, listOf(p), "after an estimated walk") { AreaNav.look(ctx, why = "after an estimated walk: the minimap read was not clear") { emptyList() }.candidates.filter { segOf(l, it) != null }
                        .minByOrNull { abs(it.x - p.x) + 2 * abs(it.y - p.y) } }
                    val s = seen?.let { segOf(l, it) }
                    if (seen != null && s != null && s == goalSeg) {
                        p = l.snap(s, seen.x)
                        left = (goalRaw - p.x) * (if (right) 1 else -1)
                        MacroLog.i("the map shows x ${"%.3f".format(p.x)}, ${"%.3f".format(left.coerceAtLeast(0.0))} left")
                    }
                }
            }
            if (left < t.minWalk) return p
            holdMs = askFor(t, left)
        }
        return p
    }

    /** What [watchedWalk] saw: ms of the first and the last walking frame (0 = none seen), and whether the system cancelled the gesture. */
    data class Watched(val firstWalk: Long, val lastWalk: Long, val cancelled: Boolean,
                       /** How long the finger was down (ms). */ val heldMs: Long,
                       /** The time the slide was planned to take: the asked hold (ms). */ val slideMs: Long,
                       /** The pauses the view's scroll shows; null when not looked for or the frames can't tell. */
                       val still: List<WalkModel.Still>? = null) {
        /** Ms not walked at the start: by the scroll, else by a late first walking frame. */
        val lateStart: Long get() = if (still != null) still.firstOrNull { it.fromMs == 0L }?.toMs ?: 0L
            else if (firstWalk > LATE_START_MS) firstWalk - NORMAL_START_MS else 0L
    }

    /**
     * One stick hold right/left for [ms] (the gesture of [Stick.walk]), watching only for when the view still scrolled; the finger lifts at
     * once on a battle screen. No battle is fought and no map is opened here: the caller decides what a cut hold means ([cutRest])
     * and a pause ([Watched.still], looked for with [checkPause]). The view is watched for a moment after the lift.
     */
    fun watchedWalk(ctx: Context, right: Boolean, ms: Long, checkPause: Boolean = false): Watched {
        val scroll = if (checkPause) Scroll(ctx).also { it.frame(0, ctx.refresh().gray) } else null
        var first = 0L
        var last = 0L
        var baseLevel = -1.0
        var prev: org.opencv.core.Mat? = null
        var watched = 0L
        val res = ctx.hold(PRESS, Stick.end(if (right) 1.0 else -1.0), ms) { held ->
            watched = held
            val f = ctx.refresh()
            scroll?.frame(held, f.gray)
            val stepChange = prev?.let { change(it, f.gray) } ?: 0.0
            prev?.release(); prev = f.gray.clone()
            val level = org.opencv.core.Core.mean(f.gray).`val`[0]
            // (the screen brightening toward an encounter's flash moves too: not walking)
            if (stepChange >= WALK_STEP && (baseLevel < 0 || level < baseLevel + 8)) { if (last == 0L) first = held; last = held }
            baseLevel = if (baseLevel < 0) level else baseLevel * 0.9 + level * 0.1
            Battle.inBattle(ctx)
        }
        prev?.release()
        val held = maxOf(res.heldMs, watched).coerceAtMost(ms + HELD_OVER_MOST_MS)
        val full = res.stoppedAtMs == null && !res.cancelled
        if (full) noteHeld(ms, held)
        if (scroll != null) scroll.afterLift(held) else ctx.wait(AFTER_LIFT_MS / 1000.0)
        return Watched(first, last, res.cancelled, held, ms, scroll?.pauses(if (right) 1 else -1, held))
    }

    /**
     * The distance still to walk of a cut hold that should have walked [d]: [d] less what the hold-time formula gives (times the map's
     * scale and [fit]) up to the last walking frame [lastWalk] (less the battle lag and a late start) of a slide planned to take
     * [slideMs]. Never below 0.
     */
    fun cutRest(t: Table, fit: Double, d: Double, firstWalk: Long, lastWalk: Long, slideMs: Long,
                lateStart: Long = if (firstWalk > LATE_START_MS) firstWalk - NORMAL_START_MS else 0L): Double {
        val walkedMs = (lastWalk - t.lagMs - lateStart).coerceAtLeast(0L)
        return (d - WalkModel.cut(walkedMs, slideMs) * t.scale * fit).coerceAtLeast(0.0)
    }

    /** What is left of a hold of [ms] from [from] once the party is read at [at] (the camera stopped, the party walked on). */
    fun restOfHold(t: Table, ms: Long, from: Point, at: Point): Double = t.distance(ms.toDouble()) - abs(at.x - from.x)

    /**
     * The party's spot after a flick that did nothing, when the [read] one explains the miss: on the street of the stairs'
     * foot [foot], too far from the flicked-at x [at] for the stairs, and not so far from it that the read is suspect.
     */
    fun stairsMiss(l: AreaNav.Layout, foot: Point, at: Double, read: Point, offTarget: Double): Point? {
        val s = segOf(l, foot) ?: return null
        if (!l.sameRoad(segOf(l, read), s) || abs(read.x - at) <= offTarget || abs(read.x - at) > READ_JUMP) return null
        return l.snap(s, read.x)
    }

    /**
     * The first leg's start when the stored layout could not be lined up: the marker read on arrival ([seen], the one
     * nearest the stored [arrival]) when it is on the arrival's street, a little off it, and not on a stored chest (their
     * icons look like the marker). Null: the stored arrival is kept.
     */
    fun markerStart(l: AreaNav.Layout, arrival: Point, seen: List<Point>, chests: List<Point>): Point? {
        val s = segOf(l, arrival) ?: return null
        val at = seen.filter { p -> l.sameRoad(segOf(l, p), s) && chests.none { abs(it.x - p.x) < 0.008 && abs(it.y - p.y) < AreaNav.ROW_TOL } }
            .minByOrNull { abs(it.x - arrival.x) } ?: return null
        val off = abs(at.x - arrival.x)
        return if (off < 0.004 || off > READ_JUMP) null else l.snap(s, at.x)
    }
    /** A read farther than this (map x) from where the party should be is not believed. */
    private const val READ_JUMP = 0.04

    /** Where the minimap shows the party, when that's on [goal]'s street within 0.008 of it (else null). */
    private fun arrived(ctx: Context, l: AreaNav.Layout, goal: Point): Point? {
        if (MiniMap.compare) return null // the check mode trusts the area map only
        val t0 = System.currentTimeMillis()
        // (on a scrolling map the whole search runs, so a rival fit farther off can still call the read unclear)
        val tol = if (AreaNav.align != null) 0.08 else 0.03
        val m = try { MiniMap.locate(ctx, l, listOf(goal), tol) } catch (e: Exception) { MacroLog.i("minimap: ${e.message}"); null } ?: return null
        val seg = segOf(l, goal) ?: return null
        if (!l.sameRoad(segOf(l, m.at), seg) || abs(m.at.x - goal.x) >= 0.008) {
            MacroLog.i("not at the hold's goal: the minimap shows x ${"%.3f".format(m.at.x)}, goal ${"%.3f".format(goal.x)} (${System.currentTimeMillis() - t0}ms)")
            return null
        }
        return l.snap(seg, m.at.x)
    }

    /**
     * After a hold stopped on an encounter's look: true once the battle screen shows (within
     * [seconds]). False when the field's menu button has stayed for [fieldMs] with no flash: the
     * party just stands there. (The encounter's frozen field can show the menu button too, for up
     * to ~2 s before its white flash; after the flash the battle is sure, so it's waited for.)
     */
    fun awaitBattle(ctx: Context, seconds: Double = 6.0, fieldMs: Long = 2500): Boolean {
        val end = System.currentTimeMillis() + (seconds * 1000).toLong()
        var fieldSince = 0L
        var base = -1.0
        var flash = false
        while (System.currentTimeMillis() < end) {
            val f = ctx.refresh()
            if (Battle.inBattle(ctx)) return true
            val level = org.opencv.core.Core.mean(f.gray).`val`[0]
            if (base > 0 && level > 100 && level > base * 1.6) flash = true
            base = if (base < 0) level else minOf(base, level)
            val now = System.currentTimeMillis()
            if (!flash && ctx.find("field_menu_button") != null) { if (fieldSince == 0L) fieldSince = now else if (now - fieldSince >= fieldMs) return false }
            else fieldSince = 0L
            ctx.wait(0.15)
        }
        return false
    }

    /** How different two frames are (mean grey-level difference, small copies): a street change moves the whole view. */
    fun change(a: org.opencv.core.Mat, b: org.opencv.core.Mat): Double {
        val sa = org.opencv.core.Mat(); val sb = org.opencv.core.Mat(); val d = org.opencv.core.Mat()
        val size = org.opencv.core.Size(a.cols() / 8.0, a.rows() / 8.0)
        org.opencv.imgproc.Imgproc.resize(a, sa, size, 0.0, 0.0, org.opencv.imgproc.Imgproc.INTER_AREA)
        org.opencv.imgproc.Imgproc.resize(b, sb, size, 0.0, 0.0, org.opencv.imgproc.Imgproc.INTER_AREA)
        org.opencv.core.Core.absdiff(sa, sb, d)
        val v = org.opencv.core.Core.mean(d).`val`[0]
        listOf(sa, sb, d).forEach { it.release() }
        return v
    }
}
