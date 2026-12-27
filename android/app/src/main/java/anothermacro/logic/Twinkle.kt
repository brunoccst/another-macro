package anothermacro.logic

import kotlin.math.roundToInt

/**
 * The little stars of a ground sparkle, found by their shape: four thin rays on the diagonals round a bright core,
 * whatever their colour (data: docs/knowledge-base/dungeons/underworld.md). Plain pixels in and out, so it
 * runs without a phone.
 */
object Twinkle {
    /** The picture's width the sizes below are meant for: the caller scales the screen to it. */
    const val WIDTH = 1024

    private const val CORE_MIN = 190
    private const val RAY_MIN = 22.0
    private const val PERP = 3
    private val RADII = intArrayOf(3, 5, 7)
    private val MARGIN = 10

    /** A star's middle, in pixels of the picture given. */
    data class Star(val x: Double, val y: Double)

    /**
     * Every star in the picture ([bgr]: 3 bytes a pixel, row by row), except within 10 px of its edges. A core
     * warmer than it is green is skin or hair, not a star.
     */
    fun find(bgr: ByteArray, width: Int, height: Int): List<Star> {
        require(bgr.size >= width * height * 3) { "picture too short" }
        if (width <= 2 * MARGIN || height <= 2 * MARGIN) return emptyList()
        fun channel(i: Int, c: Int) = bgr[i * 3 + c].toInt() and 255
        val v = IntArray(width * height) { maxOf(channel(it, 0), channel(it, 1), channel(it, 2)) }
        fun at(x: Int, y: Int) = v[y * width + x]
        val star = BooleanArray(width * height)
        for (y in MARGIN until height - MARGIN) for (x in MARGIN until width - MARGIN) {
            val i = y * width + x
            if (v[i] < CORE_MIN || channel(i, 2) > channel(i, 1)) continue
            var all = true
            for (d in 0 until 4) {
                val sx = if (d < 2) 1 else -1
                val sy = if (d % 2 == 0) 1 else -1
                val ox = (sx * PERP * 0.7071).roundToInt()
                val oy = (-sy * PERP * 0.7071).roundToInt()
                var sum = 0.0
                for (r in RADII) {
                    val cx = x + (sx * r * 0.7071).roundToInt()
                    val cy = y + (sy * r * 0.7071).roundToInt()
                    sum += at(cx, cy) - (at(cx + ox, cy + oy) + at(cx - ox, cy - oy)) / 2.0
                }
                if (sum / RADII.size < RAY_MIN) { all = false; break }
            }
            star[i] = all
        }
        // touching pixels are one star: its middle
        val out = mutableListOf<Star>()
        val todo = ArrayDeque<Int>()
        for (start in star.indices) {
            if (!star[start]) continue
            star[start] = false
            todo.add(start)
            var n = 0; var sx = 0.0; var sy = 0.0
            while (todo.isNotEmpty()) {
                val i = todo.removeLast()
                val x = i % width; val y = i / width
                n++; sx += x; sy += y
                for (dy in -1..1) for (dx in -1..1) {
                    val j = (y + dy) * width + (x + dx)
                    if (j in star.indices && star[j]) { star[j] = false; todo.add(j) }
                }
            }
            out += Star(sx / n, sy / n)
        }
        return out
    }

    /** A light seen this near (screen x) where one was before a walk toward it did not move with the walk. */
    private const val STILL = 0.015

    /** Whether the light walked to at [x] is still seen there. */
    fun unmoved(x: Double, seen: List<Double>): Boolean = seen.any { kotlin.math.abs(it - x) < STILL }

    /**
     * The light of [seen] (screen x) to walk to: the one nearest the middle, leaving out those of [still], which a walk
     * did not move (a light on the party itself, or one that can't be got closer to). Null when none is left.
     */
    fun nextLight(seen: List<Double>, still: List<Double>): Double? =
        seen.filter { x -> !unmoved(x, still) }.minByOrNull { kotlin.math.abs(it - 0.5) }

