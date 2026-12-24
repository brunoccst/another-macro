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
 * measures, for every walk, how long the finger was down, how far the view scrolled ([ScrollMeter])
 * and where the area map shows the party before and after. Each walk is logged and saved in the
 * run's trail (`calib_walk`); the outcome sums up the last part, random goals reached by scroll.
 *
 * Parts (options from, to): 1 holds (hold times), 2 swipes (swipe length, slow and quick slide),
 * 3 stroke (the watched hold against one unbroken stroke), 4 goals (random spots, the finger lifts
 * by the scroll, one short closing step).
 *
 * The party stays within `span` of where it started. Positions are area-map x (fraction of the
 * screen width); scroll is in screen widths, positive to the right.
 */
object WalkCalibration {
    val PARTS = listOf(listOf("holds"), listOf("swipes"), listOf("stroke"), listOf("goals"))

    private val HOLD_MS = listOf(100L, 250L, 500L, 1000L, 2000L, 4000L, 6000L)
    private val REACHES = listOf(0.05, 0.10, 0.15, 0.20)
    private const val SWIPE_MS = 1500L
    private const val STROKE_MS = 2000L
    /** A quick slide is over in this long; the finger then stays still. */
    private const val QUICK_MS = 80L
    private const val MIN_GOAL = 0.01
    private const val MAX_GOAL = 0.12
    /** A walk this long (map) or longer counts toward the screens-per-map-width scale. */
    private const val SCALE_MIN = 0.015

    /** One walk: [dir] 1 right, -1 left; [scroll] in screen widths (null: unsure or not watched). */
    data class Sample(
        val test: String, val dir: Int, val askedMs: Long, val heldMs: Long, val scroll: Double?,
        /** scroll that came after the finger lifted */ val lead: Double?,
        val before: Double, val after: Double,
    ) {
        val moved: Double get() = (after - before) * dir
    }

    // --- the parts that need no phone ----------------------------------------------------
    /** On target: the stop is within 1% of the distance walked, or 0.002 of the map for short walks. */
    fun tolerance(walked: Double) = max(0.01 * abs(walked), 0.002)

