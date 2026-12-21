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

    /** Nothing was seen on a look: the remembered "!" is gone from the screen. */
    fun gone() { at = null }
}