    /**
     * The holds (map units, right positive) that move the party [d]: none shorter than [reliable], since a shorter one
     * can leave it standing. A short walk steps back first and then comes forward; with no room behind ([blocked]) it
     * goes past and comes back. Under [least] there is nothing to walk.
     */
    fun walkHolds(d: Double, reliable: Double, least: Double, blocked: Boolean = false): List<Double> {
        if (kotlin.math.abs(d) < least) return emptyList()
        if (kotlin.math.abs(d) >= reliable) return listOf(d)
        val extra = if (d > 0) reliable else -reliable
        return if (blocked) listOf(d + extra, -extra) else listOf(-extra, d + extra)
    }

    /** Where the stars by a party in the middle of the screen show (screen x). */
    private val MIDDLE = 0.39..0.63
    /** As far as they show with the view stopped at a street's end and the party off the middle. */
    private const val END_LEFT = 0.10
    private const val END_RIGHT = 0.88
    /** A spot this near (map x) a street's end has the view stopped short of the party. */
    private const val END_ZONE = 0.04

    /**
     * The screen x that counts as "by the party" for a spot at map x [at] on a street from [lo] to [hi] (null: not known):
     * at an end the view stops and the party, with its stars, shows toward that end.
     */
    fun window(at: Double, lo: Double?, hi: Double?): ClosedFloatingPointRange<Double> {
        val start = if (lo != null && at - lo < END_ZONE) END_LEFT else MIDDLE.start
        val end = if (hi != null && hi - at < END_ZONE) END_RIGHT else MIDDLE.endInclusive
        return start..end
    }

    /** Stars further apart than this (screen x) are not of one sparkle. */
    private const val APART = 0.07
    private const val GROUPS = 3
    private const val TAPS = 9

    /**
     * The places to tap for the lights [seen] (fractions of the screen), best first. Each group of stars is a sparkle of
     * its own: the group toward the street's end first when [window] reaches to one, else the one nearest the middle.
     * A group at the usual height is tapped at [usualY]; one higher or lower at its own height, then once at [usualY].
     */
    fun taps(seen: List<Star>, window: ClosedFloatingPointRange<Double>, usualY: Double): List<Star> {
        val groups = mutableListOf<MutableList<Star>>()
        for (s in seen.sortedBy { it.x }) {
            if (groups.isEmpty() || s.x - groups.last().last().x > APART) groups.add(mutableListOf(s)) else groups.last().add(s)
        }
        val left = window.start < MIDDLE.start
        val right = window.endInclusive > MIDDLE.endInclusive
        val ordered = groups.sortedBy { g ->
            val x = (g.first().x + g.last().x) / 2
            if (left && !right) x else if (right && !left) -x else kotlin.math.abs(x - 0.5)
        }
        val out = mutableListOf<Star>()
        for (g in ordered.take(GROUPS)) {
            val ys = g.map { it.y }.sorted()
            val y = ys[ys.size / 2]
            val usual = kotlin.math.abs(y - usualY) <= 0.03
            val xs = tapXs(g.map { it.x })
            out += xs.map { Star(it, if (usual) usualY else y) }
            if (!usual) out += Star(xs.first(), usualY)
        }
        return out.take(TAPS)
    }

    /**
     * The x positions to tap for the sparkle whose stars were seen at [seen] (fractions of the screen), best first:
     * the middle of the stars, a little to each side of it, then each star's own x not tapped yet. The stars
     * scatter round the spot that takes the tap, and that spot is small.
     */
    fun tapXs(seen: List<Double>, side: Double = 0.009, most: Int = 7): List<Double> {
        if (seen.isEmpty()) return emptyList()
        val middle = (seen.min() + seen.max()) / 2
        val out = mutableListOf(middle, middle - side, middle + side)
        for (x in seen.sortedBy { kotlin.math.abs(it - middle) }) if (out.none { kotlin.math.abs(it - x) < side * 0.8 }) out += x
        return out.take(most)
    }
}
