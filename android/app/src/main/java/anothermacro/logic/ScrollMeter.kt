package anothermacro.logic

import macroforge.logic.ViewShift
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import kotlin.math.abs

/**
 * How far the field view scrolled while the party walked: the shift between each frame and the one before it,
 * summed. Only two windows of the ground are looked at, left and right of the party, so the party, the minimap,
 * the buttons and the log line don't pull the result to zero.
 *
 * The sum is in screen widths, positive when the party walked right (the view's content moved left).
 * [value] is null when too few frame pairs gave a clear shift: then nothing is claimed.
 */
class ScrollMeter(private val engine: ViewShift.Engine) {
    private var last: ViewShift.Gray? = null
    private var sum = 0.0
    private var step = 0.0
    var pairs = 0
        private set
    private var good = 0.0

    /** Screen widths scrolled so far, clear or not (to lift the finger by). */
    val walked: Double get() = sum

    /** The share of frame pairs that gave a clear shift (0 with no pair). */
    val confidence: Double get() = if (pairs == 0) 0.0 else good / pairs

    /** The scroll, or null when the reading is unsure. */
    fun value(): Double? = if (pairs == 0 || confidence < MIN_CONFIDENCE) null else sum

    /** The shift of the last pair, in screen widths (0 before the second frame). */
    val lastStep: Double get() = step

    fun add(frame: ViewShift.Gray) {
        val before = last
        last = frame
        if (before == null || before.w != frame.w || before.h != frame.h) return
        pairs++
        val hits = WINDOWS.mapNotNull { shift(before, frame, it) }
        val (dx, weight) = when {
            hits.isEmpty() -> step * frame.w to 0.0 // unclear: assume it went on as before
            hits.size == 1 -> hits[0].dx to 1.0
            abs(hits[0].dx - hits[1].dx) <= maxOf(2.0, AGREE * abs(hits[0].dx + hits[1].dx) / 2) -> (hits[0].dx + hits[1].dx) / 2 to 1.0
            else -> hits.maxBy { it.response }.dx to 0.5 // the windows disagree: the surer one, half trusted
        }
        good += weight
        // the content moves against the walk
        step = if (weight == 0.0) step else -dx / frame.w
        sum += step
    }

    private fun shift(a: ViewShift.Gray, b: ViewShift.Gray, w: Window): ViewShift.Hit? {
        val x = (w.x1 * a.w).toInt(); val y = (w.y1 * a.h).toInt()
        val cw = (w.x2 * a.w).toInt() - x; val ch = (w.y2 * a.h).toInt() - y
        val hit = engine.correlate(a.crop(x, y, cw, ch), b.crop(x, y, cw, ch)) ?: return null
        // a shift of a third of the window in one frame can't be told from a wrong one
        return hit.takeIf { it.response >= MIN_RESPONSE && abs(it.dx) < cw / 3.0 }
    }

    private class Window(val x1: Double, val y1: Double, val x2: Double, val y2: Double)

    companion object {
        /** The ground left and right of the party (fractions of the screen). */
        private val WINDOWS = listOf(Window(0.05, 0.50, 0.38, 0.90), Window(0.62, 0.50, 0.90, 0.90))
        private const val MIN_RESPONSE = 0.1
        private const val AGREE = 0.25
        private const val MIN_CONFIDENCE = 0.8
        /** Frames are shrunk to this width before correlating. */
        private const val WIDTH = 480

        /** The grey frame [m], shrunk, for [add]. */
        fun gray(m: Mat): ViewShift.Gray {
            val small = Mat()
            val f = Mat()
            try {
                Imgproc.resize(m, small, Size(WIDTH.toDouble(), (m.rows().toDouble() * WIDTH / m.cols())), 0.0, 0.0, Imgproc.INTER_AREA)
                small.convertTo(f, CvType.CV_32F)
                val px = FloatArray(f.cols() * f.rows())
                f.get(0, 0, px)
                return ViewShift.Gray(f.cols(), f.rows(), px)
            } finally { small.release(); f.release() }
        }

        /** Phase correlation with a Hanning window. */
        val openCv = ViewShift.Engine { a, b ->
            val ma = Mat(a.h, a.w, CvType.CV_32F); val mb = Mat(b.h, b.w, CvType.CV_32F); val win = Mat()
            try {
                ma.put(0, 0, a.px); mb.put(0, 0, b.px)
                Imgproc.createHanningWindow(win, ma.size(), CvType.CV_32F)
                val response = DoubleArray(1)
                val s = Imgproc.phaseCorrelate(ma, mb, win, response)
                ViewShift.Hit(s.x, s.y, response[0])
            } finally { ma.release(); mb.release(); win.release() }
        }
    }
}
