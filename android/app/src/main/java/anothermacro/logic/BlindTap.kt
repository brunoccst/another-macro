package anothermacro.logic

import macroforge.Point

/**
 * Blind taps at a stored spot, for a "!" the template did not find. A short nudge moves the scene, so the stored spot drifts
 * with each nudge: the spots to try are a small row of x values around the stored one, shifted by [perNudge] for every nudge
 * made since the stop. The row starts at the shifted centre, then goes left, then right, so the first try is the likeliest.
 */
object BlindTap {
    const val PER_NUDGE = 0.08
    private val OFFSETS = doubleArrayOf(0.0, -0.04, 0.04, 0.08)

    fun row(base: Point, nudges: Int, perNudge: Double = PER_NUDGE): List<Point> =
        OFFSETS.map { Point((base.x + nudges * perNudge + it).coerceIn(0.05, 0.95), base.y) }
}
