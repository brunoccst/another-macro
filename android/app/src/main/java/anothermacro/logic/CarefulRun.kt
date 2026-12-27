package anothermacro.logic

import macroforge.Point
import kotlin.math.abs

/**
 * The first run of a map whose stored data no run has confirmed (the dungeon data's `unchecked: true`): the stored
 * layout is lined up with what the area map shows, the stops are planned over it, and every repeat is capped.
 * Only reading and working out here; AnotherDungeon.kt looks, walks and stops. Docs: docs/dungeon-data.md.
 */
object CarefulRun {
    /** How far the stored layout may be moved and zoomed to meet the live streets (about the screen's middle). */
    const val MAX_DX = 0.05
    const val MAX_DY = 0.03
    const val MIN_SCALE = 0.9
    const val MAX_SCALE = 1.15

    /**
     * A stored position drawn where the phone draws it: scaled about [center], then moved. [yRatio] is for a map
     * stored in picture pixels (`units: picture`), one scale in pixels being another in each axis' fractions.
     */
    data class Fit(val scale: Double, val dx: Double, val dy: Double, val yRatio: Double = 1.0, val center: Double = 0.5) {
        fun x(v: Double) = center + scale * (v - center) + dx
        fun y(v: Double) = center + scale * yRatio * (v - center) + dy
        fun at(p: Point) = Point(x(p.x), y(p.y))
        fun layout(l: AreaNav.Layout) = AreaNav.Layout(
            l.segs.map { AreaNav.Seg(y(it.y), x(it.x1), x(it.x2)) }, l.links.map { AreaNav.Link(x(it.x), y(it.y1), y(it.y2)) },
            l.slopes.map { AreaNav.Slope(x(it.x1), y(it.y1), x(it.x2), y(it.y2)) },
            l.warps.map { AreaNav.Warp(x(it.x1), y(it.y1), x(it.x2), y(it.y2)) })
        val identity get() = scale == 1.0 && dx == 0.0 && dy == 0.0
    }

    val SAME = Fit(1.0, 0.0, 0.0)

    /** A fit and the party marker it put on a street. */
    data class Found(val fit: Fit, val party: Point)

    private const val ROW = 0.018
    private const val STAIR = 0.008
    private const val END = 0.008
    private const val SLACK = 0.012
    /** The live street length the stored layout must explain (icons and floors read as streets take the rest). */
    private const val EXPLAINED = 0.8
    /** Stairs and street ends that must meet: fewer can be matched by chance. */
    private const val ANCHORS = 2
    /** Fits this close in error to the best one count as just as good, and must agree within [AGREE]. */
    private const val EVEN = 0.002
    private const val AGREE = 0.012
    private const val NEAR_WAY = 0.04

    private class Score(val fit: Fit, val party: Point, val anchors: Int, val explained: Double, val error: Double)

    /**
     * The move and zoom that puts [stored] on the [live] streets (which show only the explored parts), with the party
     * marker (one of [parties]) on a street and, when [ways] is not empty, at one of those spots. Null when unsure:
     * too little matches, or fits that are just as good disagree about where things are.
     */
    fun fit(stored: AreaNav.Layout, live: AreaNav.Layout, parties: List<Point>, ways: List<Point> = emptyList()): Found? {
        val total = live.segs.sumOf { it.x2 - it.x1 }
        if (total <= 0 || parties.isEmpty() || stored.segs.isEmpty()) return null
        val scores = ArrayList<Score>()
        for (si in 0..50) for (yi in -6..6) for (xi in -25..25) {
            val f = Fit(Math.round((MIN_SCALE + si * 0.005) * 1000) / 1000.0, xi * 0.002, yi * 0.005)
            score(f, stored, live, total, parties, ways)?.let { scores += it }
        }
        val same = score(SAME, stored, live, total, parties, ways)
        val best = pick(scores, stored) ?: return null
        // the stored values as they are, when they are as good as any
        if (same != null && same.anchors == best.anchors && same.explained >= best.covered - 0.02 && same.error <= best.error + EVEN) return Found(SAME, same.party)
        return Found(best.fit, best.party)
    }

    private class Best(val fit: Fit, val party: Point, val anchors: Int, val covered: Double, val error: Double)

