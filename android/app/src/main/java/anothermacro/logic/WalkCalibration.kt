package anothermacro.logic

import macroforge.*
import macroforge.logic.Parts
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign

/**
 * The `calibrate_walk` step (macro calibrate-walk): walks back and forth on one long street and
 * checks, for every walk, how well the time the finger was really down predicts where the party
 * ends ([walked]). Where the party is comes from the area map (the truth). The view's scroll over
 * time ([ScrollMeter]) shows a walk during which the game paused ([pauses]), and the end point is
 * then corrected by the distance the pause cost ([corrected]); no map is read for that.
 * Each walk is logged and saved in the run's trail (`calib_walk`); the outcome scores the random
 * goals of the last part.
 *
 * Parts (options from, to): 1 holds (hold times), 2 swipes (swipe length, slow and quick slide),
 * 3 stroke (the watched hold against one unbroken stroke), 4 goals (random spots, a short closing
 * step when a pause was noticed), 5 freezes (walks to random spots timed to cross the next pause
 * the game is expected to make, [PERIOD_MS] after the last one, with a screenshot during one).
 *
 * The party stays within `span` of where it started. Positions are area-map x (fraction of the
 * screen width); scroll is in screen widths, positive to the right.
 */
object WalkCalibration {
    val PARTS = listOf(listOf("holds"), listOf("swipes"), listOf("stroke"), listOf("goals"), listOf("freezes"))

    private val HOLD_MS = listOf(100L, 250L, 500L, 1000L, 2000L, 4000L, 6000L)
    private val REACHES = listOf(0.05, 0.10, 0.15, 0.20)
    private const val SWIPE_MS = 1500L
    private const val STROKE_MS = 2000L
    /** A quick slide is over in this long; the finger then stays still. */
    private const val QUICK_MS = 80L
    private const val MIN_GOAL = 0.01
    private const val MAX_GOAL = 0.12
    /** A walk this long (map) or longer counts toward the screens-per-map-width scale and the town's scale. */
    private const val SCALE_MIN = 0.015

    // the hold-time formula: map units per second held, lost per second of slide (at the usual reach), lost per hold
    private const val PER_HELD_S = 0.0292
    private const val PER_SLIDE_S = 0.0050
    private const val PER_HOLD = 0.0023
    /** How much longer than asked the finger stays down, before any walk was timed (ms). */
    private const val LATE_MS = 300L

    /** The two bounds a goal walk's prediction is scored by (map). */
    const val NEAR = 0.003
    const val FAR = 0.005
    /** A walk that ends this much before its prediction stopped short. */
    const val SHORT = 0.010
    // --- a pause in the middle of a walk ---
    /** The view moves once it has scrolled this far (screen widths). */
    private const val MOVE = 0.02
    /** A view that starts to move later than this was paused at the start (ms). */
    private const val START_MAX_MS = 900L
    /** How long after the finger starts to matter the view starts to move (ms): a late start was paused until this long before it. */
    private const val LAG_MS = 200L
    /** The view standing still for longer than this is a pause (ms). */
    private const val STILL_MS = 900L
    /** Standing still: the scroll changes by no more than this, plus [STILL_DRIFT] a second. */
    private const val STILL_SCROLL = 0.012
    private const val STILL_DRIFT = 0.015
    /** A view still for this long at the lift, and not scrolling on after it, was paused (ms). */
    private const val TAIL_MS = 150L
    /** A walk held this long whose view never moved, also after the lift, was paused all of it (ms). */
    private const val DEAD_MS = 200L
    /** The frames after the lift go on at least until this long after the press, for a short walk's view to start (ms). */
    private const val SEEN_BY_MS = 800L
    /** The stick is at full speed once the slide passes this share of its planned time. */
    private const val RAMP = 2 * PER_SLIDE_S / PER_HELD_S
    /** No frame for this long while the finger is down: a pause can't be told. */
    private const val GAP_MS = 500L
    /** A scroll read this unsure on most frames says nothing. */
    private const val MIN_CONFIDENCE = 0.2
    /** The game's pauses come about this far apart, and last about [PAUSE_MS]. */
    private const val PERIOD_MS = 60_000L
    private const val PAUSE_MS = 1700L
    /** A timed walk starts this long before the next expected pause. */
    private const val LEAD_MS = 2200L
    /** How many screenshots a run takes during a pause. */
    private const val PAUSE_SHOTS = 2
    /** The most closing walks for one goal. */
    private const val CLOSINGS = 3
    /** This many looks in a row with no marker on the street stop the run. */
    private const val OFF_ROW_MAX = 4
    /** A closing walk that moved less than this did not move. */
    private const val STUCK = 0.003
    /** Two blobs this close are the same spot. */
    private const val SAME = 0.003
    /** The short walk that shows which blob is the party, and the most it can move it. */
    private const val FIRST_WALK_MS = 700L
    private const val FIRST_WALK_MAX = 0.05
    /** An icon's spot is believed to be the party only when nothing else is this close to the prediction. */
    private const val ICON_DOUBT = 0.02
    /** A party this close to its street's end stands at the wall. */
    private const val WALL = 0.004

