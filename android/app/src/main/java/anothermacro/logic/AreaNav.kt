package anothermacro.logic

import macroforge.*

import org.opencv.core.Core
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.MatOfByte
import org.opencv.core.Scalar
import org.opencv.core.Size
import org.opencv.imgcodecs.Imgcodecs
import org.opencv.imgproc.Imgproc
import kotlin.math.abs
import kotlin.math.min

/**
 * Walking to a spot shown on the area map (tap the minimap to open it), shared by the cat
 * routine (the feather) and the Another Dungeons (chests, exits).
 *
 * The area map shows the streets as light grey lines, the party as a gold "eye" marker and
 * icons for points of interest. Left/right is one long hold sized from the distance on the
 * map; changing street is a quick flick up/down while standing on the ground arrow, found
 * where a grey connector leaves the party's street.
 */
object AreaNav {
    val MINIMAP = Point(0.917, 0.12)

    /**
     * Where to tap the minimap: [MINIMAP], or another spot on it when this app's floating handle (the
     * round badge, which the user can drag) sits over that point and would swallow the tap.
     */
    fun minimap(ctx: Context): Point {
        val area = runCatching { InputService.instance?.controls()?.second }.getOrNull() ?: return MINIMAP
        val f = ctx.frame ?: return MINIMAP
        fun free(p: Point) = !area.contains((p.x * f.width).toInt(), (p.y * f.height).toInt())
        return listOf(MINIMAP, Point(0.875, 0.10), Point(0.965, 0.2), Point(0.86, 0.2)).firstOrNull { free(it) }
            ?: MINIMAP.also { MacroLog.i("the floating handle covers the minimap: drag it elsewhere") }
    }
    internal val MAP_CLOSE = Point(0.5, 0.93)

    /** Map units (fraction of the screen width) walked per second of holding. */
    const val WALK_PER_S = 0.027
    const val ROW_TOL = 0.035

    /** What one look at the area map showed. */
    class View(val targets: List<Point>, val party: Point?, val text: List<Ocr.Line>, private val paths: Mat?, val w: Int, val h: Int,
               /** Every blob that could be the party marker, best first (gold things on screen can look like it). */
               val candidates: List<Point> = listOfNotNull(party),
               /** Pixels of map icons (white or coloured discs and glyphs): they hide parts of the streets under them. */
               private val icons: Mat? = null,
               /** True when the look could not open the map: the field menu button was hidden (a game box over the field), not "party not seen". */
               val blocked: Boolean = false) {
        /** x of the paths leaving the party's street up (or down), normalized. */
        fun connectors(up: Boolean): List<Double> {
            val p = party ?: return emptyList()
            val m = paths ?: return emptyList()
            val y0 = (p.y * h).toInt()
            // from the edge of the party's street toward the next one
            val (from, to) = if (up) (y0 - 100) to (y0 - 22) else (y0 + 22) to (y0 + 100)
            if (from < 0 || to >= h) return emptyList()
            val band = ByteArray((to - from) * w)
            m.submat(from, to, 0, w).let { sub -> sub.clone().also { c -> c.get(0, 0, band); c.release() }; sub.release() }
            val cols = ArrayList<Int>()
            for (x in 0 until w step 2) {
                var on = 0
                for (y in 0 until to - from) if (band[y * w + x].toInt() != 0) on++
                if (on >= (to - from) * 0.35) cols += x  // map icons cover parts of a path
            }
            val groups = ArrayList<MutableList<Int>>()
            for (c in cols) if (groups.isNotEmpty() && c - groups.last().last() <= 6) groups.last() += c else groups += mutableListOf(c)
            return groups.filter { it.last() - it.first() in 6..80 }.map { (it.first() + it.last()) / 2.0 / w }
        }

        /** The streets and stairs this look's street mask shows (see [streetsOf]); null if the map didn't open. */
        fun streets(relaxed: Boolean = false): Layout? {
            val m = paths ?: return null
            if (w == 0 || h == 0) return null
            val bytes = ByteArray(w * h)
            m.clone().also { c -> c.get(0, 0, bytes); c.release() }
            val iconBytes = icons?.let { ic -> ByteArray(w * h).also { b -> ic.clone().also { c -> c.get(0, 0, b); c.release() } } }
            return streetsOf(bytes, w, h, iconBytes, if (relaxed) 0.45 else 0.7)
        }

        /** The centres of the icon-sized marks on the map ([TrapRoom.iconSized]). */
        fun iconSpots(): List<Point> {
            val m = icons ?: return emptyList()
            if (w == 0 || h == 0) return emptyList()
            val labels = Mat(); val stats = Mat(); val cents = Mat()
            val n = Imgproc.connectedComponentsWithStats(m, labels, stats, cents)
            val found = (1 until n).mapNotNull { k ->
                val bw = stats.get(k, Imgproc.CC_STAT_WIDTH)[0]
                val bh = stats.get(k, Imgproc.CC_STAT_HEIGHT)[0]
                val fill = stats.get(k, Imgproc.CC_STAT_AREA)[0] / (bw * bh)
                if (TrapRoom.iconSized(bw / w, bh / h, fill)) Point(cents.get(k, 0)[0] / w, cents.get(k, 1)[0] / h) else null
            }
            listOf(labels, stats, cents).forEach { it.release() }
            return found
        }

        fun release() { paths?.release(); icons?.release() }
    }

    private var last: View? = null

    /**
     * The layout of a map whose area map scrolls up and down with the party (drawn higher when the
     * party is on a lower street). While set, every look lines this layout up with the streets it
     * shows and gives the party's spot in the layout's y (as the map is drawn with the party on its
     * arrival street). Null: no scrolling.
     */
    @Volatile var align: Layout? = null

    /**
     * Open the area map, find the [targets] (given the grey frame) and the party marker, close it.
     * [readText] also OCRs the map (its title names the area). [partyOverTargets]: the party marker
     * may sit on a target (for targets that are not gold like the marker).
     */
    fun look(ctx: Context, readText: Boolean = false, partyOverTargets: Boolean = false, why: String? = null, targets: (Frame) -> List<Point>): View {
        noteLook(why)
        return ctx.timed("area map look") { lookInner(ctx, readText, partyOverTargets, targets) }
    }

    /** The area-map looks of the current run and why each was needed (a perfect Toto run has none); told in the run outcome. */
    private val lookReasons = java.util.concurrent.ConcurrentHashMap<String, Int>()
    @Volatile var looks = 0

    private fun noteLook(why: String?) {
        val reason = why ?: "no reason given"
        looks++
        lookReasons.merge(reason, 1, Int::plus)
        if (why != null) MacroLog.i("area map look: $why")
    }

    /** Starts the look count of a new run. */
    fun resetLooks() { looks = 0; lookReasons.clear() }

    /** "n (reason x count, ...)" for the run outcome; null when no look was taken. */
    fun looksReport(): String? =
        if (looks == 0) null else "$looks (" + lookReasons.entries.sortedByDescending { it.value }.joinToString(", ") { "${it.key} x${it.value}" } + ")"

    /**
     * The party's spot: the minimap first (no area map), the area map ([why] says why it was needed) only when the minimap read is not clear.
     * [near] are the spots the party can be at (a read far from all of them is left out).
     */
    fun partySpot(ctx: Context, layout: Layout?, near: List<Point>, why: String): Point? {
        fun areaMap(): Point? {
            val v = look(ctx, why = why) { emptyList() }
            if (v.blocked) { MacroLog.i("$why: the area map is blocked by a box over the field"); return null }
            return v.party
        }
        if (layout == null || near.isEmpty()) return areaMap()
        return Route.seen(ctx, layout, near, why) { areaMap() }
    }

    /** The spots a party can be at on its way through stored [moves] from [from] (each walk's end, each stair's far end, and the middle of a walk). */
    fun nearLeg(layout: Layout?, from: Point, moves: List<Pair<Boolean?, Double>>): List<Point> {
        val out = mutableListOf(from)
        var cur = from
        for ((up, raw) in moves) {
            if (up == null) {
                if (raw < 0) continue
                val x = if (raw >= CLEAR / 2) raw - CLEAR else raw
                out += Point((cur.x + x) / 2, cur.y)
                cur = Point(x, cur.y)
            } else {
                cur = (layout?.let { Route.climbed(it, cur, up, 0.04) }) ?: cur
            }
            out += cur
        }
        return out
    }

    /**
     * The game asks "Use <item> to cut the weeds / the tree?" (Yes / No) when the party walks into a blockage; cutting is free and opens
     * the street (why: docs/knowledge-base/dungeons/toto-theater-world.md). Answers Yes when [lines] hold such a question and no
     * purchase word; true when Yes was pressed.
     */
    fun answerCutPrompt(ctx: Context, lines: List<Ocr.Line>): Boolean {
        val all = lines.joinToString(" ") { Ocr.norm(it.text) }
        if ("cut the" !in all) return false
        if (spends(all) || Price.refuses(all)) return false
        if (macroforge.logic.BlockedWalk.buying(macroforge.logic.Game.of(ctx), all) != null) return false
        val yes = lines.firstOrNull { Ocr.norm(it.text) == "yes" }
        if (yes == null) { MacroLog.i("a question to cut a blockage is open but no Yes button was read (${all.take(80)})"); return false }
        ctx.tapExact(yes.center)
        MacroLog.i("blockage question answered Yes: ${all.take(80)}")
        ctx.wait(2.0)
        return true
    }

