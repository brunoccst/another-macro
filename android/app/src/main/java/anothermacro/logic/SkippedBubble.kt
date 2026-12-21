package anothermacro.logic

import macroforge.Point
import kotlin.math.abs

/**
 * Remembers a "!" that was pressed and is no Sam (the mission swap guide, an unknown box): while the party walks on, the same "!" stays
 * on screen and drifts sideways a little each step, so a "!" near the last seen spot is the same one and is not pressed again.
 * Why the Lab sweep needs it: docs/knowledge-base/learned/dungeons/toto-theater-world-lab-icons.md (History, 2026-12-21).
 */
class SkippedBubble(private val dx: Double = 0.12, private val dy: Double = 0.06) {
    private var at: Point? = null

    /** Remember a pressed "!" that is not a Sam. */
    fun remember(p: Point) { at = p }

    /** True when [p] is the remembered "!" (and follows it to its new spot); a different "!" forgets it. */
    fun isSame(p: Point): Boolean {
        val a = at ?: return false
        if (abs(p.x - a.x) <= dx && abs(p.y - a.y) <= dy) { at = p; return true }
        at = null
        return false
    }

    /** True when [p] is near the remembered "!"; changes nothing (a look checks every "!" in view, so one other "!" must not make it forget). */
    fun isNear(p: Point): Boolean { val a = at ?: return false; return abs(p.x - a.x) <= dx && abs(p.y - a.y) <= dy }

    /** The remembered "!" is now seen at [p]. */
    fun follow(p: Point) { if (at != null) at = p }

    /** Whether a remembered "!" exists. */
    val any: Boolean get() = at != null

    /** Nothing was seen on a look: the remembered "!" is gone from the screen. */
    fun gone() { at = null }

    companion object {
        /**
         * The pixel box (left, top, right, bottom) in a [w] x [h] frame that hides a found "!" so the template search can find the next one:
         * the match's box grown by half its size on each side, kept inside the frame.
         */
        fun maskBox(x: Double, y: Double, bw: Double, bh: Double, w: Int, h: Int): IntArray = intArrayOf(
            ((x - bw / 2) * w).toInt().coerceIn(0, w), ((y - bh / 2) * h).toInt().coerceIn(0, h),
            ((x + bw * 1.5) * w).toInt().coerceIn(0, w), ((y + bh * 1.5) * h).toInt().coerceIn(0, h))
    }
}