    /** One walk: [dir] 1 right, -1 left; [scroll] in screen widths (null: unsure or not watched); [raw] is [walked] unscaled. */
    data class Sample(
        val test: String, val dir: Int, val askedMs: Long, val heldMs: Long, val scroll: Double?,
        val before: Double, val after: Double, val raw: Double = 0.0,
    ) {
        val moved: Double get() = (after - before) * dir
    }

    /** One random goal: how far the prediction was off, and what was seen of a short stop. */
    data class Goal(
        /** |the macro's own end point - area map| after the first walk */ val error: Double,
        /** the area map shows it ended more than [SHORT] before the formula's prediction */ val short: Boolean,
        /** a pause was noticed in the first walk */ val noticed: Boolean,
        /** |goal - area map| at the end, after any closing step */ val miss: Double,
        /** the frames could not tell whether the walk paused */ val unsure: Boolean = false,
    )

    /** A part of the walk, in ms of the finger's time, in which the party stood although the finger was down. */
    data class Still(val fromMs: Long, val toMs: Long)

    /**
     * The pauses of one walk. [track] is (ms since the press, screen widths scrolled), [dir] 1 right and -1 left,
     * [heldMs] how long the finger was down. A walk paused when the view starts to move later than [START_MAX_MS]
     * (paused until [LAG_MS] before it moved), or stands still longer than [STILL_MS] on the way (the longest such span).
     *
     * A walking view scrolls on after the finger lifts, so the frames after [heldMs] also tell a pause that ran into
     * the lift: the view stood for [TAIL_MS] or more and does not scroll on. A view that never moved, before or after
     * the lift, was paused for the whole walk. With no frame after the lift neither is claimed.
     */
    fun pauses(track: List<Pair<Long, Double>>, dir: Int, heldMs: Long): List<Still> {
        val down = track.filter { it.first <= heldMs }
        val after = track.filter { it.first > heldMs }
        var low = Double.MAX_VALUE
        var first = -1
        var start = 0.0
        for (i in down.indices) {
            val s = down[i].second * dir
            low = min(low, s)
            if (s - low > MOVE) {
                first = i
                val t = down[i].first.toDouble()
                start = if (i == 0) t else {
                    val (t0, s0) = down[i - 1]
                    val before = s0 * dir
                    if (s > before) t0 + (low + MOVE - before).coerceAtLeast(0.0) / (s - before) * (t - t0) else t
                }
                break
            }
        }
        if (first < 0) {
            val dead = heldMs >= DEAD_MS && after.isNotEmpty() && track.maxOf { it.second * dir } - track.minOf { it.second * dir } <= MOVE
            return if (heldMs > START_MAX_MS || dead) listOf(Still(0, heldMs)) else emptyList()
        }
        val found = ArrayList<Still>()
        if (start > START_MAX_MS) found += Still(0, Math.round(start) - LAG_MS)
        var longest: Still? = null
        for (a in first until down.size) for (b in a + 1 until down.size) {
            val ms = down[b].first - down[a].first
            if (abs(down[b].second - down[a].second) <= STILL_SCROLL + STILL_DRIFT * ms / 1000.0 &&
                ms > (longest?.let { it.toMs - it.fromMs } ?: STILL_MS)) longest = Still(down[a].first, down[b].first)
        }
        longest?.let { found += it }
        val end = down.last()
        if (after.isEmpty() || after.any { (it.second - end.second) * dir >= MOVE }) return found
        var a = down.lastIndex
        while (a > first && abs(end.second - down[a - 1].second) <= STILL_SCROLL + STILL_DRIFT * (end.first - down[a - 1].first) / 1000.0) a--
        val from = max(down[a].first, found.lastOrNull()?.toMs ?: 0L)
        if (heldMs - from >= TAIL_MS) found += Still(from, heldMs)
        return found
    }