    /** The running dungeon's own currency (`currency:`): a question naming one is never answered Yes. */
    @Volatile var currency: List<String> = emptyList()

    /** Whether [text] names one of [currency]. */
    fun spends(text: String): Boolean {
        val all = macroforge.Ocr.norm(text)
        return currency.any { macroforge.Ocr.norm(it) in all }
    }

    private fun lookInner(ctx: Context, readText: Boolean, partyOverTargets: Boolean, targets: (Frame) -> List<Point>): View {
        last?.release(); last = null
        // only from the field: a battle that just started would take these taps (the close tap at
        // the bottom middle lands on the 4th character's portrait)
        ctx.refresh()
        if (ctx.find("field_menu_button") == null) {
            FieldCheck.clear(ctx, "area map")
            ctx.refresh()
            if (ctx.find("field_menu_button") == null) return View(emptyList(), null, emptyList(), null, 0, 0, blocked = true)
        }
        ctx.tap(minimap(ctx)); ctx.wait(1.3)
        val frame = ctx.refresh()
        if (Battle.inBattle(ctx)) return View(emptyList(), null, emptyList(), null, 0, 0)
        val first = ctx.colorMat()
        // the party marker pulses (shrinks, fades): if this frame caught it faint, take another
        val bgr = if (first != null && findPartyMarkers(first, emptyList()).isEmpty()) {
            Thread.sleep(350)
            val again = ctx.colorMat()
            if (again != null) { first.release(); again } else first
        } else first
        val text = if (readText) ctx.readText() else emptyList()
        val found = targets(frame)
        ctx.tap(MAP_CLOSE); ctx.wait(1.0)
        val dy = align?.let { l -> bgr?.let { verticalShift(it, l) } } ?: 0.0
        val cands = (bgr?.let { findPartyMarkers(it, if (partyOverTargets) emptyList() else found) } ?: emptyList()).map { if (dy != 0.0) Point(it.x, it.y - dy) else it }
        val party = cands.firstOrNull()
        if (party == null && bgr != null) {
            // keep the map for debugging (app storage, not shared)
            Imgcodecs.imwrite(java.io.File(ctx.debugDir, "area-map.png").path, bgr)
        }
        val paths = bgr?.let { pathMask(it) }
        val icons = bgr?.let { iconMask(it) }
        val view = View(found, party, text, paths, bgr?.cols() ?: 0, bgr?.rows() ?: 0, cands, icons)
        bgr?.release()
        last = view
        return view
    }

    /**
     * Walk until the party stands by the point [target] picks from a fresh look at the map
     * (null: nothing left to walk to → false). [onStep] runs after each street change (fight
     * an encounter that started on the way).
     */
    fun steer(ctx: Context, look: () -> View?, target: (View) -> Point?, onStep: () -> Unit, tries: Int = 16): Boolean {
        var lastRowY: Double? = null
        var nudge = 0
        repeat(tries) {
            val view = look() ?: return false
            val goal = target(view) ?: return false
            val party = view.party ?: return true.also { MacroLog.i("party marker not found on the map; assuming we're there") }
            val dx = goal.x - party.x
            val dy = goal.y - party.y
            if (abs(dy) < ROW_TOL && abs(dx) < 0.05) return true
            if (abs(dy) < ROW_TOL) {
                // same street: one long hold, sized from the distance on the map
                hold(ctx, if (dx > 0) 1.0 else -1.0, abs(dx))
                onStep()
                return@repeat
            }
            val up = dy < 0
            val sameRowAsBefore = lastRowY?.let { abs(it - party.y) < ROW_TOL } ?: false
            lastRowY = party.y
            val conn = view.connectors(up).minByOrNull { abs(it - party.x) + 0.5 * abs(it - goal.x) }
            if (conn == null) {
                MacroLog.i("no street connector ${if (up) "up" else "down"} on the map; walking toward the target")
                hold(ctx, if (dx > 0) 1.0 else -1.0, abs(dx).coerceAtMost(0.08))
                onStep()
                return@repeat
            }
            val toConn = conn - party.x
            if (abs(toConn) > 0.012) hold(ctx, if (toConn > 0) 1.0 else -1.0, abs(toConn))
            // the street changes on a quick flick while standing on the ground arrow;
            // if the last flick did nothing, shuffle a little either side of the connector first
            if (sameRowAsBefore) {
                nudge++
                val side = if (nudge % 2 == 1) 1.0 else -1.0
                hold(ctx, side, 0.006 * ((nudge + 1) / 2))
            } else nudge = 0
            flick(ctx, up)
            onStep()
        }
        // out of tries: not there (the caller decides whether to search from here anyway)
        return false
    }

    fun hold(ctx: Context, dir: Double, mapDist: Double) {
        val ms = (mapDist / WALK_PER_S * 1000).toLong().coerceIn(40, 12000)
        Stick.walk(ctx, dir, ms)
        ctx.wait(0.5)
    }

    /** A quick flick up or down: takes the path at a ground arrow (a slow hold only turns around). */
    /**
     * [flick], but only as long as the climb moves the view (at least 0.6 s, at most 2.5 s)
     * instead of a fixed 2.5 s: a climb is usually over well before.
     */
    fun flickSettled(ctx: Context, up: Boolean) {
        val (a, b) = if (up) 0.74 to 0.42 else 0.42 to 0.74
        ctx.drag(Point(0.5, a), Point(0.5, b), 150)
        val end = System.currentTimeMillis() + 2500
        ctx.wait(0.6)
        var prev = ctx.refresh().gray.clone()
        var stable = 0
        while (System.currentTimeMillis() < end) {
            ctx.wait(0.12)
            val g = ctx.refresh().gray
            val c = Route.change(prev, g)
            prev.release(); prev = g.clone()
            if (c < 2.0) { if (++stable >= 2) break } else stable = 0
        }
        prev.release()
    }

    fun flick(ctx: Context, up: Boolean) {
        val (a, b) = if (up) 0.74 to 0.42 else 0.42 to 0.74
        ctx.drag(Point(0.5, a), Point(0.5, b), 150)
        ctx.wait(2.5)
    }

    /**
     * How much lower than [l] the area map draws its streets now (screen-height fraction; negative:
     * higher), by sliding the layout up and down over the streets that show. 0 when no fit is clear.
     * The streets are light grey or a see-through grey-blue over a dark background.
     */
    internal fun verticalShift(bgr: Mat, l: Layout): Double {
        val w = 512
        val h = Math.round(bgr.rows() * w.toDouble() / bgr.cols()).toInt()
        val small = Mat(); Imgproc.resize(bgr, small, Size(w.toDouble(), h.toDouble()), 0.0, 0.0, Imgproc.INTER_AREA)
        val hsv = Mat(); Imgproc.cvtColor(small, hsv, Imgproc.COLOR_BGR2HSV)
        // (wide: streets read from S 20/V 135 grey to S 90/V 80 blue)
        val streets = Mat(); Core.inRange(hsv, Scalar(0.0, 0.0, 90.0), Scalar(180.0, 60.0, 230.0), streets)
        val blue = Mat(); Core.inRange(hsv, Scalar(90.0, 20.0, 60.0), Scalar(140.0, 130.0, 170.0), blue)
        Core.bitwise_or(streets, blue, streets)
        val right = (w * 0.93).toInt()
        streets.submat(0, h, right, w).setTo(Scalar(0.0))
        val model = Mat(h, w, org.opencv.core.CvType.CV_8U)
        val both = Mat()
        val th = 0.024 * h
        fun pt(x: Double, y: Double) = org.opencv.core.Point(Math.round(x).toDouble(), Math.round(y).toDouble())
        var best = 0.0; var bestDy = 0.0; var atZero = 0.0
        // from 0.16 higher to 0.10 lower, in steps of 0.004
        for (step in -40..25) {
            val dy = step * 0.004
            model.setTo(Scalar(0.0))
            for (s in l.segs) Imgproc.rectangle(model, pt(s.x1 * w, (s.y + dy) * h - th / 2), pt(s.x2 * w, (s.y + dy) * h + th / 2), Scalar(255.0), -1)
            for (k in l.links) Imgproc.rectangle(model, pt(k.x * w - th / 2, (k.y1 + dy) * h), pt(k.x * w + th / 2, (k.y2 + dy) * h), Scalar(255.0), -1)
            for (k in l.slopes) Imgproc.line(model, pt(k.x1 * w, (k.y1 + dy) * h), pt(k.x2 * w, (k.y2 + dy) * h), Scalar(255.0), Math.round(th).toInt())
            val total = Core.countNonZero(model)
            if (total == 0) continue
            Core.bitwise_and(model, streets, both)
            val score = Core.countNonZero(both).toDouble() / total
            if (step == 0) atZero = score
            if (score > best) { best = score; bestDy = dy }
        }
        listOf(small, hsv, streets, blue, model, both).forEach { it.release() }
        // the right layout fits 0.89-0.95, another map's up to 0.65
        val ok = best >= 0.75 && (bestDy == 0.0 || best - atZero >= 0.05)
        MacroLog.i("area map drawn ${"%.3f".format(bestDy)} lower (fit ${"%.2f".format(best)}, unshifted ${"%.2f".format(atZero)})${if (ok) "" else ": not clear, taken as 0"}")
        return if (ok) bestDy else 0.0
    }

