package anothermacro.logic

import macroforge.Ocr
import macroforge.Point
import macroforge.Region
import macroforge.logic.MapSweep

/**
 * Mode `survey` of the basic macro dungeon-door: sweep the Another Dungeon map of every era tab and
 * continent, open each label's panel, and note per dungeon where it sits, the key each difficulty
 * asks for and the characters the game asks for. No key is ever spent: the only taps are labels,
 * "Hard" / "Very Hard" (which only opens the box) and the box's way back ([mayTap] refuses the rest).
 */
object DoorSurvey {
    /** The screen side of a survey (a fake in tests). */
    interface Screen {
        fun read(): List<Ocr.Line>
        fun tap(at: Point)
        fun back()
        fun pause(seconds: Double)
        /** Drag on the map; true when the view moved. */
        fun drag(from: Point, to: Point): Boolean
        fun onField(): Boolean
        /** Have the door map open with [era]'s tab selected (from the field too); false when that didn't work. */
        fun openEra(era: String): Boolean
        /** The entries of the Expand list (empty: this tab has one view only). */
        fun continents(): List<String>
        fun pickContinent(name: String)
        /** The purchase word on screen, or null. */
        fun purchaseHit(all: String): String?
        fun log(text: String)
        /** The report so far, saved on the phone. */
        fun save(lines: List<String>)
    }

    val ERAS = listOf("Antiquity", "Present", "Future", "???", "Hollow")
    private val SAFE = Teleport.MAP_SAFE
    // a label higher than this gets the tap taken by the era tab above it
    private const val TOP_ROW = 0.33
    private const val BOX_TOP = 0.12
    private val DIFFICULTIES = listOf("Very Hard", "Hard")
    private val FORBIDDEN = setOf("move", "skip", "ok", "yes", "buy", "purchase")
    private val CLOSERS = listOf("back", "cancel", "no", "close")
    private val NOT_LABELS = setOf("expand", "another dungeon", "hard", "very hard", "antiq", "pres", "fut", "hollow",
        "sealed", "realm", "sealed realm", "otherlands")

    /** Never "Move", "Skip" (they spend a key), a "+" (it buys keys) or a yes to any box. */
    fun mayTap(text: String): Boolean = '+' !in text && Ocr.norm(text).split(' ').none { it in FORBIDDEN }

    /** A text on the map that may be a place's label. */
    fun isLabel(l: Ocr.Line, top: Double = TOP_ROW, continents: Boolean = false): Boolean {
        val c = l.center
        val t = Ocr.norm(l.text)
        if (c.y !in minOf(top, 0.2)..0.92 || c.x !in 0.02..0.9 || (c.x > 0.7 && c.y > 0.85)) return false
        if (l.text.trim() == "???") return true
        // the row of era tabs and icons is no place, and a label under it can't be tapped: a pan brings it down
        if (c.y < top) return false
        // the Hollow tab's own label, which can read with the "new" mark in front ("OHollow")
        if (c.y < 0.28 && "hollow" in t) return false
        // cut off by the screen's edge: read in full after a pan
        if (l.box.x <= 0.004 || l.box.x + l.box.w >= 0.996) return false
        if (t.count { it.isLetter() } < 4 || t in NOT_LABELS || !mayTap(l.text)) return false
        return (continents || "continent" !in t) && "phantom" !in t && " key" !in " $t"
    }

    /**
     * The map's labels: a label written on two lines is one, tapped in its middle. A "continent" label is
     * the continent's banner, left out unless [continents] (some dungeons are named after a continent).
     */
    fun labels(lines: List<Ocr.Line>, top: Double = TOP_ROW, continents: Boolean = false): List<Ocr.Line> {
        val groups = ArrayList<MutableList<Ocr.Line>>()
        for (l in lines.filter { it.center.y in minOf(top, 0.2)..0.95 && Ocr.norm(it.text) !in NOT_LABELS }.sortedBy { it.center.y }) {
            val above = groups.firstOrNull { g ->
                val last = g.last().center
                kotlin.math.abs(last.x - l.center.x) < 0.08 && l.center.y - last.y in 0.02..0.07
            }
            if (above != null) above += l else groups += mutableListOf(l)
        }
        return groups.map { g ->
            if (g.size == 1) return@map g[0]
            val x = g.minOf { it.box.x }
            val y = g.minOf { it.box.y }
            Ocr.Line(g.joinToString(" ") { it.text }, Region(x, y, g.maxOf { it.box.x + it.box.w } - x, g.maxOf { it.box.y + it.box.h } - y))
        }.filter { isLabel(it, top, continents) }
    }

