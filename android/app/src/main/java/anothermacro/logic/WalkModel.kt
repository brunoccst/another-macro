package anothermacro.logic

import macroforge.*
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * The hold-time formula: how far a stick hold walks, how long to hold for a distance, and what a pause seen in the
 * view's scroll took off a walk. Map units are area-map x (fractions of the screen width). Nothing here needs a phone.
 */
object WalkModel {
    // the hold-time formula: map units per second held, lost per second of slide (at the usual reach), lost per hold
    private const val PER_HELD_S = 0.0292
    private const val PER_SLIDE_S = 0.0050
    private const val PER_HOLD = 0.0023
    // --- a pause in the middle of a walk ---
    /** The view moves once it has scrolled this far (screen widths). */
    private const val MOVE = 0.02
    /** The view starts to move when it scrolls [MOVE] within this long (ms): a slow drift of a still view never does. */
    private const val MOVE_WINDOW_MS = 500L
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
    const val SEEN_BY_MS = 800L
    /** The stick is at full speed once the slide passes this share of its planned time. */
    private const val RAMP = 2 * PER_SLIDE_S / PER_HELD_S
    /** No frame for this long while the finger is down: a pause can't be told. */
    private const val GAP_MS = 500L
    /** A scroll read this unsure on most frames says nothing. */
    private const val MIN_CONFIDENCE = 0.2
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
        var first = -1
        var start = 0.0
        for (i in down.indices) {
            val s = down[i].second * dir
            var low = s
            var j = i
            while (j > 0 && (j == i || down[i].first - down[j - 1].first <= MOVE_WINDOW_MS)) low = min(low, down[--j].second * dir)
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
    fun covered(ms: Long, slideMs: Long): Double {
        val ramp = RAMP * slideMs
        return PER_HELD_S / 1000.0 * (if (ms < ramp) ms * ms / (2 * ramp) else ms - ramp / 2)
    }

    /** Map units the [still] parts of a walk would have walked (in a town of scale 1). */
    fun lost(still: List<Still>, slideMs: Long): Double = still.sumOf { covered(it.toMs, slideMs) - covered(it.fromMs, slideMs) }

    /** [predicted] minus what the [still] parts would have walked (in a town of [scale]); never behind [before]. */
    fun corrected(before: Double, predicted: Double, dir: Int, still: List<Still>, slideMs: Long, scale: Double): Double {
        return predicted - dir * min(lost(still, slideMs) * scale, max(0.0, (predicted - before) * dir))
    }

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

    /**
     * Map units walked by a finger lifted (or a party stopped) [ms] into a hold whose slide was planned to take
     * [slideMs]: [walked] once the stick is at full speed, less for a hold cut while it still sped up.
     */
    fun cut(ms: Long, slideMs: Long): Double = max(0.0, covered(ms, slideMs) - PER_HOLD)
}