    /** The best of [scores]; null when there is none, or fits just as good disagree about where things are. */
    private fun pick(scores: List<Score>, stored: AreaNav.Layout): Best? {
        val most = scores.maxOfOrNull { it.anchors } ?: return null
        val full = scores.filter { it.anchors == most }
        val covered = full.maxOf { it.explained }
        val good = full.filter { it.explained >= covered - 0.02 }
        val best = good.minByOrNull { it.error } ?: return null
        val even = good.filter { it.error <= best.error + EVEN }
        // every stored stair and street end must land in the same place under all the fits that are just as good
        val xs = stored.links.map { it.x } + stored.segs.flatMap { listOf(it.x1, it.x2) }
        val ys = stored.segs.map { it.y }
        if (xs.any { x -> even.maxOf { it.fit.x(x) } - even.minOf { it.fit.x(x) } > AGREE }) return null
        if (ys.any { y -> even.maxOf { it.fit.y(y) } - even.minOf { it.fit.y(y) } > ROW }) return null
        return Best(best.fit, best.party, most, covered, best.error)
    }

    /**
     * [fit] for a map stored in picture pixels: nothing says where the picture sits, so one scale and shift for both
     * axes are found from the street rows (their distance on the phone), and each live stair and street end tried
     * against each stored one. [aspect] is the screen's width over its height. Null when unsure, or too little matches.
     */
    fun fitPicture(stored: AreaNav.Layout, live: AreaNav.Layout, parties: List<Point>, ways: List<Point>, aspect: Double,
                   minGap: Double = MIN_ROW_GAP, maxGap: Double = MAX_ROW_GAP): Found? {
        val total = live.segs.sumOf { it.x2 - it.x1 }
        val rows = stored.segs.map { it.y }.distinct().sorted()
        if (total <= 0 || parties.isEmpty() || rows.size < 2 || aspect <= 0) return null
        val gap = rows.zipWithNext { a, b -> b - a }.minOrNull() ?: return null
        var k = minGap / (gap * aspect)
        val scores = ArrayList<Score>()
        while (k <= maxGap / (gap * aspect)) {
            val tried = HashSet<Pair<Long, Long>>()
            fun at(liveX: Double, liveY: Double, x: Double, y: Double) {
                val dx = liveX - k * x
                val dy = liveY - k * aspect * y
                if (!tried.add(Math.round(dx / 0.002) to Math.round(dy / 0.004))) return
                score(Fit(k, dx, dy, aspect, 0.0), stored, live, total, parties, ways)?.let { if (it.anchors >= PICTURE_ANCHORS) scores += it }
            }
            for (l in live.links) for (s in stored.links) at(l.x, l.y1, s.x, s.y1)
            for (l in live.segs) for (s in stored.segs) { at(l.x1, l.y, s.x1, s.y); at(l.x2, l.y, s.x2, s.y) }
            k *= 1.005
        }
        val best = pick(scores, stored) ?: return null
        return Found(best.fit, best.party)
    }

    /** The party marker is at a stored way in within this much (map x, map y). */
    private const val AT_DOOR_X = 0.01
    private const val AT_DOOR_Y = 0.02

    /**
     * The first of [parties] that stands at one of the stored ways in [doors], with the fit [SAME]: the stored values are
     * then right as they are, also where no walked street shows yet. Null when none does.
     */
    fun atDoor(parties: List<Point>, doors: List<Point>): Found? =
        parties.firstOrNull { p -> doors.any { abs(it.x - p.x) <= AT_DOOR_X && abs(it.y - p.y) <= AT_DOOR_Y } }?.let { Found(SAME, it) }

    /** Where the middle of a map's streets sits on the area map (data: docs/dungeon-data.md, "Picture maps"). */
    private const val CENTRE_X = 0.5
    private const val CENTRE_Y = 0.499
    /** The marker this close (map x) to the middle tells no scale. */
    private const val CENTRE_NEAR = 0.03
    private const val CENTRE_ROW = 0.025