    /** Whether the frames are too few to tell a pause: a long gap while the finger was down, or a scroll that was rarely clear. */
    fun unsure(track: List<Pair<Long, Double>>, heldMs: Long, confidence: Double): Boolean {
        val times = track.map { it.first }.filter { it <= heldMs } + heldMs
        return confidence < MIN_CONFIDENCE || times.size < 3 || times.zipWithNext().any { (a, b) -> b - a > GAP_MS }
    }

    /** Map units the formula's stick covers in the first [ms] of a walk whose slide was planned to take [slideMs]. */
    private fun covered(ms: Long, slideMs: Long): Double {
        val ramp = RAMP * slideMs
        return PER_HELD_S / 1000.0 * (if (ms < ramp) ms * ms / (2 * ramp) else ms - ramp / 2)
    }

    /** [predicted] minus what the [still] parts would have walked (in a town of [scale]); never behind [before]. */
    fun corrected(before: Double, predicted: Double, dir: Int, still: List<Still>, slideMs: Long, scale: Double): Double {
        val lost = still.sumOf { covered(it.toMs, slideMs) - covered(it.fromMs, slideMs) } * scale
        return predicted - dir * min(lost, max(0.0, (predicted - before) * dir))
    }

    /** When to start a walk that crosses the next pause: [LEAD_MS] before it, the pauses [PERIOD_MS] apart after [anchor] (ms). */
    fun nextStart(anchor: Long, now: Long): Long {
        var at = anchor + PERIOD_MS - LEAD_MS
        while (at < now) at += PERIOD_MS
        return at
    }

    // --- the parts that need no phone ----------------------------------------------------
    /**
     * Map units walked: [heldMs] is how long the finger was really down, [slideMs] how long the
     * slide was planned to take and [reach] how far it went (the stick slides over the whole
     * planned time, so lifting early walks less).
     */
    fun walked(heldMs: Long, slideMs: Long, reach: Double = Stick.REACH): Double =
        max(0.0, PER_HELD_S * heldMs / 1000.0 - PER_SLIDE_S * (slideMs / 1000.0) * (Stick.REACH / reach) - PER_HOLD)

    /** The hold time to ask for [d] map units when the finger stays down [lateMs] longer than asked, in a town of [scale]. */
    fun askMs(d: Double, lateMs: Long, scale: Double): Long =
        max(100L, Math.round((d / scale + PER_HOLD - PER_HELD_S * lateMs / 1000.0) / (PER_HELD_S - PER_SLIDE_S) * 1000.0))

    /** The town's measured scale on top of the formula: the median over walks that did not stop short (1 with under 3 of them). */
    fun townScale(samples: List<Sample>, fallback: Double = 1.0): Double {
        val ratios = samples.filter { it.raw >= SCALE_MIN }.map { it.moved / it.raw }.filter { it in 0.85..1.15 }
        return if (ratios.size < 3) fallback else median(ratios)!!
    }

    /** The marker nearest the [predicted] spot (fixed gold icons lie along the street too). */
    fun pick(candidates: List<Point>, predicted: Double, icons: List<Point> = emptyList()): Point? {
        val free = candidates.filter { c -> icons.none { same(it, c) } }.minByOrNull { abs(it.x - predicted) }
        if (free != null && abs(free.x - predicted) < ICON_DOUBT) return free
        return candidates.minByOrNull { abs(it.x - predicted) }
    }

    /**
     * The party among the gold blobs of two looks with a short walk toward [dir] between them: the one that moved that
     * way along its street. Blobs that stayed where they were are map icons. Null when none moved.
     */
    fun walker(before: List<Point>, after: List<Point>, dir: Int): Point? =
        after.filter { a -> before.none { same(it, a) } }.mapNotNull { a ->
            before.filter { abs(it.y - a.y) < AreaNav.ROW_TOL && (a.x - it.x) * dir in SAME..FIRST_WALK_MAX }
                .minOfOrNull { (a.x - it.x) * dir }?.let { a to it }
        }.minByOrNull { it.second }?.first

    /** The blobs found at the same spot in both looks. */
    fun icons(before: List<Point>, after: List<Point>): List<Point> = after.filter { a -> before.any { same(it, a) } }

    private fun same(a: Point, b: Point) = abs(a.x - b.x) < SAME && abs(a.y - b.y) < SAME

    /** Whether the party stands at the end of its street from [x1] to [x2], walking [dir]. */
    fun atWall(x: Double, x1: Double, x2: Double, dir: Int): Boolean = if (dir > 0) x >= x2 - WALL else x <= x1 + WALL