    /** Map icons: white or coloured pixels (discs, glyphs, the party marker, the medal stars). */
    private fun iconMask(bgr: Mat): Mat {
        val hsv = Mat(); Imgproc.cvtColor(bgr, hsv, Imgproc.COLOR_BGR2HSV)
        val white = Mat(); Core.inRange(hsv, Scalar(0.0, 0.0, 216.0), Scalar(180.0, 60.0, 255.0), white)
        val color = Mat(); Core.inRange(hsv, Scalar(0.0, 60.0, 110.0), Scalar(180.0, 255.0, 255.0), color)
        Core.bitwise_or(white, color, white)
        Imgproc.morphologyEx(white, white, Imgproc.MORPH_CLOSE, Mat.ones(7, 7, org.opencv.core.CvType.CV_8U))
        hsv.release(); color.release()
        val right = (white.cols() * 0.93).toInt()
        white.submat(0, white.rows(), right, white.cols()).setTo(Scalar(0.0))
        return white
    }

    /** The streets on the area map: light grey, unsaturated lines (the side buttons are cut off). */
    private fun pathMask(bgr: Mat): Mat {
        val hsv = Mat(); Imgproc.cvtColor(bgr, hsv, Imgproc.COLOR_BGR2HSV)
        // street grey: saturation up to 48 (the map tint pulses; why: docs/knowledge-base/dungeons/toto-theater-world.md)
        val mask = Mat(); Core.inRange(hsv, Scalar(0.0, 0.0, 125.0), Scalar(180.0, 48.0, 215.0), mask)
        hsv.release()
        Imgproc.morphologyEx(mask, mask, Imgproc.MORPH_OPEN, Mat.ones(9, 9, org.opencv.core.CvType.CV_8U))
        val right = (mask.cols() * 0.93).toInt()
        mask.submat(0, mask.rows(), right, mask.cols()).setTo(Scalar(0.0))
        return mask
    }

    /** No street reaches the screen's outer edges, so a gold spot there is never the party. */
    internal fun markerCanBe(x: Double): Boolean = x > MARKER_EDGE && x < 1 - MARKER_EDGE
    private const val MARKER_EDGE = 0.06

    /** The party marker: a gold-rimmed eye, wider than tall, away from the [targets] (chest icons are gold too). */
    private fun findPartyMarkers(bgr: Mat, targets: List<Point>): List<Point> {
        val hsv = Mat(); Imgproc.cvtColor(bgr, hsv, Imgproc.COLOR_BGR2HSV)
        val mask = Mat(); Core.inRange(hsv, Scalar(12.0, 40.0, 140.0), Scalar(35.0, 200.0, 255.0), mask)
        Imgproc.morphologyEx(mask, mask, Imgproc.MORPH_CLOSE, Mat.ones(5, 5, org.opencv.core.CvType.CV_8U))
        val labels = Mat(); val stats = Mat(); val cents = Mat()
        val n = Imgproc.connectedComponentsWithStats(mask, labels, stats, cents)
        val w = bgr.cols().toDouble(); val h = bgr.rows().toDouble()
        val found = ArrayList<Pair<Double, Point>>()
        val seen = ArrayList<String>()
        for (k in 1 until n) {
            val bw = stats.get(k, Imgproc.CC_STAT_WIDTH)[0]
            val bh = stats.get(k, Imgproc.CC_STAT_HEIGHT)[0]
            val area = stats.get(k, Imgproc.CC_STAT_AREA)[0]
            val cx = cents.get(k, 0)[0] / w
            val cy = cents.get(k, 1)[0] / h
            val aspect = bw / bh
            if (area >= 300) seen += "(${"%.3f".format(cx)},${"%.3f".format(cy)} ${bw.toInt()}x${bh.toInt()} a${area.toInt()})"
            // the eye is wider than tall (quest "!" markers are taller); its size follows the map's zoom
            if (area < 220 || aspect < 1.05 || aspect > 1.9 || bw < 24 || bw > 110) continue
            if (!markerCanBe(cx)) continue
            if (targets.any { abs(cx - it.x) < 0.02 && abs(cy - it.y) < 0.04 }) continue
            found += area * (1.0 - abs(aspect - 1.35)) to Point(cx, cy)
        }
        listOf(hsv, mask, labels, stats, cents).forEach { it.release() }
        if (found.isEmpty()) MacroLog.i("map blobs (${bgr.cols()}x${bgr.rows()}): ${seen.joinToString(" ")}")
        return found.sortedByDescending { it.first }.map { it.second }
    }

    /**
     * Quest "!" markers on the area map: green badges. One can sit on top of another icon
     * (e.g. the cat's feather) and hide it. Biggest first; the side buttons are left out.
     */
    fun findQuestMarkers(bgr: Mat): List<Point> {
        val hsv = Mat(); Imgproc.cvtColor(bgr, hsv, Imgproc.COLOR_BGR2HSV)
        val mask = Mat(); Core.inRange(hsv, Scalar(40.0, 110.0, 110.0), Scalar(85.0, 255.0, 255.0), mask)
        Imgproc.morphologyEx(mask, mask, Imgproc.MORPH_CLOSE, Mat.ones(5, 5, org.opencv.core.CvType.CV_8U))
        val labels = Mat(); val stats = Mat(); val cents = Mat()
        val n = Imgproc.connectedComponentsWithStats(mask, labels, stats, cents)
        val w = bgr.cols().toDouble(); val h = bgr.rows().toDouble()
        val found = ArrayList<Pair<Double, Point>>()
        for (k in 1 until n) {
            val bw = stats.get(k, Imgproc.CC_STAT_WIDTH)[0] / w
            val bh = stats.get(k, Imgproc.CC_STAT_HEIGHT)[0] / h
            val area = stats.get(k, Imgproc.CC_STAT_AREA)[0]
            val cx = cents.get(k, 0)[0] / w
            val cy = cents.get(k, 1)[0] / h
            // a badge a few % of the screen, roughly as tall as wide (in screen units), not a long line
            if (bw < 0.008 || bw > 0.06 || bh < 0.015 || bh > 0.13) continue
            val aspect = (bw * w) / (bh * h)
            if (aspect < 0.35 || aspect > 1.6) continue
            if (area < 0.35 * bw * w * bh * h) continue // mostly filled, not a ring of grass
            if (cx > 0.93 || cy < 0.08 || cy > 0.92) continue
            found += area to Point(cx, cy)
        }
        listOf(hsv, mask, labels, stats, cents).forEach { it.release() }
        return found.sortedByDescending { it.first }.map { it.second }
    }

    /** The sizes an icon is looked for at, against its asset. */
    val ICON_SIZES = listOf(0.8, 1.0, 1.25)

    /** Every place an icon (an asset PNG) shows on the grey [frame], at a few sizes, best first. */
    fun findIcons(ctx: Context, frame: Frame, asset: String, min: Double = 0.75, cache: MutableMap<String, Mat> = icons, sizes: List<Double> = ICON_SIZES): List<Point> {
        val t = cache.getOrPut(asset) {
            runCatching { ctx.assets.open(asset).use { it.readBytes() } }.getOrNull()
                ?.let { Imgcodecs.imdecode(MatOfByte(*it), Imgcodecs.IMREAD_GRAYSCALE) } ?: Mat()
        }
        if (t.empty()) return emptyList()
        val hits = ArrayList<Pair<Double, Point>>()
        for (k in sizes) {
            val s = Mat(); Imgproc.resize(t, s, Size(0.0, 0.0), k, k)
            if (s.rows() >= frame.gray.rows() || s.cols() >= frame.gray.cols()) { s.release(); continue }
            val r = Mat(); Imgproc.matchTemplate(frame.gray, s, r, Imgproc.TM_CCOEFF_NORMED)
            // take peaks one by one, blanking each so the next copy of the icon shows
            repeat(12) {
                val mm = Core.minMaxLoc(r)
                if (mm.maxVal < min) return@repeat
                val p = Point((mm.maxLoc.x + s.cols() / 2.0) / frame.width, (mm.maxLoc.y + s.rows() / 2.0) / frame.height)
                hits += mm.maxVal to p
                Imgproc.rectangle(r, org.opencv.core.Point(mm.maxLoc.x - s.cols() / 2.0, mm.maxLoc.y - s.rows() / 2.0),
                    org.opencv.core.Point(mm.maxLoc.x + s.cols() / 2.0, mm.maxLoc.y + s.rows() / 2.0), Scalar(-1.0), -1)
            }
            s.release(); r.release()
        }
        // the sizes find the same icons: keep one per spot
        val out = ArrayList<Point>()
        for ((_, p) in hits.sortedByDescending { it.first }) if (out.none { abs(it.x - p.x) < 0.02 && abs(it.y - p.y) < 0.03 }) out += p
        return out
    }