    /**
     * A drawing (`units: picture`) placed by the party's [marker] alone: the middle of its streets is at the middle of the
     * area map, so the marker's distance from it, taken as each of the ways in [doors], gives the scale; the marker's height
     * checks it. Any street already [live] must lie on the result. Null when the marker is near the middle, no way in fits,
     * or ways that fit disagree.
     */
    fun fitCentred(stored: AreaNav.Layout, live: AreaNav.Layout?, marker: Point, doors: List<Point>, aspect: Double): Found? {
        if (aspect <= 0 || stored.segs.isEmpty() || abs(marker.x - CENTRE_X) < CENTRE_NEAR) return null
        val rows = stored.segs.map { it.y }.distinct().sorted()
        val gap = rows.zipWithNext { a, b -> b - a }.minOrNull() ?: return null
        val left = stored.segs.minOf { it.x1 }
        val right = stored.segs.maxOf { it.x2 }
        val cx = (left + right) / 2
        val cy = (rows.first() + rows.last()) / 2
        val fits = doors.mapNotNull { door ->
            val k = (marker.x - CENTRE_X) / (door.x - cx)
            if (!k.isFinite() || k * aspect * gap < MIN_ROW_GAP || k * aspect * gap > MAX_ROW_GAP) return@mapNotNull null
            val f = Fit(k, CENTRE_X - k * cx, CENTRE_Y - k * aspect * cy, aspect, 0.0)
            if (abs(f.y(door.y) - marker.y) > CENTRE_ROW) return@mapNotNull null
            val placed = f.layout(stored)
            val onIt = live?.segs.orEmpty().all { g -> placed.segs.any { abs(it.y - g.y) <= ROW && g.x1 >= it.x1 - SLACK && g.x2 <= it.x2 + SLACK } }
            if (onIt) f else null
        }
        val best = fits.firstOrNull() ?: return null
        if (fits.any { abs(it.x(left) - best.x(left)) > AGREE || abs(it.x(right) - best.x(right)) > AGREE }) return null
        return Found(best, marker)
    }

    /** A stair a placement predicts on a walked street: at [x], leading up or down. */
    data class Stair(val x: Double, val up: Boolean)

    /** The street of [live] that [spot] stands on; null when it stands on none. */
    fun streetAt(live: AreaNav.Layout, spot: Point): AreaNav.Seg? =
        live.segs.filter { abs(it.y - spot.y) < AreaNav.ROW_TOL && spot.x >= it.x1 - SLACK && spot.x <= it.x2 + SLACK }
            .minByOrNull { abs(it.y - spot.y) }

    /**
     * Every way one street of a drawing ([units: picture]), walked from end to end ([street] on the area map), can be
     * one of the stored streets: the lengths give the scale. [spot] is where the party came in: placements that put one
     * of [ways] there are the only ones kept, when there are any. These only say where to look for a stair; a map is
     * placed by [fitPicture], once a second street shows.
     */
    fun streetFits(stored: AreaNav.Layout, street: AreaNav.Seg, spot: Point, ways: List<Point>, aspect: Double,
                   minGap: Double = MIN_ROW_GAP, maxGap: Double = MAX_ROW_GAP): List<Fit> {
        val rows = stored.segs.map { it.y }.distinct().sorted()
        val gap = rows.zipWithNext { a, b -> b - a }.minOrNull() ?: return emptyList()
        if (aspect <= 0) return emptyList()
        val all = stored.segs.mapNotNull { s ->
            val k = (street.x2 - street.x1) / (s.x2 - s.x1)
            if (k * aspect * gap < minGap || k * aspect * gap > maxGap) null
            else Fit(k, street.x1 - k * s.x1, street.y - k * aspect * s.y, aspect, 0.0)
        }
        val at = all.filter { f -> ways.any { w -> abs(f.x(w.x) - spot.x) < NEAR_WAY && abs(f.y(w.y) - spot.y) < AreaNav.ROW_TOL } }
        return at.ifEmpty { all }
    }

    /** The stairs that [fits] put on [street], each once: the ones to try for reaching a second street. */
    fun stairsOn(stored: AreaNav.Layout, street: AreaNav.Seg, fits: List<Fit>): List<Stair> {
        val out = ArrayList<Stair>()
        for (f in fits) for (k in f.layout(stored).links) {
            if (k.x < street.x1 - SLACK || k.x > street.x2 + SLACK) continue
            val up = when {
                abs(k.y2 - street.y) < AreaNav.ROW_TOL -> true
                abs(k.y1 - street.y) < AreaNav.ROW_TOL -> false
                else -> continue
            }
            if (out.none { it.up == up && abs(it.x - k.x) < NEAR_WAY / 2 }) out += Stair(k.x, up)
        }
        return out
    }