    /** The goals' result line: normal walks against the two bounds, then the short stops. */
    fun score(goals: List<Goal>): String {
        val normal = goals.filter { !it.short }
        val short = goals.filter { it.short }
        val good = short.count { it.noticed && it.miss <= FAR + 1e-9 }
        return "normal walks ${normal.count { it.error <= NEAR + 1e-9 }}/${normal.size} within 0.003 (gate 80 of 100), " +
            "${normal.count { it.error <= FAR + 1e-9 }}/${normal.size} within 0.005 (gate 99 of 100); " +
            "short stops ${short.size} (gate at least 15), $good noticed and ended within 0.005 without the area map (gate all), " +
            "${short.count { it.noticed && it.error <= FAR + 1e-9 }} end points within 0.005 before any closing step; " +
            "${normal.count { it.noticed }} false alarms (gate at most 5 in 100), ${goals.count { it.unsure }} unsure"
    }

    fun median(v: List<Double>): Double? {
        if (v.isEmpty()) return null
        val s = v.sorted()
        return if (s.size % 2 == 1) s[s.size / 2] else (s[s.size / 2 - 1] + s[s.size / 2]) / 2
    }

    /** Screen widths the view scrolls for one map width, from the walks long enough to tell. */
    fun screensPerMap(samples: List<Sample>): Double? =
        median(samples.filter { it.scroll != null && it.moved >= SCALE_MIN }.map { it.scroll!! * it.dir / it.moved })?.takeIf { it > 0 }

    /** Random goal distances between [MIN_GOAL] and what fits in the range. */
    fun goals(n: Int, span: Double, seed: Long = 1): List<Double> {
        val top = max(MIN_GOAL, min(MAX_GOAL, 2 * span * 0.9))
        val r = java.util.Random(seed)
        return List(n) { MIN_GOAL + r.nextDouble() * (top - MIN_GOAL) }
    }

    /**
     * How far to walk the other way first, so that [need] fits going [dir] from [x] inside
     * [lo]..[hi] (0: it fits as it is; null: the range is too short for it).
     */
    fun backUp(x: Double, lo: Double, hi: Double, dir: Int, need: Double): Double? {
        if (need > hi - lo) return null
        val room = if (dir > 0) hi - x else x - lo
        return if (room >= need) 0.0 else min(need - room, if (dir > 0) x - lo else hi - x).coerceAtLeast(0.0)
    }

    private fun f3(v: Double?) = v?.let { "%.3f".format(Locale.ROOT, it) } ?: "?"

    // --- the run ---------------------------------------------------------------------------
    fun run(ctx: Context): String {
        val parsed = Parts.parse(ctx.params.filterKeys { it == "from" || it == "to" }, PARTS)
        val parts = parsed.range ?: return "failed: ${parsed.error}"
        val span = ctx.double("span").coerceIn(0.03, 0.3)
        val reps = ctx.int("reps").coerceIn(1, 20)
        val goalCount = ctx.int("goals").coerceIn(1, 300)
        AreaNav.align = null
        val freezes = ctx.int("freezes").coerceIn(0, 60)
        return Run(ctx, Route.table(ctx), span).go(parts.from..parts.to, reps, goalCount, freezes)
    }

    private class Run(val ctx: Context, val table: Route.Table, val span: Double) {
        private val samples = ArrayList<Sample>()
        private var x = 0.0
        private var rowY = 0.0
        private var lo = 0.0
        private var hi = 1.0
        /** The streets the first area map look showed, for the walls. */
        private var layout: AreaNav.Layout? = null
        private var street: AreaNav.Seg? = null
        /** [x] was read after the last walk. */
        private var fresh = false
        private var walls = 0
        private var misreads = 0
        private var skipped = 0
        private var unclear = 0
        /** When the game's last pause began (ms, the phone's clock): null until one was noticed. */
        private var anchor: Long? = null
        private var shots = 0
        private val results = ArrayList<Goal>()

        /** Gold blobs that don't move with the party. */
        private var fixed = emptyList<Point>()