    /** The dungeons of [names] (name to label) a map label stands for: the same text, or the label cut short. */
    fun matches(label: String, names: Map<String, String>): List<String> {
        val t = Ocr.norm(label.trimEnd('.', '…', ' '))
        fun exact(w: String) = Ocr.norm(w) == t || Ocr.similarity(w, label) >= 0.85
        names.filter { (n, l) -> exact(n) || exact(l) }.keys.toList().takeIf { it.isNotEmpty() }?.let { return it }
        return if (t.length < 8) emptyList() else names.keys.filter { Ocr.norm(it).startsWith(t) }
    }

    /** What one difficulty's box says. */
    data class Box(val key: String?, val count: Int?, val needs: String?, val bought: Boolean = false) {
        override fun toString() = listOfNotNull(
            key?.let { "$it x${count ?: "?"}" }, needs?.let { "needs $it" }, if (bought) "offered to buy keys" else null,
        ).joinToString(", ").ifEmpty { "not read" }
    }

    fun parseBox(lines: List<Ocr.Line>): Box {
        val all = lines.joinToString(" ") { it.text }
        val key = Regex("""(green|red|white)\s*key\s*[x×*]?\s*(\d+)?""", RegexOption.IGNORE_CASE).find(all)
        val at = lines.indexOfFirst { "please include" in Ocr.norm(it.text) }
        // the names follow the colon, on the same line or the next one
        val needs = if (at < 0) null else lines[at].text.substringAfter(':', "").trim().ifEmpty { lines.getOrNull(at + 1)?.text?.trim().orEmpty() }
            .takeIf { it.isNotEmpty() && Ocr.norm(it) !in CLOSERS }
        return Box(key?.groupValues?.get(1)?.lowercase(), key?.groupValues?.get(2)?.toIntOrNull(), needs)
    }

    private fun difficulty(lines: List<Ocr.Line>, name: String) =
        lines.firstOrNull { Ocr.norm(it.text) == Ocr.norm(name) && it.center.x > 0.6 }

    private fun isPanel(lines: List<Ocr.Line>) = DIFFICULTIES.any { difficulty(lines, it) != null }

    /** The survey was left somewhere it must not go on from. */
    class Abort(message: String) : RuntimeException(message)

    /** Survey [eras] for the dungeons of [names] (name to map label); the report, one line per panel. */
    fun run(screen: Screen, names: Map<String, String>, eras: List<String> = ERAS): List<String> = Walk(screen, names).run(eras)

    private class Walk(val screen: Screen, val names: Map<String, String>) {
        val report = ArrayList<String>()
        val found = LinkedHashSet<String>()
        /** Labels whose panel is done: not opened again, on any tab. */
        val done = HashSet<String>()
        /** Labels tried on the view being swept. */
        val tried = HashSet<String>()

        fun note(line: String) {
            report += line
            screen.log("survey: $line")
            screen.save(report)
        }

        fun run(eras: List<String>): List<String> {
            for (era in eras) {
                if (!screen.openEra(era)) { note("$era tab: did not open"); continue }
                val continents = screen.continents()
                for (continent in continents.ifEmpty { listOf(null) }) {
                    if (!enter(era, continent)) { note("$era > ${continent ?: "-"}: not reached"); continue }
                    sweep(era, continent)
                }
            }
            val missing = names.keys - found
            note("found ${found.size}/${names.size}; not found: ${missing.joinToString("; ").ifEmpty { "none" }}")
            return report
        }

        private fun enter(era: String, continent: String?): Boolean {
            if (!screen.openEra(era)) return false
            continent?.let { screen.pickContinent(it) }
            return true
        }

        private fun sweep(era: String, continent: String?) {
            screen.log("survey: sweeping $era > ${continent ?: "-"}")
            tried.clear()
            val view = MapSweep.Recording(object : MapSweep.View {
                override fun read() = screen.read()
                override fun drag(from: Point, to: Point) = screen.drag(from, to)
            })
            MapSweep.sweep(view, SAFE, log = { screen.log(it) }) { lines ->
                labels(lines).forEach { label -> open(label.text, era, continent, view.drags.toList()) }
                false
            }
        }

        private fun where(era: String, continent: String?, area: String?, pan: List<MapSweep.Drag>) =
            "$era > ${continent ?: "-"}" + (area?.let { " > $it" } ?: "") + " | pan " +
                pan.joinToString("") { "[%.2f,%.2f,%.2f,%.2f]".format(java.util.Locale.ROOT, it.from.x, it.from.y, it.to.x, it.to.y) }.ifEmpty { "none" }

        /** The label [text] in the view now, or null. */
        private fun inView(text: String, top: Double = TOP_ROW) = labels(screen.read(), top).firstOrNull { Ocr.norm(it.text) == Ocr.norm(text) }