    /** The distance of two street rows of a drawing, on the phone (fraction of the screen's height). */
    private const val MIN_ROW_GAP = 0.095
    private const val MAX_ROW_GAP = 0.14
    /** A drawing has nothing to start from: one more stair or street end must meet than on a stored layout. */
    private const val PICTURE_ANCHORS = 3

    private fun score(f: Fit, stored: AreaNav.Layout, live: AreaNav.Layout, total: Double, parties: List<Point>, ways: List<Point>): Score? {
        val segs = f.layout(stored)
        val party = parties.firstOrNull { p ->
            segs.segs.any { abs(it.y - p.y) < AreaNav.ROW_TOL && p.x >= it.x1 - SLACK && p.x <= it.x2 + SLACK } &&
                (ways.isEmpty() || ways.any { w -> f.at(w).let { abs(it.x - p.x) < NEAR_WAY && abs(it.y - p.y) < AreaNav.ROW_TOL } })
        } ?: return null
        var anchors = 0
        var xError = 0.0
        var yError = 0.0
        var rows = 0
        var explained = 0.0
        for (g in live.segs) {
            val s = segs.segs.filter { abs(it.y - g.y) <= ROW && g.x1 >= it.x1 - SLACK && g.x2 <= it.x2 + SLACK }.minByOrNull { abs(it.y - g.y) } ?: continue
            explained += g.x2 - g.x1
            yError += abs(s.y - g.y); rows++
            for (d in listOf(abs(s.x1 - g.x1), abs(s.x2 - g.x2))) if (d <= END) { anchors++; xError += d }
        }
        if (explained < total * EXPLAINED) return null
        for (k in live.links) {
            val d = segs.links.filter { abs(it.x - k.x) <= STAIR && abs(it.y1 - k.y1) <= ROW && abs(it.y2 - k.y2) <= ROW }
                .minOfOrNull { abs(it.x - k.x) } ?: continue
            anchors++; xError += d
        }
        if (anchors < ANCHORS || rows == 0) return null
        return Score(f, party, anchors, explained / total, xError / anchors + yError / rows)
    }

    /** Which of two unlabelled ways is the arrival: the one nearest the party (0 when the party is not known). */
    fun arrivalWay(ways: List<Point>, party: Point?): Int =
        if (party == null) 0 else ways.indices.minByOrNull { abs(ways[it].x - party.x) + 3 * abs(ways[it].y - party.y) } ?: 0

    /** Above this many stops the order is found over subsets ([shortest]) instead of trying every order. */
    private const val ALL_ORDERS = 7
    /** Above this many stops the order is picked nearest first. */
    private const val SUBSET_STOPS = 15

    /** The shortest order through [stops] from [start] to [exit], exact: the best walk per (stops done, last stop). */
    private fun shortest(layout: AreaNav.Layout, start: Point, stops: List<Pair<String, Point>>, exit: Point?): List<Pair<String, Point>> {
        val n = stops.size
        val step = Array(n) { i -> DoubleArray(n) { j -> AreaNav.pathCost(layout, stops[i].second, stops[j].second) } }
        val best = Array(1 shl n) { DoubleArray(n) { Double.MAX_VALUE } }
        val prev = Array(1 shl n) { IntArray(n) { -1 } }
        for (i in 0 until n) best[1 shl i][i] = AreaNav.pathCost(layout, start, stops[i].second)
        for (set in 1 until (1 shl n)) for (last in 0 until n) {
            val so = best[set][last]
            if (so == Double.MAX_VALUE) continue
            for (next in 0 until n) {
                if (set and (1 shl next) != 0) continue
                val to = set or (1 shl next)
                if (so + step[last][next] < best[to][next]) { best[to][next] = so + step[last][next]; prev[to][next] = last }
            }
        }
        val all = (1 shl n) - 1
        var last = (0 until n).minByOrNull { best[all][it] + (exit?.let { e -> AreaNav.pathCost(layout, stops[it].second, e) } ?: 0.0) }!!
        var set = all
        val order = ArrayList<Pair<String, Point>>()
        while (last >= 0) {
            order += stops[last]
            val before = prev[set][last]
            set = set and (1 shl last).inv()
            last = before
        }
        return order.reversed()
    }