    /**
     * Every place a round icon (an asset PNG, its disc only) shows on the grey [frame], at a few sizes, best
     * first. The match counts the disc only, so the street behind the icon does not change the score.
     */
    fun findDiscs(ctx: Context, frame: Frame, asset: String, min: Double = 0.8): List<Point> {
        val t = icons.getOrPut(asset) {
            runCatching { ctx.assets.open(asset).use { it.readBytes() } }.getOrNull()
                ?.let { Imgcodecs.imdecode(MatOfByte(*it), Imgcodecs.IMREAD_GRAYSCALE) } ?: Mat()
        }
        if (t.empty()) return emptyList()
        val hits = ArrayList<Pair<Double, Point>>()
        for (k in listOf(0.8, 1.0, 1.25)) {
            val s = Mat(); Imgproc.resize(t, s, Size(0.0, 0.0), k, k)
            if (s.rows() >= frame.gray.rows() || s.cols() >= frame.gray.cols()) { s.release(); continue }
            val m = Mat.zeros(s.size(), CvType.CV_8U)
            Imgproc.circle(m, org.opencv.core.Point(s.cols() / 2.0, s.rows() / 2.0), s.cols() / 2 - 1, Scalar(255.0), -1)
            val r = Mat(); Imgproc.matchTemplate(frame.gray, s, r, Imgproc.TM_SQDIFF_NORMED, m)
            Core.patchNaNs(r, 1.0)
            val q = Mat(); Core.subtract(Mat(r.size(), CvType.CV_32F, Scalar(1.0)), r, q)
            repeat(16) {
                val mm = Core.minMaxLoc(q)
                if (mm.maxVal < min) return@repeat
                val p = Point((mm.maxLoc.x + s.cols() / 2.0) / frame.width, (mm.maxLoc.y + s.rows() / 2.0) / frame.height)
                hits += mm.maxVal to p
                Imgproc.rectangle(q, org.opencv.core.Point(mm.maxLoc.x - s.cols() / 2.0, mm.maxLoc.y - s.rows() / 2.0),
                    org.opencv.core.Point(mm.maxLoc.x + s.cols() / 2.0, mm.maxLoc.y + s.rows() / 2.0), Scalar(0.0), -1)
            }
            s.release(); r.release(); q.release(); m.release()
        }
        val out = ArrayList<Point>()
        for ((_, p) in hits.sortedByDescending { it.first }) if (out.none { abs(it.x - p.x) < 0.02 && abs(it.y - p.y) < 0.03 }) out += p
        return out
    }

    private val icons = HashMap<String, Mat>()

    /**
     * The streets ([Seg]) and the stairs between them ([Link]) on a street mask ([w] x [h], row
     * by row, non-zero = street): a street is a band of rows a few % of the screen thick that
     * holds a long horizontal run; a link is a narrow vertical run joining two bands. Map icons
     * cover parts of a street, so short gaps are bridged. Approximate (a stone floor is noisy):
     * it is what the cat survey starts from, checked by a person before it becomes a route.
     */
    fun streetsOf(mask: ByteArray, w: Int, h: Int, icons: ByteArray? = null, linkCover: Double = 0.7): Layout {
        fun on(x: Int, y: Int) = mask[y * w + x].toInt() != 0
        // an icon drawn on a street hides its pixels: next to a street, icon pixels count as street (a gap with no icon is a real gap)
        fun ic(x: Int, y: Int) = icons != null && icons[y * w + x].toInt() != 0
        val gap = (w * 0.03).toInt()
        val xMax = (w * 0.93).toInt()
        val yTop = (h * 0.12).toInt()
        val yBot = (h * 0.90).toInt()
        /** Runs of true in [cols] (gaps up to [gap] bridged) at least [min] long, as (from, to). */
        fun runs(cols: BooleanArray, min: Int): List<IntArray> {
            val out = ArrayList<IntArray>()
            var start = -1; var end = -1
            for (x in cols.indices) if (cols[x]) {
                if (start < 0) start = x else if (x - end > gap) { if (end - start + 1 >= min) out += intArrayOf(start, end); start = x }
                end = x
            }
            if (start >= 0 && end - start + 1 >= min) out += intArrayOf(start, end)
            return out
        }
        // 1. rows holding a long run
        val streetRow = BooleanArray(h)
        for (y in yTop until yBot) streetRow[y] = runs(BooleanArray(xMax) { on(it, y) }, (w * 0.05).toInt()).isNotEmpty()
        // 2. bands of such rows (a one-row break bridged), a street's thickness
        class Band(val top: Int, val bottom: Int, val segs: List<IntArray>) { val y get() = (top + bottom) / 2.0 / h }
        val bands = ArrayList<Band>()
        var y = yTop
        while (y < yBot) {
            if (!streetRow[y]) { y++; continue }
            val top = y
            var bottom = y
            while (y < yBot && (streetRow[y] || (y + 1 < yBot && streetRow[y + 1]))) { if (streetRow[y]) bottom = y; y++ }
            val thick = bottom - top + 1
            if (thick < h * 0.008 || thick > h * 0.07) continue  // a speck, or a plaza / big grey area
            val cOn = BooleanArray(xMax) { x -> (top..bottom).count { on(x, it) } * 2 >= thick }
            val cols = if (icons == null) cOn else {
                val pre = IntArray(xMax + 1); for (x in 0 until xMax) pre[x + 1] = pre[x] + (if (cOn[x]) 1 else 0)
                val r = gap * 3 / 2
                BooleanArray(xMax) { x ->
                    cOn[x] || ((top..bottom).count { ic(x, it) }.toDouble() >= maxOf(1.0, thick * 0.15) &&
                        pre[minOf(xMax, x + r + 1)] - pre[maxOf(0, x - r)] > 0)
                }
            }
            val segs = runs(cols, (w * 0.03).toInt())
            if (segs.isNotEmpty()) bands += Band(top, bottom, segs)
        }
        val segs = bands.flatMap { b -> b.segs.map { Seg(b.y, it[0].toDouble() / w, it[1].toDouble() / w) } }
        // 3. links: a narrow column of street pixels filling the gap between two bands, the street
        // above and the one below both reaching it (bands in between must have no street there)
        val links = ArrayList<Link>()
        fun covers(b: Band, x: Int, slack: Int) = b.segs.any { x >= it[0] - slack && x <= it[1] + slack }
        for (i in bands.indices) for (j in i + 1 until bands.size) {
            val a = bands[i]; val b = bands[j]
            val rows = (a.bottom + 1 until b.top).filter { r -> (i + 1 until j).none { r in bands[it].top..bands[it].bottom } }
            if (rows.size < 3) continue
            val cols = BooleanArray(xMax) { x ->
                covers(a, x, gap) && covers(b, x, gap) && (i + 1 until j).none { covers(bands[it], x, 0) } &&
                    (rows.count { on(x, it) } >= rows.size * linkCover || (icons != null && rows.count { on(x, it) || ic(x, it) } >= rows.size * (if (linkCover < 0.7) 0.7 else 0.9)))
            }
            val groups = ArrayList<IntArray>()
            for (x in 0 until xMax) if (cols[x]) {
                if (groups.isNotEmpty() && x - groups.last()[1] <= 3) groups.last()[1] = x else groups += intArrayOf(x, x)
            }
            for (g in groups) {
                val width = g[1] - g[0] + 1
                if (width < w * 0.003 || width > w * 0.05) continue
                links += Link((g[0] + g[1]) / 2.0 / w, a.y, b.y)
            }
        }
        return Layout(segs, links)
    }

    // --- walking a known layout (maps whose unexplored parts are hidden) ---------------
    /** A street: a row at height [y] from [x1] to [x2] (area-map coordinates, 0..1 of the screen). */
    data class Seg(val y: Double, val x1: Double, val x2: Double)
    /** Stairs/arrow between two streets at [x]: from height [y1] up/down to [y2]. */
    data class Link(val x: Double, val y1: Double, val y2: Double)
    /** A sloped street from (x1, y1), the end of one street, to (x2, y2), the start of another: walked by one sideways hold. */
    data class Slope(val x1: Double, val y1: Double, val x2: Double, val y2: Double)
    class Layout(val segs: List<Seg>, val links: List<Link>, val slopes: List<Slope> = emptyList(), val warps: List<Warp> = emptyList()) {
        /** The same map with other streets and stairs: the slopes and "!" pairs stay. */
        fun with(segs: List<Seg> = this.segs, links: List<Link> = this.links) = Layout(segs, links, slopes, warps)
        /** [s] and every street joined to it by slopes, west to east (dungeon_routes.road). */
        fun road(s: Seg): List<Seg> {
            if (slopes.isEmpty()) return listOf(s)
            val out = mutableListOf(s)
            var i = 0
            while (i < out.size) {
                val a = out[i++]
                for (k in slopes) {
                    val next = when {
                        abs(a.y - k.y1) < SLOPE_TOL && abs(a.x2 - k.x1) < SLOPE_TOL -> segs.filter { abs(it.y - k.y2) < SLOPE_TOL && abs(it.x1 - k.x2) < SLOPE_TOL }
                        abs(a.y - k.y2) < SLOPE_TOL && abs(a.x1 - k.x2) < SLOPE_TOL -> segs.filter { abs(it.y - k.y1) < SLOPE_TOL && abs(it.x2 - k.x1) < SLOPE_TOL }
                        else -> continue
                    }
                    for (b in next) if (b !in out) out += b
                }
            }
            return out.sortedBy { it.x1 }
        }

        /** How far west and east a hold on [s] can walk. */
        fun lo(s: Seg): Double = if (slopes.isEmpty()) s.x1 else road(s).minOf { it.x1 }
        fun hi(s: Seg): Double = if (slopes.isEmpty()) s.x2 else road(s).maxOf { it.x2 }

        /** Whether one hold leads from [a] to [b]. */
        fun sameRoad(a: Seg?, b: Seg?): Boolean = if (a == null || b == null) a == b else b in road(a)

        /** The height of [s]'s road at [x]: a street's row, or along a slope between two. */
        fun yAt(s: Seg, x: Double): Double {
            if (slopes.isEmpty()) return s.y
            val r = road(s)
            r.firstOrNull { x >= it.x1 && x <= it.x2 }?.let { return it.y }
            for ((a, b) in r.zipWithNext()) if (x > a.x2 && x < b.x1) return a.y + (b.y - a.y) * (x - a.x2) / (b.x1 - a.x2)
            return s.y
        }