    fun onTarget(predicted: Double, actual: Double, from: Double) = abs(predicted - actual) <= tolerance(actual - from) + 1e-9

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
        val walkScale = ctx.double("walk_scale").coerceIn(0.5, 2.0)
        val reps = ctx.int("reps").coerceIn(1, 20)
        val goalCount = ctx.int("goals").coerceIn(1, 300)
        AreaNav.align = null
        return Run(ctx, Route.table(ctx), span, walkScale).go(parts.from..parts.to, reps, goalCount)
    }

    private class Run(val ctx: Context, val table: Route.Table, val span: Double, val walkScale: Double) {
        private val samples = ArrayList<Sample>()
        private var x = 0.0
        private var rowY = 0.0
        private var lo = 0.0
        private var hi = 1.0
        /** [x] was read after the last walk. */
        private var fresh = false
        private var skipped = 0
        private var unclear = 0

        private fun distance(ms: Long) = table.distance(ms.toDouble()) * walkScale
        private fun holdMs(d: Double) = table.holdMs(d / walkScale).toLong()

        fun go(parts: IntRange, reps: Int, goalCount: Int): String {
            val first = read(null) ?: return "failed: the party marker was not read on the area map (start on the field, on a long street of a town)"
            x = first.x; rowY = first.y; fresh = true
            lo = max(0.02, x - span); hi = min(0.98, x + span)
            MacroLog.i("calibration: party at (${f3(x)}, ${f3(rowY)}), walking between x ${f3(lo)} and ${f3(hi)}")
            var goalLine: String? = null
            for (part in parts) {
                MacroLog.status("Calibration: ${PARTS[part][0]}")
                when (part) {
                    0 -> holds(reps)
                    1 -> swipes(reps)
                    2 -> strokes(reps)
                    3 -> goalLine = goalWalks(goalCount)
                }
            }
            val k = screensPerMap(samples)
            val late = median(samples.filter { it.test != "stroke" }.map { (it.heldMs - it.askedMs).toDouble() })
            return "calibration: " + (goalLine?.let { "$it; " } ?: "") +
                "${k?.let { "%.1f".format(Locale.ROOT, it) } ?: "?"} screen widths per map width; " +
                "finger down ${late?.toInt() ?: "?"} ms longer than asked (median); " +
                "${samples.size} walks, $skipped left out, scroll unclear on $unclear"
        }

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

        /** A walk of a set time; true when it counted. */
        private fun timed(test: String, dir: Int, ms: Long, reach: Double, kind: String): Boolean {
            if (!makeRoom(dir, distance(ms) * 1.2)) { skipped++; MacroLog.i("calibration $test: the range is too short for it, left out"); return false }
            val before = x
            val w = walk(dir, ms, reach, kind, null)
            val after = readAfter() ?: return false
            val k = screensPerMap(samples)
            val predicted = if (w.scroll != null && k != null) before + w.scroll / k else before + dir * distance(ms)
            return record(Sample(test, dir, ms, w.heldMs, w.scroll, w.lead, before, after), predicted, null, distance(ms))
        }

        private fun goalWalks(n: Int): String {
            // the scale comes from timed walks: make some when this run had none
            var dir = 1
            var tries = 0
            while (screensPerMap(samples) == null && tries < 8) {
                timed("warmup", dir, if (tries % 2 == 0) 1500 else 3000, Stick.REACH, "chained")
                dir = -dir; tries++
            }
            val k0 = screensPerMap(samples) ?: ctx.stop("failed: the view's scroll could not be read on any warm-up walk")
            var counted = 0
            var onSpot = 0
            var atGoal = 0
            var attempts = 0
            val list = goals(n * 13 / 10 + 1, span)
            while (counted < n && attempts < list.size) {
                val d = list[attempts++]
                if (!makeRoom(dir, d * 1.2)) { skipped++; continue }
                val k = screensPerMap(samples) ?: k0
                val lead = median(samples.mapNotNull { s -> s.lead?.let { it * s.dir } }) ?: 0.0
                val before = x
                val cap = (holdMs(d) * 1.2).toLong() + 600
                var w = walk(dir, cap, Stick.REACH, "chained", max(d * k - lead, k * 0.002))
                var scroll = w.scroll
                var held = w.heldMs
                var asked = cap
                if (scroll != null) {
                    // one short closing step when the scroll shows the walk ended short
                    val gap = d - scroll * dir / k
                    if (gap > max(tolerance(d), table.minWalk)) {
                        val stepCap = (holdMs(gap) * 1.2).toLong() + 600
                        w = walk(dir, stepCap, Stick.REACH, "chained", max(gap * k - lead, k * 0.002))
                        scroll = w.scroll?.let { scroll!! + it }
                        held += w.heldMs; asked += stepCap
                    }
                }
                val after = readAfter() ?: continue
                // no clear scroll: the only prediction left is the time the finger was down
                val predicted = if (scroll != null) before + scroll / k else before + dir * distance(held)
                if (!record(Sample("goal", dir, asked, held, scroll, w.lead, before, after), predicted, before + dir * d, d)) continue
                counted++
                if (scroll != null && onTarget(predicted, after, before)) onSpot++
                if (abs(after - (before + dir * d)) <= tolerance(d) + 1e-9) atGoal++
                dir = -dir
            }
            return "goals $onSpot/$counted on target (stopped at the goal $atGoal/$counted; the gate is 95 of 100)"
        }

        /** Log the walk and keep it, unless something stopped the party (then the range is narrowed). */
        private fun record(s: Sample, predicted: Double, goal: Double?, expected: Double): Boolean {
            val blocked = expected > 0.02 && s.moved < expected * 0.5
            val ok = onTarget(predicted, s.after, s.before)
            MacroLog.i("calibration ${s.test} ${if (s.dir > 0) "R" else "L"}: asked ${s.askedMs} ms, held ${s.heldMs} ms, scroll ${f3(s.scroll)}, " +
                "x ${f3(s.before)} -> ${f3(s.after)}, predicted ${f3(predicted)}" + (goal?.let { ", goal ${f3(it)}" } ?: "") +
                (if (blocked) ", BLOCKED (left out)" else if (ok) ", on target" else ", off"))
            Trail.event(ctx, "calib_walk", "test" to s.test, "dir" to s.dir, "asked" to s.askedMs, "held" to s.heldMs, "scroll" to s.scroll,
                "lead" to s.lead, "before" to s.before, "after" to s.after, "predicted" to predicted, "goal" to goal, "on" to ok, "blocked" to blocked)
            if (s.scroll == null && s.test != "stroke") unclear++
            if (blocked) {
                skipped++
                if (s.dir > 0) hi = min(hi, s.after) else lo = max(lo, s.after)
                return false
            }
            samples += s
            return true
        }

        /** Back up (not measured) until [need] fits going [dir]; false when the range is too short. */
        private fun makeRoom(dir: Int, need: Double): Boolean {
            if (!fresh && readAfter() == null) return false
            val back = backUp(x, lo, hi, dir, need) ?: return false
            if (back < table.minWalk) return true
            Stick.walk(ctx, -dir.toDouble(), holdMs(back))
            ctx.wait(0.5)
            stopOnBattle()
            fresh = false
            return readAfter() != null
        }

        private class Walked(val heldMs: Long, val scroll: Double?, val lead: Double?)

        /**
         * One walk. [kind]: "chained" (watched hold), "quick" (the finger slides at once, then stays), "stroke"
         * (one unbroken gesture, nothing watched). [target]: lift once the view scrolled that far.
         */
        private fun walk(dir: Int, ms: Long, reach: Double, kind: String, target: Double?): Walked {
            val press = Stick.PRESS
            val end = Point(press.x + reach * dir, press.y)
            fresh = false
            if (kind == "stroke") {
                ctx.drag(press, end, ms)
                ctx.wait(0.5)
                stopOnBattle()
                return Walked(ms, null, null)
            }
            val meter = ScrollMeter(ScrollMeter.openCv)
            fun frame() = meter.add(ScrollMeter.gray(ctx.refresh().gray))
            frame()
            var battle = false
            val watch: (Long) -> Boolean = {
                frame()
                if (Battle.inBattle(ctx)) { battle = true; true }
                else target != null && meter.value() != null && meter.walked * dir >= target
            }
            val res = if (kind == "quick") {
                ctx.replayMove(listOf(Triple(0L, press.x, press.y), Triple(QUICK_MS, end.x, end.y), Triple(ms, end.x, end.y)), false, watch)
            } else ctx.hold(press, end, ms, watch)
            val atLift = meter.walked
            // the view can still scroll a little after the finger lifts
            for (i in 1..10) {
                ctx.wait(0.06)
                frame()
                if (i >= 4 && abs(meter.lastStep) < 0.002) break
            }
            ctx.wait(0.3)
            if (battle) ctx.stop("failed: a battle came: calibrate in a town")
            return Walked(res.heldMs, meter.value(), meter.value()?.let { it - atLift })
        }

        private fun stopOnBattle() {
            ctx.refresh()
            if (Battle.inBattle(ctx)) ctx.stop("failed: a battle came: calibrate in a town")
        }

        /** The party on the area map, on the street's row, nearest [near]. */
        private fun read(near: Double?): Point? {
            val v = AreaNav.look(ctx, why = "calibration: where the party is") { emptyList() }
            if (v.blocked) return null
            if (near == null) return v.party
            val onRow = v.candidates.filter { abs(it.y - rowY) < AreaNav.ROW_TOL }
            if (onRow.isEmpty() && v.party != null) ctx.stop("failed: the party left the street it started on (map y ${f3(v.party?.y)}, not ${f3(rowY)})")
            return onRow.minByOrNull { abs(it.x - near) }
        }

        /** Read where the party is now (a second try when the marker isn't found); null leaves the walk out. */
        private fun readAfter(): Double? {
            val p = read(x) ?: run { ctx.wait(1.0); read(x) }
            if (p == null) {
                skipped++
                Trail.missing(ctx, "calibration: the party marker on the area map")
                fresh = false
                return null
            }
            x = p.x; fresh = true
            return p.x
        }
    }
}