        fun go(parts: IntRange, reps: Int, goalCount: Int, freezes: Int): String {
            val first = look() ?: return "failed: the area map is blocked"
            layout = first.streets()
            // gold map icons look like the party marker: walk a little and see which blob moved
            var seen = first.candidates
            var party: Point? = null
            for (dir in listOf(1, -1)) {
                Stick.walk(ctx, dir.toDouble(), FIRST_WALK_MS)
                ctx.wait(0.5)
                stopOnBattle()
                val now = look()?.candidates ?: return "failed: the area map is blocked"
                party = walker(seen, now, dir)
                fixed = icons(seen, now)
                MacroLog.i("calibration: markers ${list(seen)} -> ${list(now)}; party ${f3(party?.x)}, ${f3(party?.y)}")
                if (party != null) break
                seen = now
            }
            if (party == null) return "failed: no marker moved with the party (start on the field, on a long street of a town)"
            x = party.x; rowY = party.y; fresh = true
            street = layout?.let { Route.segOf(it, party) }
            lo = max(0.02, x - span); hi = min(0.98, x + span)
            street?.let { lo = max(lo, it.x1 + 1.5 * WALL); hi = min(hi, it.x2 - 1.5 * WALL) }
            MacroLog.i("calibration: party at (${f3(x)}, ${f3(rowY)}), walking between x ${f3(lo)} and ${f3(hi)}; " +
                (street?.let { "street from ${f3(it.x1)} to ${f3(it.x2)}" } ?: "its street was not read: no wall check"))
            for (part in parts) {
                MacroLog.status("Calibration: ${PARTS[part][0]}")
                when (part) {
                    0 -> holds(reps)
                    1 -> swipes(reps)
                    2 -> strokes(reps)
                    3 -> goalWalks(goalCount)
                    4 -> freezeWalks(freezes)
                }
            }
            val k = screensPerMap(samples)
            return "calibration: " + (if (results.isEmpty()) "" else "goals: ${score(results)}; ") +
                "town scale ${f3(townScale(samples))}, ${k?.let { "%.1f".format(Locale.ROOT, it) } ?: "?"} screen widths per map width, " +
                "finger down ${late()} ms longer than asked (median); " +
                "${samples.size} walks, $walls ended at a wall, $misreads wrong marker reads, $skipped left out, scroll unclear on $unclear"
        }

        private fun late(): Long = median(samples.filter { it.test != "stroke" }.map { (it.heldMs - it.askedMs).toDouble() })?.toLong() ?: LATE_MS

        private fun holds(reps: Int) {
            var dir = 1
            for (rep in 1..reps) for (ms in HOLD_MS) repeat(2) {
                timed("hold $ms", dir, ms, Stick.REACH, "chained")
                dir = -dir
            }
            summary("hold ")
        }

        private fun swipes(reps: Int) {
            var dir = 1
            for (reach in REACHES) for (kind in listOf("slow", "quick")) repeat(reps) {
                timed("swipe ${(reach * 100).toInt()}% $kind", dir, SWIPE_MS, reach, if (kind == "slow") "chained" else "quick")
                dir = -dir
            }
            summary("swipe ")
        }

        private fun strokes(reps: Int) {
            var dir = 1
            repeat(reps * 2) {
                timed("chained", dir, STROKE_MS, Stick.REACH, "chained")
                timed("stroke", dir, STROKE_MS, Stick.REACH, "stroke")
                dir = -dir
            }
            summary("chained")
            summary("stroke")
        }

        /** Median distance and its spread for each test whose name starts with [prefix]. */
        private fun summary(prefix: String) {
            samples.filter { it.test.startsWith(prefix) }.groupBy { it.test }.forEach { (test, list) ->
                val d = list.map { it.moved }
                MacroLog.i("calibration $test: ${list.size} walks, median ${f3(median(d))} map, from ${f3(d.min())} to ${f3(d.max())}, " +
                    "median scroll ${f3(median(list.mapNotNull { s -> s.scroll?.let { it * s.dir } }))} screens")
            }
        }

        /** A walk of a set time; one that ends at a wall or can't be read is left out. */
        private fun timed(test: String, dir: Int, ms: Long, reach: Double, kind: String) {
            if (!makeRoom(dir, walked(ms + late(), ms, reach) * 1.2)) { skipped++; MacroLog.i("calibration $test: the range is too short for it, left out"); return }
            val before = x
            val w = walk(dir, ms, reach, kind)
            val raw = walked(w.heldMs, w.slideMs, reach)
            val predicted = before + dir * raw * townScale(samples)
            val believed = corrected(before, predicted, dir, w.still, w.slideMs, townScale(samples))
            val after = readAfter(before, dir, predicted, believed) ?: return
            val wall = wallAt(after, dir)
            report(test, dir, w, before, after, predicted, believed, null, if (wall) "wall" else null)
            if (!wall && w.still.isNotEmpty()) noticed(w)
            if (!wall && w.still.isEmpty()) samples += Sample(test, dir, ms, w.heldMs, w.scroll, before, after, raw)
        }