        /** The spot on [s]'s road at [x], held to the road's ends. */
        fun snap(s: Seg, x: Double): Point {
            val at = x.coerceIn(lo(s), hi(s))
            return Point(at, yAt(s, at))
        }
    }
    /** Two "!" spots that move the party from one to the other, both ways ([takeWarp]). */
    data class Warp(val x1: Double, val y1: Double, val x2: Double, val y2: Double)
    /** A slope's end is on a street's end within this much (dungeon_routes.LINK_TOL). */
    private const val SLOPE_TOL = 0.02

    /** Map units walked per second of holding; re-measured after every undisturbed walk. */
    var speed = WALK_PER_S

    internal sealed class Move {
        data class Walk(val x: Double) : Move()
        data class Climb(val up: Boolean) : Move()
        /** Press the "!" here: the party is moved to [to]. */
        data class Warp(val to: Point) : Move()
    }

    private fun segOf(l: Layout, p: Point): Seg? = l.segs.filter { abs(it.y - p.y) < ROW_TOL * 1.5 && p.x > it.x1 - 0.04 && p.x < it.x2 + 0.04 }
        .minByOrNull { abs(it.y - p.y) + maxOf(0.0, it.x1 - p.x, p.x - it.x2) }

    /** Shortest way from [from] to [to] over the layout's streets and stairs (Dijkstra on a small graph). */
    internal fun route(l: Layout, from: Point, to: Point): List<Move>? {
        val a = segOf(l, from) ?: return null
        val b = segOf(l, to) ?: return null
        data class Node(val seg: Seg, val x: Double)
        val nodes = ArrayList<Node>()
        nodes += Node(a, from.x.coerceIn(l.lo(a), l.hi(a))); nodes += Node(b, to.x.coerceIn(l.lo(b), l.hi(b)))
        val linkEnds = HashMap<Int, Pair<Int, Int>>()
        for ((k, ln) in l.links.withIndex()) {
            // a stair lands on the street piece nearest to it (pieces can end just short of a stair)
            fun landing(y: Double) = l.segs.filter { abs(it.y - y) < 0.02 && ln.x in it.x1 - 0.02..it.x2 + 0.02 }
                .minByOrNull { maxOf(0.0, it.x1 - ln.x, ln.x - it.x2) }
            val s1 = landing(ln.y1) ?: continue
            val s2 = landing(ln.y2) ?: continue
            nodes += Node(s1, ln.x); nodes += Node(s2, ln.x)
            linkEnds[k] = (nodes.size - 2) to (nodes.size - 1)
        }
        val warpEnds = HashSet<Pair<Int, Int>>()
        for (w in l.warps) {
            val s1 = segOf(l, Point(w.x1, w.y1)) ?: continue
            val s2 = segOf(l, Point(w.x2, w.y2)) ?: continue
            nodes += Node(s1, w.x1.coerceIn(l.lo(s1), l.hi(s1))); nodes += Node(s2, w.x2.coerceIn(l.lo(s2), l.hi(s2)))
            warpEnds += (nodes.size - 2) to (nodes.size - 1); warpEnds += (nodes.size - 1) to (nodes.size - 2)
        }
        val n = nodes.size
        val dist = DoubleArray(n) { Double.MAX_VALUE }
        val prev = IntArray(n) { -1 }
        val done = BooleanArray(n)
        dist[0] = 0.0
        val climbs = HashSet<Pair<Int, Int>>()
        linkEnds.values.forEach { (i, j) -> climbs += i to j; climbs += j to i }
        repeat(n) {
            val u = (0 until n).filter { !done[it] }.minByOrNull { dist[it] } ?: return@repeat
            if (dist[u] == Double.MAX_VALUE) return@repeat
            done[u] = true
            for (v in 0 until n) {
                if (done[v]) continue
                val w = when {
                    (u to v) in climbs || (u to v) in warpEnds -> 0.06
                    l.sameRoad(nodes[u].seg, nodes[v].seg) -> abs(nodes[u].x - nodes[v].x)
                    else -> continue
                }
                if (dist[u] + w < dist[v]) { dist[v] = dist[u] + w; prev[v] = u }
            }
        }
        if (dist[1] == Double.MAX_VALUE) return null
        val path = ArrayList<Int>()
        var c = 1
        while (c != -1) { path += c; c = prev[c] }
        path.reverse()
        val moves = ArrayList<Move>()
        for (i in 1 until path.size) {
            val u = nodes[path[i - 1]]; val v = nodes[path[i]]
            if ((path[i - 1] to path[i]) in warpEnds) moves += Move.Warp(Point(v.x, l.yAt(v.seg, v.x)))
            else if ((path[i - 1] to path[i]) in climbs) moves += Move.Climb(v.seg.y < u.seg.y)
            else moves += Move.Walk(v.x)
        }
        return moves
    }

    /** The walk [a] → [b] over the layout's streets as (null, x) = walk to x, (true/false, x) = climb up/down at x; null when unreachable. */
    fun moves(layout: Layout, a: Point, b: Point): List<Pair<Boolean?, Double>>? {
        var x = a.x
        // (a "!" pair has no word here: these moves are for reachability and maps without one; [Route.plan] reads [route])
        return route(layout, a, b)?.mapNotNull { m ->
            when (m) {
                is Move.Walk -> { x = m.x; null to m.x }
                is Move.Climb -> m.up to x
                is Move.Warp -> { x = m.to.x; null }
            }
        }
    }

    /** How far [a] → [b] is over the layout's streets (climbs count a little): for planning an order. */
    fun pathCost(layout: Layout, a: Point, b: Point): Double {
        val moves = route(layout, a, b) ?: return 9.0
        var x = a.x
        var cost = 0.0
        for (m in moves) when (m) {
            is Move.Walk -> { cost += abs(m.x - x); x = m.x }
            is Move.Climb -> cost += 0.06
            is Move.Warp -> { cost += 0.06; x = m.to.x }
        }
        return cost
    }

    /** How close the party must stand to a "!" of a pair. */
    private const val WARP_REACH = 0.01

    /**
     * Press the "!" of a pair ([Warp]) where the party stands. A question is answered Yes only when it names no cost and
     * is not about leaving. False when no "!" shows or the question is turned down; the caller reads where the party is.
     */
    fun takeWarp(ctx: Context): Boolean {
        var mark: Match? = null
        val until = System.currentTimeMillis() + 3000
        while (mark == null && System.currentTimeMillis() < until) {
            ctx.refresh()
            mark = ctx.find("field_interact_bubble") ?: ctx.find("field_interact_bubble_core")
            if (mark == null) ctx.wait(0.3)
        }
        if (mark == null) { MacroLog.i("\"!\" pair: no \"!\" shows where the party stands"); return false }
        ctx.tap(mark); ctx.wait(1.5)
        val lines = ctx.readText()
        val yes = lines.firstOrNull { Ocr.norm(it.text) == "yes" }
        val no = lines.firstOrNull { Ocr.norm(it.text) == "no" }
        if (yes != null && no != null) {
            val text = lines.joinToString(" ") { it.text }
            val words = Ocr.norm(text)
            if (Price.refuses(text) || "leave" in words || "exit" in words) {
                MacroLog.i("\"!\" pair: '${text.take(120)}' → No"); ctx.tapExact(no.center); ctx.wait(1.0)
                return false
            }
            MacroLog.i("\"!\" pair: '${text.take(120)}' → Yes"); ctx.tapExact(yes.center)
        }
        ctx.wait(2.0)
        return true
    }

    private const val WALK_LOOKS = 24

    /** Map looks a walk of [moves] moves gets: each move and some to spare, never fewer than the usual. */
    internal fun walkLooks(moves: Int): Int = maxOf(WALK_LOOKS, moves + moves / 2 + 4)

