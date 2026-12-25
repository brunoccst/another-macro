package anothermacro.logic

import macroforge.Context
import macroforge.MacroLog

/**
 * Picks an era tab on a map that has them (the World Map, the Another Dungeon door's map).
 * A tab is blocked when the continent in view has nothing in that era: it ignores the tap and the
 * view stays the same. Then another continent first (Expand list, [PREFERRED] first), then the tab
 * again, until the view changes. Any continent and era can be blocked this way
 * (why: docs/knowledge-base/world-map.md).
 */
object EraTabs {
    /** Tried first: it has a map in every era. */
    const val PREFERRED = "Migleina Continent"
    /** Continents tried before giving up. */
    const val MAX_HOPS = 3

    /** What [switch] needs from the screen (a fake in tests). */
    interface Port {
        /** Tap the era's tab; true when the view changed. */
        fun tapTab(): Boolean
        /** The tab didn't change the view because it is open already. */
        fun alreadyOnEra(): Boolean
        /** Open the Expand list and return its continent entries. */
        fun continents(): List<String>
        /** Tap a continent's entry in the open list. */
        fun pickContinent(name: String)
        /**
         * A tab of another era that opens (the Expand list of a view like "???" or a lone continent has
         * no other continent; another era's view has). True when one opened.
         */
        fun openOtherEra(): Boolean = false
        /** Fold the Expand list when it is still open. */
        fun closeList()
        /** A line for the log and the status line. */
        fun say(text: String)
    }

    /** Continents to try, in order: [PREFERRED] first, then the list's order, at most [MAX_HOPS]. */
    fun order(entries: List<String>): List<String> =
        (entries.filter { it.equals(PREFERRED, true) } + entries.filterNot { it.equals(PREFERRED, true) }).take(MAX_HOPS)

    /** True when the [era] tab is open at the end (it was, or a continent hop unblocked it). */
    fun switch(port: Port, era: String): Boolean {
        if (port.tapTab()) return true
        if (port.alreadyOnEra()) return true
        port.say("$era tab blocked from the continent in view: another continent first")
        val tried = ArrayList<String>()
        var otherEra = false
        repeat(MAX_HOPS) {
            var list = port.continents()
            // no other continent here (the "???" view has one): another era's tab first, then its continents
            if (list.none { c -> tried.none { it.equals(c, true) } } && !otherEra) {
                otherEra = true
                port.closeList()
                port.say("$era tab blocked and no other continent to pick here: another era's tab first")
                if (port.openOtherEra()) list = port.continents()
            }
            val next = order(list).firstOrNull { c -> tried.none { it.equals(c, true) } }
            if (next == null) { port.closeList(); port.say("$era tab stayed blocked: no other continent in the Expand list"); return false }
            tried += next
            port.say("$era tab blocked: $next first")
            port.pickContinent(next)
            if (port.alreadyOnEra()) return true
            if (port.tapTab()) return true
        }
        port.say("$era tab stayed blocked after ${tried.joinToString()}")
        return false
    }