        private fun warmUp() {
            // the town's scale and the finger's lateness come from timed walks: make some when this run had none
            var dir = 1
            var tries = 0
            while (samples.count { it.raw >= SCALE_MIN } < 3 && tries < 8) {
                timed("warmup", dir, if (tries % 2 == 0) 1500 else 3000, Stick.REACH, "chained")
                dir = -dir; tries++
            }
        }

        /** The longest goal the range (walls cut it) has room for. */
        private fun room() = min(span, (hi - lo) / 2)

        private fun goalWalks(n: Int) {
            warmUp()
            var dir = 1
            var attempts = 0
            var normal = 0
            val list = goals(n * 2, room())
            // the gate counts normal walks; short stops come on top
            while (normal < n && attempts < list.size) {
                val result = goal(dir, list[attempts++]) ?: continue
                results += result
                if (!result.short) normal++
                dir = -dir
            }
        }

        /** [n] walks as long as the range allows, each started just before the game's next expected pause. */
        private fun freezeWalks(n: Int) {
            warmUp()
            var dir = 1
            var done = 0
            var attempts = 0
            val search = goals(40, room(), seed = 2)
            var searched = 0
            while (done < n && attempts < n * 2 + search.size) {
                attempts++
                if (anchor == null) {
                    // no pause seen yet: walk until one is noticed
                    if (searched >= search.size) { MacroLog.i("calibration freezes: no pause seen in ${search.size} walks"); return }
                    val result = goal(dir, search[searched++]) ?: continue
                    results += result
                } else {
                    val result = goal(dir, room(), timed = true) ?: continue
                    results += result
                    done++
                }
                dir = -dir
            }
        }

        /**
         * One random goal [d] map units away, going [dir]; null when it does not count (no room, a wall, a wrong
         * read, a screenshot taken during it). A [timed] one waits to cross the next expected pause.
         */
        private fun goal(dir: Int, d: Double, timed: Boolean = false): Goal? {
            if (!makeRoom(dir, d * 1.2)) { skipped++; return null }
            val pause = anchor
            if (timed && pause != null) {
                val wait = nextStart(pause, System.currentTimeMillis()) - System.currentTimeMillis()
                MacroLog.status("Calibration: waiting ${wait / 1000} s to walk across the next pause")
                ctx.waitExact(wait.coerceAtLeast(0))
                MacroLog.status("Calibration: freezes")
            }
            val scale = townScale(samples)
            val before = x
            val target = before + dir * d
            val ask = askMs(d, late(), scale)
            val w = walk(dir, ask, Stick.REACH, "chained", shoot = true)
            val raw = walked(w.heldMs, w.slideMs)
            val predicted = before + dir * raw * scale
            // where the macro itself believes the party is; the area map below only measures
            val first = corrected(before, predicted, dir, w.still, w.slideMs, scale)
            val after = readAfter(before, dir, predicted, first) ?: return null
            var wall = wallAt(after, dir)
            report("goal", dir, w, before, after, predicted, first, target, if (wall) "wall" else if (w.shot) "screenshot" else null)
            if (!wall && w.still.isNotEmpty()) noticed(w)
            if (!wall && !w.shot && w.still.isEmpty()) samples += Sample("goal", dir, ask, w.heldMs, w.scroll, before, after, raw)
            var end = after
            var leg = w
            var believed = first
            var closings = 0
            while (!wall && leg.still.isNotEmpty() && (target - believed) * dir > FAR && closings++ < CLOSINGS) {
                val from = end
                leg = walk(dir, askMs((target - believed) * dir, late(), scale), Stick.REACH, "chained")
                val expected = believed + dir * walked(leg.heldMs, leg.slideMs) * scale
                believed = corrected(believed, expected, dir, leg.still, leg.slideMs, scale)
                end = readAfter(from, dir, expected, believed) ?: return null
                // a closing walk that does not move the party, with no pause, has found a wall the street's drawing did not show
                val stuck = leg.still.isEmpty() && abs(end - from) < STUCK && abs(expected - from) > FAR
                if (stuck) {
                    walls++
                    if (dir > 0) hi = min(hi, end - 1.5 * WALL) else lo = max(lo, end + 1.5 * WALL)
                }
                wall = stuck || wallAt(end, dir)
                report("closing", dir, leg, from, end, expected, believed, target, if (wall) "wall" else null)
                if (!wall && leg.still.isNotEmpty()) noticed(leg)
            }
            if (wall || w.shot) return null
            return Goal(abs(first - after), (predicted - after) * dir > SHORT, w.still.isNotEmpty(), abs(target - end), w.unsure)
        }