    /**
     * Walk to [goal] over a known [layout]: read the party marker, plan, do the first move,
     * look again. [onStep] runs after every move and says whether a battle interrupted it.
     */
    fun walkLayout(ctx: Context, layout: Layout, goal: Point, onStep: () -> Boolean, tries: Int? = null, tolerance: Double = 0.012, verifyEnd: Boolean = false): Boolean {
        var stuck = 0
        var nudge = 0
        var climbedAt: Point? = null
        var lastWalk: Double? = null
        var lastTarget = -1.0
        var overshot = false
        var gain = 1.0
        var known: Point? = null
        var expect: Point? = null
        var lastParty: Point? = null
        // one look a move: a long route (many stairs) gets more than the usual looks, set from its first plan
        var limit = tries ?: WALK_LOOKS
        var done = 0
        var sized = tries != null
        while (done++ < limit) {
            // where we are: worked out from the last undisturbed walk (no map needed), else read on the map
            val reckoned = known
            known = null
            val view = if (reckoned == null) look(ctx, why = "walking a layout on the area map") { emptyList() } else null
            // chests already walked past show on the map in gold too: take the candidate on a street
            // nearest to where the party should be, not just the most marker-like blob
            val onStreets = view?.candidates?.filter { segOf(layout, it) != null }.orEmpty()
            val party = reckoned ?: expect?.let { e -> onStreets.minByOrNull { abs(it.x - e.x) + 2 * abs(it.y - e.y) } } ?: onStreets.firstOrNull()
            if (party == null) {
                MacroLog.i("party marker not on the known streets (saw ${view?.candidates?.take(3)})")
                // (a battle that started is fought first: the map can't open over it)
                if (onStep()) continue
                if (++stuck >= 5) return false
                continue
            }
            if (reckoned == null) pendingSpeed?.let { (x0, ms, d) ->
                // learn this map's walking speed from an undisturbed walk (a wall stops it early)
                val moved = abs(party.x - x0)
                if (ms > 400 && moved > 0.01 && moved < abs(d) * 1.6) speed = (0.5 * speed + 0.5 * moved / (ms / 1000.0)).coerceIn(0.01, 0.08)
                pendingSpeed = null
            }
            val moves = route(layout, party, goal) ?: return false.also { MacroLog.i("no route from $party to $goal") }
            if (!sized) { limit = walkLooks(moves.size); sized = true }
            MacroLog.i("at (${"%.3f".format(party.x)}, ${"%.3f".format(party.y)}) → (${"%.3f".format(goal.x)}, ${"%.3f".format(goal.y)}): ${moves.joinToString(" ")}")
            // a walk can be skipped when we're nearly there, but stairs only take the party standing on them
            val first = moves.withIndex().firstOrNull { (i, m) ->
                // (the shortest step moves ~0.01: once a step overshot the stairs, take them from here)
                val tol = when (moves.getOrNull(i + 1)) {
                    is Move.Climb -> if (overshot) 0.012 else 0.005
                    is Move.Warp -> minOf(tolerance, WARP_REACH)
                    else -> tolerance
                }
                !(m is Move.Walk && abs(m.x - party.x) < tol)
            }?.value ?: return true
            if (lastParty != null && abs(lastParty!!.x - party.x) < 0.005 && abs(lastParty!!.y - party.y) < 0.01) stuck++ else stuck = 0
            if (stuck >= 5) return false.also { MacroLog.i("not moving any more at $party") }
            lastParty = party
            when (first) {
                is Move.Walk -> {
                    val d = first.x - party.x
                    // walking past the spot and back: shorter steps each time (and the stairs taken from closer)
                    if (lastWalk != null && lastWalk!! * d < 0 && abs(lastTarget - first.x) < 0.001) { overshot = true; gain *= 0.5 } else if (!overshot) gain = 1.0
                    lastWalk = d; lastTarget = first.x
                    val ms = (abs(d) / speed * 1000 * gain).toLong().coerceIn(40, 12000)
                    Stick.walk(ctx, if (d > 0) 1.0 else -1.0, ms)
                    ctx.wait(0.5)
                    val toY = segOf(layout, party)?.takeIf { layout.slopes.isNotEmpty() }?.let { layout.yAt(it, first.x) } ?: party.y
                    expect = Point(first.x, toY)
                    val battle = onStep()
                    if (!battle && gain == 1.0) pendingSpeed = Triple(party.x, ms, d)
                    // an undisturbed walk to a street's end stops at the wall: trust it without a look
                    // (stairs need the real position, so a walk before them is checked on the map)
                    val idx = moves.indexOf(first)
                    val seg = segOf(layout, party)
                    val toEnd = seg != null && (abs(first.x - layout.lo(seg)) < 0.006 || abs(first.x - layout.hi(seg)) < 0.006)
                    if (!battle && toEnd && moves.getOrNull(idx + 1) !is Move.Climb) {
                        // (a final walk that must really arrive, [verifyEnd], is checked on the map: a wall the layout does not know stops the party early)
                        if (!(verifyEnd && idx == moves.size - 1)) {
                            known = Point(first.x, toY)
                            if (idx == moves.size - 1) return true
                        }
                    }
                }
                is Move.Warp -> {
                    lastWalk = null; overshot = false; gain = 1.0
                    expect = first.to
                    takeWarp(ctx)
                    onStep()
                }
                is Move.Climb -> {
                    lastWalk = null; overshot = false; gain = 1.0
                    // the last flick here did nothing: shuffle a little either side of the stairs first
                    if (climbedAt?.let { abs(it.x - party.x) < 0.01 && abs(it.y - party.y) < ROW_TOL } == true) {
                        nudge++
                        hold(ctx, if (nudge % 2 == 1) 1.0 else -1.0, 0.003 * ((nudge + 1) / 2))
                    } else nudge = 0
                    climbedAt = party
                    expect = null
                    flick(ctx, first.up)
                    onStep()
                }
            }
        }
        MacroLog.i("gave up walking to $goal after $limit looks (the last move may have been a climb: the next walk plans from where the party stands)")
        return false
    }

