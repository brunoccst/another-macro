package anothermacro.logic

import macroforge.Context

/**
 * The game's side of the run trail (docs/run-trails.md in macro-forge): events only the game knows
 * (positions, legs, map reads, pickups) and every fallback with the spot it was meant for.
 * An app without the trail API (older than this logic pack) throws NoSuchMethodError on the first
 * call: every call here swallows that, so the macros keep working.
 */
object Trail {
    /** Add a game event of [kind] to the run's trail. */
    fun event(ctx: Context, kind: String, vararg fields: Pair<String, Any?>) {
        try { ctx.trail(kind, fields.toMap()) } catch (_: NoSuchMethodError) {}
    }

    /**
     * The macro fell back to discovery: [what] in plain words (the same words every run, so the spot
     * groups over runs), [fields] what was expected and what was found.
     */
    fun fallback(ctx: Context, what: String, fields: Map<String, Any?> = emptyMap()) {
        try { ctx.fallback(what, fields, key(what)) } catch (_: NoSuchMethodError) {}
    }

    /** The fixed path or stored spot [what] worked: closes the open fallback with the same key. */
    fun fixed(ctx: Context, what: String) {
        try { ctx.fixed(key(what)) } catch (_: NoSuchMethodError) {}
    }

    /**
     * A fallback's group key: its words without the final "(why)" note, colons and spacing, so the
     * same spot is the same key whatever made the macro leave the fixed path. A final group that starts
     * with a number is a position and stays.
     */
    fun key(what: String): String {
        var s = what.trim()
        val m = Regex("\\s*\\(([^()]*)\\)$").find(s)
        if (m != null && s.substring(0, m.range.first).isNotBlank() && !m.groupValues[1].trim().matches(Regex("-?\\d.*"))) s = s.substring(0, m.range.first)
        return s.replace(":", "").replace(Regex("\\s+"), " ").trim()
    }

    /**
     * A list of what a run reported (told in its outcome) that also saves each entry in the trail as a
     * fallback, with [fields] (map, dungeon, party position) read when the entry is added. [notes]
     * entries (deliberate notes, not discovery) are saved as plain events.
     */
    class FallbackList(private val ctx: Context, private val kind: String, private val fields: () -> Map<String, Any?>,
                       private val notes: List<String> = emptyList()) : ArrayList<String>() {
        override fun add(element: String): Boolean {
            if (notes.any { it in element }) event(ctx, "note", "kind" to kind, "text" to element)
            else fallback(ctx, element, fields() + ("kind" to kind))
            return super.add(element)
        }
    }
}