        private fun wallAt(at: Double, dir: Int): Boolean {
            val s = street ?: return false
            return atWall(at, s.x1, s.x2, dir).also { if (it) walls++ }
        }

        private fun report(test: String, dir: Int, w: Walked, before: Double, after: Double, predicted: Double,
                           believed: Double, goal: Double?, left: String?) {
            val still = w.still.joinToString(" ") { "${it.fromMs}-${it.toMs}" }
            MacroLog.i("calibration $test ${if (dir > 0) "R" else "L"}: asked ${w.askedMs} ms, held ${w.heldMs} ms, scroll ${f3(w.scroll)}, " +
                "x ${f3(before)} -> ${f3(after)}, predicted ${f3(predicted)}, off by ${f3(abs(believed - after))}" +
                (goal?.let { ", goal ${f3(it)}" } ?: "") +
                (if (still.isNotEmpty()) ", paused $still ms, corrected to ${f3(believed)}" else "") +
                (if (w.unsure) ", unsure (too few frames)" else "") + (left?.let { ", $it (left out)" } ?: ""))
            Trail.event(ctx, "calib_walk", "test" to test, "dir" to dir, "asked" to w.askedMs, "held" to w.heldMs, "slide" to w.slideMs,
                "scroll" to w.scroll, "track" to w.track, "before" to before, "after" to after, "predicted" to predicted,
                "goal" to goal, "paused" to still.ifEmpty { null }, "corrected" to believed, "unsure" to w.unsure, "left" to left,
                "markers" to markers)
            if (w.unsure) unclear++
        }

        /** Back up (not measured) until [need] fits going [dir]; false when the range is too short. */
        private fun makeRoom(dir: Int, need: Double): Boolean {
            if (!fresh && readAfter(x, 0, x, x) == null) return false
            val back = backUp(x, lo, hi, dir, need) ?: return false
            if (back < table.minWalk) return true
            val ms = askMs(back, late(), townScale(samples))
            val from = x
            Stick.walk(ctx, -dir.toDouble(), ms)
            ctx.wait(0.5)
            stopOnBattle()
            fresh = false
            return readAfter(from, -dir, from - dir * back, from - dir * back) != null
        }

        private class Walked(
            val askedMs: Long, val heldMs: Long, val slideMs: Long, val scroll: Double?,
            /** the scroll over time while the finger was down and just after, "ms:screen widths" */ val track: String,
            val still: List<Still> = emptyList(),
            val unsure: Boolean = false,
            /** a screenshot was taken while it walked, which disturbs the frames */ val shot: Boolean = false,
            /** when the finger went down (ms, the phone's clock) */ val down: Long = 0,
        )

        /**
         * One walk. [kind]: "chained" (watched hold), "quick" (the finger slides at once, then stays), "stroke"
         * (one unbroken gesture, nothing watched).
         */
        private fun walk(dir: Int, ms: Long, reach: Double, kind: String, shoot: Boolean = false): Walked {
            val press = Stick.PRESS
            val end = Point(press.x + reach * dir, press.y)
            fresh = false
            if (kind == "stroke") {
                ctx.drag(press, end, ms)
                ctx.wait(0.5)
                stopOnBattle()
                return Walked(ms, ms, ms, null, "")
            }
            val meter = ScrollMeter(ScrollMeter.openCv)
            val track = ArrayList<Pair<Long, Double>>()
            fun frame(t: Long) {
                meter.add(ScrollMeter.gray(ctx.refresh().gray))
                track += t to meter.walked
            }
            frame(0)
            var battle = false
            var seen = 0L
            var shot = false
            var down = 0L
            val watch: (Long) -> Boolean = {
                seen = it
                frame(it)
                down = System.currentTimeMillis() - it
                if (shoot && !shot && shots < PAUSE_SHOTS && pauses(track, dir, it).any { p -> p.toMs >= it - 100 }) {
                    shot = true; shots++
                    screenshot(it)
                }
                if (Battle.inBattle(ctx)) { battle = true; true } else false
            }
            val res = if (kind == "quick") {
                ctx.replayMove(listOf(Triple(0L, press.x, press.y), Triple(QUICK_MS, end.x, end.y), Triple(ms, end.x, end.y)), false, watch)
            } else ctx.hold(press, end, ms, watch)
            // the app caps the held time it gives back at 500 ms over the asked time: the watch's clock is not capped
            val held = max(res.heldMs, seen)
            // the view can still scroll a little after the finger lifts
            for (i in 1..10) {
                ctx.wait(0.06)
                frame(held + i * 60L)
                if (i >= 4 && abs(meter.lastStep) < 0.002 && held + i * 60L >= SEEN_BY_MS) break
            }
            ctx.wait(0.3)
            if (battle) ctx.stop("failed: a battle came: calibrate in a town")
            val slide = if (kind == "quick") QUICK_MS else ms
            val unsure = unsure(track, held, meter.confidence)
            val still = if (unsure || shot) emptyList() else pauses(track, dir, held)
            return Walked(ms, held, slide, meter.value(), track.joinToString(" ") { "${it.first}:${f3(it.second)}" },
                still, unsure && !shot, shot, down)
        }