    /**
     * Walks stored [moves] (null = walk to x, true/false = climb up/down at x) from street position [start] without map looks,
     * except one look after each climb: the party's row must have changed (else the climb missed and false is returned), and its
     * x is read again so the next walk starts from the real spot; the last walk is checked on the map the same way (up to 4 x
     * corrections), as a hold stops short of its target. False also when a battle interrupted a move; the caller then
     * walks live from a fresh look.
     */
    fun walkMoves(ctx: Context, start: Point, moves: List<Pair<Boolean?, Double>>, onStep: () -> Boolean, layout: Layout? = null,
                  table: Route.Table? = null, endsAtStar: Boolean = false, mapKey: String = "", endsAtStatue: Boolean = false,
                  seesBubble: () -> Boolean = { false }, onBlocked: () -> Boolean = { false }): Boolean {
        lastFailedClimb = null
        lastShutBlockage = null
        var x = start.x
        var y = start.y
        // [table] given (a dungeon that reads no minimap): holds come from the hold table, a climb is taken from the stored spot with no look
        // and counts when the view changed ("anchored"); a look is the fallback, with its reason
        var lastHoldMs = 0L
        var lastHoldDir = 0.0
        // by the hold-time formula against this map's scale and learned fit; a [watched] hold's finger stays down a little longer
        fun holdFor(d: Double, gain: Double = 1.0, watched: Boolean = false): Long =
            if (table != null) {
                val scale = table.scale * fitOf(mapKey)
                val late = if (watched) Route.lateMs(WalkModel.askMs(abs(d), 0L, scale)) else 0L
                (WalkModel.askMs(abs(d), late, scale) * gain).toLong().coerceIn(40, 12000)
            } else (abs(d) / speed * 1000 * gain).toLong().coerceIn(40, 12000)
        // a look blocked by a game box over the field is not "party not seen": fight or look once more, never flick blind
        class Cut : RuntimeException()
        // the party's spot is read on the minimap ([layout] given); the area map only when that read is not clear (each such look is reasoned and counted)
        var goalX = start.x
        fun seen(why: String = "walking a stored leg"): Point? {
            // (not on a scrolling map: the leg's goal counts as a near spot here, so a wrong read by it would pass)
            if (layout != null && !MiniMap.off && (align == null || MiniMap.compare)) {
                val here = Point(x, y)
                val near = listOfNotNull(here, Point(goalX, y), Route.climbed(layout, here, true, 0.05), Route.climbed(layout, here, false, 0.05))
                val mini = try { MiniMap.locate(ctx, layout, near) } catch (e: Exception) { null }
                if (mini != null && !MiniMap.compare) return mini.at
                if (mini != null) MacroLog.i("minimap check ($why): minimap (${"%.3f".format(mini.at.x)}, ${"%.3f".format(mini.at.y)})")
            }
            var v = look(ctx, why = "$why (${if (MiniMap.off) "no minimap on this map" else "the minimap read was not clear"})") { emptyList() }
            if (v.blocked) {
                if (onStep()) throw Cut()
                v = look(ctx, why = "$why (a box covered the field)") { emptyList() }
                if (v.blocked) { MacroLog.i("known leg: the area map is blocked by a box over the field; the leg stops here (no blind moves)"); throw Cut() }
            }
            // the party's spot with the hold walked before it: the next build fits the hold table from these pairs
            Trail.event(ctx, "look", "why" to why, "map" to mapKey, "followed" to listOf(x, y), "party" to v.party?.let { listOf(it.x, it.y) },
                "hold_ms" to lastHoldMs, "dir" to lastHoldDir, "fit" to fitOf(mapKey))
            return v.party
        }
        // a stored hold of [dist] map widths toward [dir] by the table, watched: when the field's menu button goes (something stopped the party)
        // or a battle comes, it is waited out and only the rest is walked, with no look. False when the leg has to stop here
        fun tableWalk(dir: Double, dist: Double): Boolean {
            var left = dist
            var rests = 0
            var walkedAgain = false
            // where this walk ends; a pause is only looked for toward a spot mid-street (a walk into a wall stands still there)
            val goal = x + dir * dist
            val seg = layout?.let { Route.segOf(it, Point(x, y)) }
            val checkPause = layout != null && seg != null && goal > layout.lo(seg) + 0.004 && goal < layout.hi(seg) - 0.004 &&
                Route.pauseCheck(layout, x, goal)
            while (true) {
                val ms = holdFor(left, watched = true)
                lastHoldMs = ms; lastHoldDir = dir
                val w = Route.watchedWalk(ctx, dir > 0, ms, checkPause)
                ctx.wait(0.1)
                var fought = onStep()
                ctx.refresh()
                var back = ctx.find("field_menu_button") != null
                var goneMs = 0L
                var text: List<String>? = null
                if (!back) {
                    val t0 = System.currentTimeMillis()
                    while (!back && System.currentTimeMillis() - t0 < CUT_WAIT_MS) {
                        ctx.wait(0.3)
                        ctx.refresh()
                        if (Battle.inBattle(ctx)) fought = onStep() || fought else back = ctx.find("field_menu_button") != null
                        // what stands on the screen while the button is gone, kept for the trail
                        if (!back && text == null && System.currentTimeMillis() - t0 >= CUT_GONE_MS) text = ctx.readText().map { it.text }
                    }
                    goneMs = System.currentTimeMillis() - t0
                }
                if (!fought && !w.cancelled && goneMs < CUT_GONE_MS) {
                    // the view stood still on the way: the party was paused, or only the camera. Read the spot and walk only
                    // what it shows is left; still short a second time: the leg stops, the map is read
                    val lost = WalkModel.lost(w.still.orEmpty(), w.slideMs) * table!!.scale * fitOf(mapKey)
                    if (lost <= 0.004) return true
                    val spans = w.still.orEmpty().joinToString(" ") { "${it.fromMs}-${it.toMs}" }
                    val rest = Route.leftAfterStill(goal, seen("the view stood still in the walk")?.x, dir.toInt(), lost)
                    if (rest == null || rest <= 0.0) {
                        MacroLog.i("known leg: the ${ms}ms hold stood still ($spans ms), " +
                            (if (rest == null) "and the spot can't be read: not walking more" else "but the party is there"))
                        return true
                    }
                    if (walkedAgain) {
                        MacroLog.i("known leg: the ${ms}ms hold stood still again ($spans ms): reading the map")
                        return false
                    }
                    walkedAgain = true
                    left = rest
                    MacroLog.i("known leg: the ${ms}ms hold stood still ($spans ms); the map shows ${"%.3f".format(left)} still to walk")
                    continue
                }
                val rest = Route.cutRest(table!!, fitOf(mapKey), left, w.firstWalk, w.lastWalk, w.slideMs, w.lateStart)
                Trail.event(ctx, "cut_hold", "map" to mapKey, "from" to listOf(x, y), "dir" to dir, "hold_ms" to ms, "last_walk_ms" to w.lastWalk,
                    "no_menu_ms" to goneMs, "battle" to fought, "rest" to rest, "text" to text)
                MacroLog.i("known leg: the ${ms}ms hold was cut (walking seen to ${w.lastWalk}ms, ${if (fought) "battle fought" else "no menu button for ${goneMs}ms"}); " +
                    "${"%.3f".format(rest)} of ${"%.3f".format(left)} left")
                // no walking frame at all: nothing to measure the rest from (a battle ends the leg, the caller looks)
                if (w.lastWalk == 0L) return !fought
                if (!back && !fought) return false
                if (rest <= 0.004) return true
                if (++rests > 2) return false
                left = rest
            }
        }
        try {
        // a correction walk of >= 400 ms tells the real speed: the next walks of this tour use it (fewer correcting looks)
        var spd = speed
        fun learn(ms: Long, before: Double, after: Double) {
            val moved = abs(after - before)
            if (table != null) {
                // the formula's distance against the distance walked: the map's fit (real / formula), blended in (one stroke: held = asked)
                val want = WalkModel.walked(ms, ms) * table.scale
                if (ms >= 400 && moved > 0.01 && want > 0 && moved >= 0.3 * want) fits[mapKey] = (0.5 * fitOf(mapKey) + 0.5 * moved / want).coerceIn(0.4, 1.6)
                return
            }
            // a walk held back by a "!" or a wall moves far less than its time says: not the party's speed (kept out so one blocked walk
            // doesn't slow every later hold)
            if (ms >= 400 && moved > 0.01 && moved >= learnFloor(spd, ms)) spd = (0.5 * spd + 0.5 * moved / (ms / 1000.0)).coerceIn(0.01, 0.08)
        }
        for ((idx, mv) in moves.withIndex()) {
            val (up, rawAt) = mv
            // "X x": walk to x as any walk, then press the "!" in front (a blockage: the blocked-walk hook answers the tool prompt) until none is left
            val clear = up == null && rawAt >= CLEAR / 2
            val at = if (clear) rawAt - CLEAR else rawAt
            goalX = at
            if (up == null) {
                val d = at - x
                if (abs(d) > 0.004) {
                    if (table != null) {
                        val dir = if (d > 0) 1.0 else -1.0
                        if (!tableWalk(dir, abs(d))) {
                            // a cut walk to a statue: its "!" tells whether the party got there; if not, the walk is taken once more
                            if (idx != moves.lastIndex || !endsAtStatue) return false
                            if (seesBubble()) {
                                MacroLog.i("known leg: the walk to x ${"%.3f".format(at)} was cut, the statue's \"!\" shows: there, no look")
                                return true
                            }
                            MacroLog.i("known leg: the walk to x ${"%.3f".format(at)} was cut and the statue's \"!\" is not in sight: walking it once more")
                            Stick.walk(ctx, dir, holdFor(abs(d)))
                            ctx.wait(0.5)
                            onStep()
                            if (!seesBubble()) return false
                            MacroLog.i("known leg: the statue's \"!\" shows: there, no look")
                            return true
                        }
                    } else {
                        val ms = (abs(d) / spd * 1000).toLong().coerceIn(40, 12000)
                        lastHoldMs = ms; lastHoldDir = if (d > 0) 1.0 else -1.0
                        Stick.walk(ctx, if (d > 0) 1.0 else -1.0, ms)
                        ctx.wait(0.5)
                        if (onStep()) return false
                    }
                }
                x = at
                // (a walk over a slope ends on another row)
                if (layout != null && layout.slopes.isNotEmpty()) Route.segOf(layout, Point(x, y))?.let { y = layout.yAt(it, x) }
                // looks correct the hold's drift onto x (a hold stops short of its target by ~0.02), as before a climb: a "!" is then in reach.
                // A walk that does not move the party has a "!" in front of it: it is pressed (up to 3 presses, as at a climb); a spot still
                // short of x after that is a wall
                var presses = 0
                fun correct(tol: Double): Point? {
                    var gain = 1.0
                    var lastD = 0.0
                    var fixes = 0
                    var here = seen("walking to a stored stop")
                    MacroLog.i("known leg: ${if (clear) "walk" else "last walk"} to x ${"%.3f".format(at)}: the map shows the party ${here?.let { "at x ${"%.3f".format(it.x)}" } ?: "nowhere"}, walking speed ${"%.3f".format(spd)}")
                    while (true) {
                        val cur = here ?: break
                        if (abs(cur.x - at) <= tol || fixes >= 4) break
                        val d = at - cur.x
                        if (lastD * d < 0) gain *= 0.5
                        lastD = d
                        val ms = if (table != null) holdFor(d, gain) else (abs(d) / spd * 1000 * gain).toLong().coerceIn(40, 12000)
                        lastHoldMs = ms; lastHoldDir = if (d > 0) 1.0 else -1.0
                        Stick.walk(ctx, if (d > 0) 1.0 else -1.0, ms)
                        ctx.wait(0.5)
                        if (onStep()) throw Cut()
                        val after = seen("walking to a stored stop")
                        if (after != null) learn(ms, cur.x, after.x)
                        if (after != null && abs(after.x - cur.x) < 0.004 && presses < 3 && onBlocked()) {
                            presses++
                            MacroLog.i("known leg: a \"!\" in the way to x ${"%.3f".format(at)} was pressed ($presses)")
                        }
                        here = after
                        fixes++
                    }
                    return here
                }
                fun shut(here: Point?): Boolean {
                    if (presses < 3 || here == null || abs(here.x - at) <= 0.03) return false
                    lastShutBlockage = at
                    MacroLog.i("known leg: the blockage at x ${"%.3f".format(at)} stays shut after $presses presses (party at x ${"%.3f".format(here.x)}): the leg fails")
                    return true
                }
                if (clear) {
                    if (table != null) {
                        // the hold from the table puts the party in front of the thing: its "!" is pressed when it shows (a field enemy or a Mimic shows one only
                        // some runs), no look; a fight it starts ends the leg and the caller walks the rest
                        MacroLog.i("anchor: the walk to x ${"%.3f".format(at)} clears what stands there; no look")
                    } else {
                        val near = correct(0.005)
                        if (near != null) { x = near.x; y = near.y }
                    }
                    var pressed = 0
                    while (pressed < 3 && onBlocked()) pressed++
                    MacroLog.i("known leg: cleared the \"!\" at x ${"%.3f".format(at)} ($pressed press(es))")
                    if (onStep()) return false
                    if (pressed >= 3 && onBlocked()) {
                        lastShutBlockage = at
                        MacroLog.i("known leg: the blockage at x ${"%.3f".format(at)} stays shut after ${pressed + 1} presses: the leg fails")
                        return false
                    }
                    if (idx != moves.lastIndex) continue
                }
                // the last walk ends at a machine's "!" (the hold stops short of the target by ~0.02): looks correct it, as before a climb
                if (idx == moves.lastIndex && endsAtStar && table != null) {
                    // the walk ends where the star shows on the screen: the sparkle pick (reach, steps) ends the leg, no look
                    MacroLog.i("anchor: the walk to x ${"%.3f".format(at)} ends at a sparkle: the star on the screen ends it, no look")
                } else if (idx == moves.lastIndex && endsAtStatue && table != null) {
                    // the walk ends at a warp statue: its "!" on the screen ends the leg (the next step asks for it and pushes toward it), no look
                    MacroLog.i("anchor: the walk to x ${"%.3f".format(at)} ends at a statue: its \"!\" ends it, no look")
                } else if (idx == moves.lastIndex) {
                    val here = correct(LAST_WALK_TOL)
                    if (shut(here)) return false
                    if (here != null) { x = here.x; y = here.y }
                }
            } else {
                // the stairs take the party only standing on them: looks correct the walk's drift first, as often as
                // needed (shorter steps after an overshoot), and a climb that missed is retried after a small shuffle either
                // side of the stairs. A climb that does not move the party may stand in front of a "!" (weeds): it is
                // pressed ([onBlocked]) and the climb tried again
                var now: Point? = null
                var blockerPresses = 0
                var missed = 0
                // a read of the party's spot with no move after it: the next "before a stored climb" uses it instead of looking again
                var unmoved: Point? = null
                if (table != null && layout != null) {
                    // the party stands at x by the walk before (no read): stairs by a street's end are taken from the wall (the party stops there,
                    // x exact) with one table hold back; the flick counts when the view changes. Else the loop below looks (with its reason)
                    val here0 = Point(x, y)
                    // +1 when the stair search starts east; a wall hold into an east wall leaves the party at or past the stair on the wall's side, so it starts west
                    var searchDir = 1.0
                    var wall: Double? = null
                    val seg = Route.segOf(layout, here0)
                    if (seg != null) {
                        val toEnd = if (at - layout.lo(seg) <= layout.hi(seg) - at) layout.lo(seg) else layout.hi(seg)
                        // the wall is used when the stair is within 0.03 of it, or within 0.05 and nearer to it than the party's followed x is
                        val wallD = abs(at - toEnd)
                        if (wallD <= 0.03 || (wallD <= 0.05 && wallD < abs(at - x))) {
                            val dir = if (toEnd < at) -1.0 else 1.0
                            searchDir = -dir
                            wall = toEnd
                            MacroLog.i("anchor: wall at x ${"%.3f".format(toEnd)}: held into it, then back to the stairs at x ${"%.3f".format(at)}")
                            if (!tableWalk(dir, abs(x - toEnd) + 0.05)) return false
                            if (!tableWalk(-dir, abs(at - toEnd))) return false
                        } else if (abs(x - at) > 0.004) {
                            val d = at - x
                            if (!tableWalk(if (d > 0) 1.0 else -1.0, abs(d))) return false
                        }
                    }
                    val view = ctx.refresh().gray.clone()
                    flickSettled(ctx, up)
                    if (onStep()) { view.release(); return false }
                    var moved = Route.change(view, ctx.refresh().gray) > Route.table(ctx).flickChange
                    view.release()
                    val far = Route.climbed(layout, Point(at, y), up, 0.05)
                    var hit = if (moved) 0 else -1
                    if (!moved && far != null) {
                        // the flick did not change the view: the party stands a little off the stair (it takes the party within about 0.004). A look is
                        // not needed yet: flick again from the offsets of [stairSearch], away from the wall it was held against first (east when none)
                        var offset = 0.0
                        for ((n, next) in stairSearch(searchDir).withIndex()) {
                            MacroLog.i("anchor: stair search at x ${"%.3f".format(at)} (try ${n + 1} of 3)")
                            val step = next - offset
                            offset = next
                            Stick.walk(ctx, if (step > 0) 1.0 else -1.0, holdFor(step)); ctx.wait(0.5)
                            if (onStep()) return false
                            val before = ctx.refresh().gray.clone()
                            flickSettled(ctx, up)
                            if (onStep()) { before.release(); return false }
                            moved = Route.change(before, ctx.refresh().gray) > Route.table(ctx).flickChange
                            before.release()
                            if (moved) { hit = n + 1; break }
                        }
                    }
                    Trail.event(ctx, "climb", "map" to mapKey, "stair" to at, "row" to y, "up" to up, "wall" to wall,
                        "offset" to wall?.let { at - it }, "try" to hit)
                    if (moved && far != null) {
                        MacroLog.i("anchor: the view changed after the flick at x ${"%.3f".format(at)}: climbed to ${"%.3f".format(far.y)}, no look")
                        x = far.x; y = far.y
                        continue
                    }
                    MacroLog.i("anchor: the view did not change after the flick at x ${"%.3f".format(at)}: a look tells where the party stands")
                    // a flick that did climb but showed no change must not be flicked again from the new row: the look decides
                    val after = seen("after a flick the view did not show")
                    if (after != null && abs(after.y - y) >= 0.03) { x = after.x; y = after.y; continue }
                    unmoved = after
                }
                var gain = 1.0
                var lastD = 0.0
                var here: Point? = null
                while (true) {
                    here = unmoved ?: seen("before a stored climb")
                    unmoved = null
                    var fixes = 0
                    while (true) {
                        val cur = here ?: break
                        if (abs(cur.x - at) <= 0.005 || fixes >= 4) break
                        val d = at - cur.x
                        if (lastD * d < 0) gain *= 0.5
                        lastD = d
                        val ms = (abs(d) / spd * 1000 * gain).toLong().coerceIn(40, 12000)
                        Stick.walk(ctx, if (d > 0) 1.0 else -1.0, ms)
                        ctx.wait(0.5)
                        if (onStep()) return false
                        val moved = seen("before a stored climb")
                        if (moved != null) learn(ms, cur.x, moved.x)
                        // no progress: something stands in the way, press its "!"
                        if (moved != null && abs(moved.x - cur.x) < 0.004 && blockerPresses < 3 && onBlocked()) {
                            blockerPresses++
                            MacroLog.i("known leg: a \"!\" in the way to the climb at x ${"%.3f".format(at)} was pressed ($blockerPresses)")
                        }
                        here = moved
                        fixes++
                    }
                    // after three small shuffles the flick is tried once at x +-0.010 each side (a stair whose landing is a little off the stored x)
                    val nearHere = here
                    if (missed > 0 && nearHere != null && abs(nearHere.x - at) < 0.02) {
                        val wide = missed >= 3
                        if (wide) MacroLog.i("known leg: climb at x ${"%.3f".format(at)} missed ${missed}x: retry with the flick at x ${if (missed % 2 == 1) "+" else "-"}0.010")
                        hold(ctx, if (missed % 2 == 1) 1.0 else -1.0, if (wide) 0.010 else 0.003 * ((missed + 1) / 2))
                    }
                    flick(ctx, up)
                    if (onStep()) return false
                    now = seen("after a stored climb")
                    if (now != null && abs(now.y - y) >= 0.03) break
                    if (missed < 5) { missed++; unmoved = now; continue }
                    if (blockerPresses >= 3 || !onBlocked()) break
                    blockerPresses++
                    MacroLog.i("known leg: a \"!\" in front of the climb at x ${"%.3f".format(at)} was pressed ($blockerPresses)")
                    missed = 0
                }
                if (now == null || abs(now.y - y) < 0.03) {
                    MacroLog.i("known leg: the climb at x ${"%.3f".format(at)} did not change the row (party ${now?.let { "(${"%.3f".format(it.x)}, ${"%.3f".format(it.y)})" } ?: "not seen"})")
                    // only a climb tried with the party seen is a proven miss (x of the stairs, row they leave from); a party not seen proves nothing
                    lastFailedClimb = if (now != null) at to y else null
                    return false
                }
                x = now.x; y = now.y
            }
        }
        } catch (e: Cut) { return false }
        return true
    }

