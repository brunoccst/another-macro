package anothermacro.logic

import macroforge.*

import org.opencv.core.Core
import org.opencv.core.Mat
import org.opencv.core.MatOfByte
import org.opencv.core.Rect
import org.opencv.core.Size
import org.opencv.imgcodecs.Imgcodecs
import org.opencv.imgproc.Imgproc
import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings

/**
 * Finds the scratchbook cat's feather bubble. The bubble is semi-transparent and
 * its size changes with each map's zoom, so the white feather shape is matched on
 * a binarized, half-resolution frame at five scales.
 */
class FeatherFinder private constructor(private val templates: List<Mat>, private val bubbles: List<Mat>) {

    /** Where to tap: [at], and how far that leads the bubble's last seen place ([lead], screen widths). */
    class Aim(val at: Point, val lead: Double)

    /**
     * Where to tap the bubble seen at [seen] in a frame taken at [seenMs]. The bubble rides on a
     * walking cat, so it is looked for once more, only around [seen] so the tap follows the frame
     * closely, and its motion is led.
     */
    fun aim(ctx: Context, seen: Point, seenMs: Long): Aim {
        val frame = ctx.refresh()
        val againMs = System.currentTimeMillis()
        val (score, again) = find(frame, near = seen)
        if (score < MIN_SCORE) return Aim(seen, 0.0)
        val lead = lead(seen.x, seenMs, again.x, againMs, System.currentTimeMillis())
        return Aim(Point((again.x + lead).coerceIn(0.02, 0.98), again.y), lead)
    }

    /** The best match and its score; [near] limits the search to a window around that spot (several times quicker). */
    fun find(frame: Frame, near: Point? = null): Pair<Double, Point> {
        val g = frame.gray
        var top = (g.rows() * 0.09).toInt()
        var bottom = (g.rows() * 0.76).toInt()
        var left = 0
        var right = g.cols()
        if (near != null) {
            // even offsets: the half-size pixels are the same ones as the whole frame's
            val x0 = (((near.x - NEAR_X) * g.cols()).toInt() / 2 * 2).coerceIn(0, g.cols() - 2)
            val y0 = top + (((near.y - NEAR_Y) * g.rows()).toInt() - top).coerceAtLeast(0) / 2 * 2
            right = ((near.x + NEAR_X) * g.cols()).toInt().coerceIn(x0 + 2, g.cols())
            bottom = ((near.y + NEAR_Y) * g.rows()).toInt().coerceIn(y0 + 2, bottom.coerceAtLeast(y0 + 2))
            left = x0
            top = y0
        }
        val band = g.submat(top, bottom, left, right)
        val half = Mat()
        Imgproc.resize(band, half, Size(0.0, 0.0), 0.5, 0.5, Imgproc.INTER_AREA)
        band.release()
        // the minimap (top right) shows the cat's feather icon too: never a bubble to tap.
        // Blank it before matching.
        val mmBottom = ((g.rows() * 0.26 - top) / 2).toInt().coerceIn(0, half.rows())
        val mmLeft = ((g.cols() * 0.82 - left) / 2).toInt().coerceIn(0, half.cols())
        if (mmBottom > 0 && mmLeft < half.cols()) half.submat(0, mmBottom, mmLeft, half.cols()).setTo(org.opencv.core.Scalar(0.0))
        // two binarizations: plain brightness (the bubble over a dark field), and brightness
        // against the local background (white top-hat) for a bubble over a bright sky, where
        // a fixed threshold turns the whole sky white
        val plain = Mat()
        Imgproc.threshold(half, plain, 180.0, 255.0, Imgproc.THRESH_BINARY)
        val hat = Mat()
        Imgproc.morphologyEx(half, hat, Imgproc.MORPH_TOPHAT,
            Imgproc.getStructuringElement(Imgproc.MORPH_RECT, Size(21.0, 21.0)))
        Imgproc.threshold(hat, hat, 40.0, 255.0, Imgproc.THRESH_BINARY)
        var best = 0.0
        var at = Point(0.0, 0.0)
        // the whole bubble (disc, rim and feather) on the plain grey frame: it tells a small
        // bubble from bright scenery better than the feather's shape alone (bubbles 0.81-0.84,
        // scenery at most 0.72). Counted a hair above the feather-shape score so 0.78 still means
        // "a bubble".
        for (t in bubbles) {
            if (t.rows() > half.rows() || t.cols() > half.cols()) continue
            val r = Mat()
            Imgproc.matchTemplate(half, t, r, Imgproc.TM_CCOEFF_NORMED)
            val mm = Core.minMaxLoc(r)
            r.release()
            if (mm.maxVal + 0.01 > best) {
                best = mm.maxVal + 0.01
                val cx = left + 2 * (mm.maxLoc.x + t.cols() / 2.0)
                val cy = top + 2 * (mm.maxLoc.y + t.rows() / 2.0)
                at = Point(cx / g.cols(), cy / g.rows())
            }
        }
        half.release()
        for (bin in listOf(plain, hat)) for (t in templates) {
            if (t.rows() > bin.rows() || t.cols() > bin.cols()) continue
            val r = Mat()
            Imgproc.matchTemplate(bin, t, r, Imgproc.TM_CCOEFF_NORMED)
            val mm = Core.minMaxLoc(r)
            r.release()
            if (mm.maxVal > best) {
                best = mm.maxVal
                val cx = left + 2 * (mm.maxLoc.x + t.cols() / 2.0)
                val cy = top + 2 * (mm.maxLoc.y + t.rows() / 2.0)
                at = Point(cx / g.cols(), cy / g.rows())
            }
        }
        plain.release(); hat.release()
        return best to at
    }