        /** Keep when the game's last pause of walk [w] began, and log how it fits the rhythm. */
        private fun noticed(w: Walked) {
            val p = w.still.last()
            // paused from before the press to past the lift: neither end of it is known
            if (p.fromMs == 0L && p.toMs >= w.heldMs) return
            // a pause already on at the press is only known by its end
            val began = w.down + if (p.fromMs > 0) p.fromMs else p.toMs - PAUSE_MS
            anchor?.let {
                val periods = max(1L, Math.round((began - it) / PERIOD_MS.toDouble()))
                MacroLog.i("calibration: paused ${(began - it) / 1000} s after the pause before " +
                    "($periods x ${PERIOD_MS / 1000} s, off by ${(began - it - periods * PERIOD_MS) / 1000.0} s)")
            }
            anchor = began
        }

        /** The screen while the view stands still, saved for the connector. */
        private fun screenshot(heldMs: Long) {
            runCatching {
                ctx.saveScreenShot("calibration: the view stood still ($heldMs ms into a walk)")
                MacroLog.i("calibration: screenshot during a pause; text: " + ctx.readText().joinToString(" ") { it.text }.take(200))
            }.onFailure { MacroLog.i("calibration: no screenshot: ${it.message}") }
        }

        private fun stopOnBattle() {
            ctx.refresh()
            if (Battle.inBattle(ctx)) ctx.stop("failed: a battle came: calibrate in a town")
        }

        /** The gold blobs of the last look, for the trail. */
        private var markers = ""
        /** Looks in a row with no marker on the street. */
        private var offRow = 0

        private fun list(points: List<Point>) = points.joinToString(" ") { "${f3(it.x)},${f3(it.y)}" }

        private fun look(): AreaNav.View? =
            AreaNav.look(ctx, why = "calibration: where the party is") { emptyList() }.takeIf { !it.blocked }

        /** The party on the area map, on the street's row, nearest the spot it is [expected] at. */
        private fun read(expected: Double): Double? {
            val v = look() ?: return null
            markers = list(v.candidates)
            val onRow = v.candidates.filter { abs(it.y - rowY) < AreaNav.ROW_TOL }
            // the marker pulses and can be missed while another gold blob shows elsewhere: only many such looks mean it left
            offRow = if (onRow.isEmpty() && v.party != null) offRow + 1 else 0
            if (offRow >= OFF_ROW_MAX) ctx.stop("failed: the party left the street it started on (map y ${f3(v.party?.y)}, not ${f3(rowY)})")
            return pick(onRow, expected, fixed)?.x
        }

        /**
         * Where the party is after walking [dir] from [from] (0: it did not walk), [predicted] to end there and
         * [expected] there by what the macro believes. A spot the walk can't explain (behind the start, far past
         * the prediction) is read once more; null leaves the walk out.
         */
        private fun readAfter(from: Double, dir: Int, predicted: Double, expected: Double): Double? {
            fun ok(at: Double) = dir == 0 || ((at - from) * dir > -0.006 && (at - predicted) * dir < 0.03)
            var at = read(expected)
            if (at == null || !ok(at)) { ctx.wait(1.0); at = read(expected) }
            if (at == null) {
                skipped++
                Trail.missing(ctx, "calibration: the party marker on the area map")
                fresh = false
                return null
            }
            if (!ok(at)) {
                misreads++
                MacroLog.i("calibration: marker at x ${f3(at)} can't come from a walk from ${f3(from)} (markers $markers), left out")
                fresh = false
                return null
            }
            x = at; fresh = true
            return at
        }
    }
}