    /**
     * The stairs (x, row they leave from) of the last [walkMoves] whose climb did not change the row after every try (the party seen
     * at the foot of them); null when that walk did not end on such a climb. Callers use it to not walk the same stairs again.
     */
    /** A stored move "X x" (walk to x, then clear the "!" there) is held as a walk to x + CLEAR; a hop is a walk to a negative x. */
    const val CLEAR = 10.0

    /** Where the stair search flicks, as offsets in map widths from the first flick, [away] (+1 east, -1 west) being away from the wall. */
    internal fun stairSearch(away: Double): List<Double> = listOf(0.006, 0.012, -0.006).map { it * away }

    /** After a stored hold, how long the field's menu button may take to come back (or a battle to show). */
    private const val CUT_WAIT_MS = 12_000L
    /** The menu button gone this long after a stored hold: something cut the hold. */
    private const val CUT_GONE_MS = 1500L

    @Volatile var lastFailedClimb: Pair<Double, Double>? = null

    /** The x of a blockage ("!") of the last [walkMoves] that stayed shut after every press (a wall: that leg fails); null when none. */
    @Volatile var lastShutBlockage: Double? = null

    /** Per map: how far the party really walks against the hold table's distance (1.0 = as the table says); learned from correcting looks. */
    private val fits = mutableMapOf<String, Double>()
    /** The map's start fit from its data (`walk_fit:`), kept when a fit was already learned this run. */
    fun seedFit(mapKey: String, start: Double) { fits.putIfAbsent(mapKey, start) }
    internal fun fitOf(mapKey: String): Double = fits.getOrPut(mapKey) { 1.0 }
    fun resetFit() { fits.clear() }

    /** The least a hold of [ms] must move to teach the party's speed: a third of what [spd] says it should. */
    internal fun learnFloor(spd: Double, ms: Long) = spd * (ms / 1000.0) / 3.0

    /** The last walk of a stored tour ends near a machine whose "!" shows within about a machine width: no correcting look inside this. */
    private const val LAST_WALK_TOL = 0.01

    private var pendingSpeed: Triple<Double, Long, Double>? = null
}