        /** Tap the label [text] of the map; open its panel, or the panels of the place it opens. */
        private fun open(text: String, era: String, continent: String?, pan: List<MapSweep.Drag>) {
            val id = Ocr.norm(text).ifEmpty { text }
            if (id in done || !tried.add(id)) return
            // a part of a name whose panel was read already
            if (matches(text, names).isEmpty() && found.any { " $id " in " ${Ocr.norm(it)} " }) return
            val label = inView(text) ?: return
            val before = labels(screen.read()).map { Ocr.norm(it.text) }.toSet()
            val shown = tap(label) ?: return
            if (isPanel(shown)) {
                done += id
                panel(text, where(era, continent, null, pan), shown)
                backToMap(text, era, continent, pan)
                return
            }
            // a place's box over the map: the labels it brought
            val inner = labels(shown, BOX_TOP).filter { Ocr.norm(it.text) !in before }.map { it.text }.distinct()
            if (inner.isEmpty()) { screen.log("survey: $text opened nothing"); return }
            for (sub in inner) {
                val subId = Ocr.norm(sub).ifEmpty { sub }
                if (subId in done) continue
                // the box closes with the panel: open the place again for the next one
                val line = inView(sub, BOX_TOP) ?: inView(text)?.let { tap(it) }?.let { inView(sub, BOX_TOP) } ?: continue
                val now = tap(line) ?: continue
                if (!isPanel(now)) continue
                done += subId
                panel(sub, where(era, continent, text, pan), now)
                backToMap(text, era, continent, pan)
            }
            if (inView(inner.first(), BOX_TOP) != null) { screen.back(); screen.pause(1.0) }
        }

        /** Tap [line] and read what came up; a purchase offer is closed and noted (then null). */
        private fun tap(line: Ocr.Line): List<Ocr.Line>? {
            if (!mayTap(line.text)) { screen.log("survey: not tapping '${line.text}'"); return null }
            screen.tap(line.center); screen.pause(2.0)
            val shown = screen.read()
            if (screen.onField()) return shown
            if (screen.purchaseHit(shown.joinToString(" ") { Ocr.norm(it.text) }) != null) {
                note("'${line.text}': a purchase was offered, closed")
                leaveBox(shown)
                return null
            }
            return shown
        }

        private fun leaveBox(shown: List<Ocr.Line>) {
            val closer = shown.firstOrNull { Ocr.norm(it.text) in CLOSERS }
            if (closer != null) screen.tap(closer.center) else screen.back()
            screen.pause(1.5)
        }

        /** The panel on screen: tap each difficulty only to read its box, then the box's Back. */
        private fun panel(label: String, place: String, shown: List<Ocr.Line>) {
            // a label that names a place (not its dungeon): the panel's own title names the dungeon
            val dungeons = matches(label, names).ifEmpty {
                val title = Ocr.norm(shown.filter { it.center.x > 0.6 }.joinToString(" ") { it.text })
                names.keys.filter { Ocr.norm(it).length >= 8 && Ocr.norm(it) in title }
            }
            found += dungeons
            val boxes = ArrayList<String>()
            var lines = shown
            for (name in DIFFICULTIES) {
                val entry = difficulty(lines, name) ?: continue
                screen.tap(entry.center); screen.pause(2.0)
                val box = screen.read()
                if (screen.onField()) throw Abort("$label: '$name' left the door map: stopping the survey")
                val bought = screen.purchaseHit(box.joinToString(" ") { Ocr.norm(it.text) }) != null
                boxes += "$name: ${parseBox(box).copy(bought = bought)}"
                // still the bare panel: no box to leave
                if (box.any { Ocr.norm(it.text) in CLOSERS }) leaveBox(box) else if (!isPanel(box)) { screen.back(); screen.pause(1.5) }
                lines = screen.read()
            }
            val title = shown.filter { it.center.x > 0.3 }.joinToString(" / ") { it.text }.take(160)
            note("${dungeons.joinToString(" + ").ifEmpty { "? $label" }} | label $label | $place | ${boxes.joinToString("; ")} | panel: $title")
        }

        /** Close the panel. When that closed the whole map, open it again where the sweep was. */
        private fun backToMap(label: String, era: String, continent: String?, pan: List<MapSweep.Drag>) {
            screen.back(); screen.pause(1.5)
            if (!screen.onField() && isPanel(screen.read())) { screen.back(); screen.pause(1.5) }
            if (!screen.onField()) return
            if (!enter(era, continent)) throw Abort("could not open the door map again after $label")
            // the map keeps its last pan; only when the label is gone are the sweep's pans done again
            if (inView(label) == null) pan.forEach { screen.drag(it.from, it.to) }
        }
    }
}