    companion object {
        /** A score from which a match is a bubble. */
        const val MIN_SCORE = 0.78
        /** Half the window of the second look, in screen widths and heights. */
        private const val NEAR_X = 0.15
        private const val NEAR_Y = 0.12
        /** From sending the tap to the game taking it. */
        private const val TAP_DELAY_MS = 150L
        /** The furthest a tap is put ahead of the bubble: a wrong match must not throw it across the screen. */
        private const val MAX_LEAD = 0.08

        /** How far the bubble goes on from [x2] by the time a tap sent at [nowMs] lands, moving as from [x1] to [x2]. */
        internal fun lead(x1: Double, ms1: Long, x2: Double, ms2: Long, nowMs: Long): Double {
            val perMs = (x2 - x1) / (ms2 - ms1).coerceAtLeast(50L)
            return (perMs * (nowMs - ms2 + TAP_DELAY_MS)).coerceIn(-MAX_LEAD, MAX_LEAD)
        }

        fun load(ctx: Context): FeatherFinder {
            val bytes = ctx.assets.open("templates/cat_scratchbook/cat_feather_bubble.png").use { it.readBytes() }
            val g = Imgcodecs.imdecode(MatOfByte(*bytes), Imgcodecs.IMREAD_GRAYSCALE)
            val h = g.rows(); val w = g.cols()
            val inner = g.submat((h * 0.18).toInt(), (h * 0.82).toInt(), (w * 0.18).toInt(), (w * 0.82).toInt())
            val bin = Mat()
            Imgproc.threshold(inner, bin, 215.0, 255.0, Imgproc.THRESH_BINARY)
            val ts = listOf(0.65, 0.8, 0.95, 1.1, 1.3, 1.5).map { k ->
                Mat().also { Imgproc.resize(bin, it, Size(0.0, 0.0), k / 2, k / 2, Imgproc.INTER_AREA) }
            }
            val bs = listOf(0.5, 0.55, 0.6, 0.7, 0.8, 0.9, 1.0, 1.15, 1.3).map { k ->
                Mat().also { Imgproc.resize(g, it, Size(0.0, 0.0), k / 2, k / 2, Imgproc.INTER_AREA) }
            }
            return FeatherFinder(ts, bs)
        }
    }
}