    private fun cost(layout: AreaNav.Layout, start: Point, order: List<Pair<String, Point>>, out: Point?): Double {
        var at = start
        var sum = 0.0
        for ((_, p) in order) { sum += AreaNav.pathCost(layout, at, p); at = p }
        return sum + (out?.let { AreaNav.pathCost(layout, at, it) } ?: 0.0)
    }

    /** The order [stops] are walked in from [start], ending toward [out]. */
    private fun order(layout: AreaNav.Layout, start: Point, stops: List<Pair<String, Point>>, out: Point?): List<Pair<String, Point>> {
        fun orders(l: List<Pair<String, Point>>): List<List<Pair<String, Point>>> =
            if (l.size <= 1) listOf(l) else l.indices.flatMap { i -> orders(l.filterIndexed { j, _ -> j != i }).map { listOf(l[i]) + it } }
        return when {
            stops.size <= ALL_ORDERS -> orders(stops).minByOrNull { cost(layout, start, it, out) } ?: stops
            stops.size <= SUBSET_STOPS -> shortest(layout, start, stops, out)
            else -> {
                val left = stops.toMutableList()
                var at = start
                buildList { while (left.isNotEmpty()) { val n = left.minByOrNull { AreaNav.pathCost(layout, at, it.second) }!!; add(n); left.remove(n); at = n.second } }
            }
        }
    }

    /** The length of the walk [path] would plan from [start] through [stops] to [exit]. */
    fun walk(layout: AreaNav.Layout, start: Point, stops: List<Pair<String, Point>>, exit: Point): Double =
        cost(layout, start, order(layout, start, stops, exit), exit)

    /**
     * The fixed walk from [start] through every stop (leg target like "chest 1" to its spot) to [exit], in the
     * shortest order over [layout]. Null when the layout has no way to one of the stops. An exit it has no way to
     * (a slanted street) is left out, and the walk ends at the last stop.
     */
    fun path(layout: AreaNav.Layout, table: Route.Table, start: Point, stops: List<Pair<String, Point>>, exit: Point?): List<Route.Leg>? {
        val out = exit?.takeIf { AreaNav.moves(layout, start, it) != null }
        val order = order(layout, start, stops, out)
        var at = start
        return (order + listOfNotNull(out?.let { "exit" to it })).map { (target, p) ->
            val leg = Route.plan(layout, table, at, p, target) ?: return null
            at = p
            Route.parseLeg(listOf(target)).copy(steps = leg.steps, planScale = leg.planScale)
        }
    }

    /** How often an unchecked map may be tried before the run stops and says so. */
    class Caps(private val startMs: Long) {
        private var exits = 0
        private var sweeps = 0
        private var emptySweeps = 0
        private var steps = 0

        /** Why the run must stop instead of another walk to the exit; null = go. */
        fun exitRound(): String? = if (++exits > EXIT_ROUNDS) "the exit was not taken after $EXIT_ROUNDS tries" else null

        /** The same for another look around a map without a layout. */
        fun sweepRound(): String? = if (emptySweeps >= SWEEP_ROUNDS || ++sweeps > SWEEPS_IN_ALL)
            "looked around ${sweeps.coerceAtMost(SWEEPS_IN_ALL)} times and the way on was not found" else null

        fun sweepFoundNothing() { emptySweeps++ }

        /** The same for another go of a map's fixed steps. */
        fun stepsRound(): String? = if (++steps > EXIT_ROUNDS) "its steps ran $EXIT_ROUNDS times and the party is still here" else null

        /** The same for the time on the map, battles ([battleMs]) left out. */
        fun time(now: Long, battleMs: Long): String? =
            if (now - startMs - battleMs > MAP_MS) "more than ${MAP_MS / 60_000} minutes on this map without the way on" else null

        companion object {
            const val EXIT_ROUNDS = 3
            const val SWEEP_ROUNDS = 2
            const val SWEEPS_IN_ALL = 4
            const val MAP_MS = 600_000L
        }
    }
}