    /** The real screen: taps by [tapTab] (which waits), the view change read from the frames. */
    class WorldMapPort(
        private val ctx: Context, private val era: String,
        private val tapTab: () -> Unit, private val alreadyOnEra: () -> Boolean = { false },
        /** Tells a tab selected from the screen itself (the marker over it), when the map's view change can't (an animated map). */
        private val selected: (() -> Boolean?)? = null,
        /** Tap the tab of the era [other] and tell whether it opened (null: no such step). */
        private val openEra: ((String) -> Boolean)? = null,
        /** With [selected]: a changed view counts as open too. */
        private val orMoved: Boolean = false,
        /**
         * After the tap: whether something under the tab took it. It must clear that up (close what
         * opened, move the map) before answering true; the tab is then tapped again.
         */
        private val taken: (() -> Boolean)? = null,
    ) : Port {
        /** Wait until the view holds still (a panel or map that is still fading in would read as a changed view). */
        private fun settle() {
            repeat(5) {
                val a = ctx.refresh().gray.clone()
                ctx.wait(1.0)
                val still = Route.change(a, ctx.refresh().gray) < Teleport.MAP_MOVED / 2
                a.release()
                if (still) return
            }
        }

        override fun tapTab(): Boolean {
            settle()
            // open already: no tap, which a label under the tab could take
            if (selected?.invoke() == true) { MacroLog.i("the $era tab is open already"); return true }
            var before = ctx.refresh().gray.clone()
            tapTab.invoke()
            if (taken?.invoke() == true) {
                before.release()
                settle()
                before = ctx.refresh().gray.clone()
                tapTab.invoke()
                taken.invoke()
            }
            val change = Route.change(before, ctx.refresh().gray)
            before.release()
            var moved = change >= Teleport.MAP_MOVED
            var sel = selected?.invoke()
            MacroLog.i("the $era tab: view change ${"%.1f".format(change)}" + (sel?.let { ", marker over the tab: $it" } ?: ""))
            // the view changed but no marker: a map still fading in reads as changed and swallows the tap, so once more
            if (orMoved && sel == false && moved) {
                settle()
                val again = ctx.refresh().gray.clone()
                tapTab.invoke()
                taken?.invoke()
                val second = Route.change(again, ctx.refresh().gray)
                again.release()
                sel = selected?.invoke()
                if (sel != true) moved = second >= Teleport.MAP_MOVED || moved
                MacroLog.i("the $era tab again: view change ${"%.1f".format(second)}, marker over the tab: $sel")
            }
            return if (orMoved) sel == true || moved else sel ?: moved
        }
        override fun alreadyOnEra() = alreadyOnEra.invoke()
        override fun continents(): List<String> {
            val expand = ctx.readText().firstOrNull { macroforge.Ocr.norm(it.text) == "expand" && it.center.y > 0.75 }
            ctx.tap(expand?.center ?: Teleport.EXPAND); ctx.wait(2.0)
            return ctx.readText().filter { it.text.contains("Continent", true) }.map { it.text }
        }
        override fun pickContinent(name: String) {
            val line = ctx.readText().firstOrNull { it.text.equals(name, true) } ?: return
            ctx.tap(line.center); ctx.wait(2.0)
        }
        override fun openOtherEra(): Boolean {
            val open = openEra ?: return false
            for (other in listOf("Present", "Antiquity", "Future")) {
                if (other.equals(era, true)) continue
                if (open(other)) { MacroLog.i("the $other tab opened"); return true }
            }
            return false
        }
        override fun closeList() = Teleport.closeExpand(ctx)
        override fun say(text: String) { MacroLog.i(text); MacroLog.status(text) }
    }
}

/**
 * Whether the era tab at [x] is the selected one, told by the marker over it: null when it can't be told,
 * because the spot of another tab is bright too (the map behind the tabs, not a second marker).
 */
internal fun tabSelected(ctx: Context, x: Double): Boolean? {
    val g = ctx.refresh().gray
    return markedTab(x, Teleport.ERA.values.map { it.x }) { at ->
        val roi = g.submat((g.rows() * 0.06).toInt(), (g.rows() * 0.095).toInt(), (g.cols() * (at - 0.013)).toInt(), (g.cols() * (at + 0.013)).toInt())
        val mask = org.opencv.core.Mat(); org.opencv.imgproc.Imgproc.threshold(roi, mask, 200.0, 255.0, org.opencv.imgproc.Imgproc.THRESH_BINARY)
        val frac = org.opencv.core.Core.countNonZero(mask).toDouble() / (mask.rows() * mask.cols()).coerceAtLeast(1)
        mask.release(); roi.release()
        frac > 0.12
    }
}

/** [tabSelected] with [bright] telling whether the marker's spot over the tab at an x is bright; [tabs] = every tab's x. */
internal fun markedTab(x: Double, tabs: Collection<Double>, bright: (Double) -> Boolean): Boolean? = when {
    !bright(x) -> false
    tabs.any { kotlin.math.abs(it - x) > 0.03 && bright(it) } -> null
    else -> true
}
